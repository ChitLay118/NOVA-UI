package com.novanex.novaui.services

import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.novanex.novaui.domain.models.AppCategory
import com.novanex.novaui.domain.models.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppDiscoveryService(private val context: Context) {

    private val pm: PackageManager = context.packageManager
    private val iconCache = LruCache<String, ImageBitmap>(180)

    suspend fun discoverLaunchableApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos: List<ResolveInfo> = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
        }.getOrDefault(emptyList())

        val selfPackage = context.packageName
        resolveInfos.mapNotNull { info ->
            val activityInfo = info.activityInfo ?: return@mapNotNull null
            val pkg = activityInfo.packageName ?: return@mapNotNull null
            val activityName = activityInfo.name ?: return@mapNotNull null
            // Skip listing NOVA UI itself inside its own app drawer
            if (pkg == selfPackage) return@mapNotNull null

            val label = runCatching { info.loadLabel(pm)?.toString() }.getOrNull()
                ?.takeIf { it.isNotBlank() } ?: pkg
            val appInfo = runCatching { getApplicationInfoCompat(pkg) }.getOrNull()
            val installTime = runCatching { getPackageInstallTime(pkg) }.getOrDefault(0L)
            val isSystem = appInfo?.let {
                (it.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            } ?: false
            val category = resolveCategory(appInfo, pkg, label)

            InstalledApp(
                packageName = pkg,
                activityName = activityName,
                label = label,
                category = category,
                installTimeMs = installTime,
                isSystemApp = isSystem
            )
        }
            .distinctBy { "${it.packageName}/${it.activityName}" }
            .sortedBy { it.label.lowercase() }
    }

    suspend fun loadAppIcon(packageName: String, activityName: String): ImageBitmap? =
        withContext(Dispatchers.IO) {
            val key = "$packageName/$activityName"
            iconCache.get(key)?.let { return@withContext it }

            val drawable = runCatching {
                val component = ComponentName(packageName, activityName)
                pm.getActivityIcon(component)
            }.getOrElse {
                runCatching { pm.getApplicationIcon(packageName) }.getOrNull()
            } ?: return@withContext null

            val bitmap = drawableToBitmap(drawable, 144)
            val imageBitmap = bitmap.asImageBitmap()
            iconCache.put(key, imageBitmap)
            imageBitmap
        }

    fun getCachedIcon(packageName: String, activityName: String): ImageBitmap? =
        iconCache.get("$packageName/$activityName")

    fun launchApp(packageName: String, activityName: String): Boolean {
        return runCatching {
            val component = ComponentName(packageName, activityName)
            val explicit = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                this.component = component
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            if (explicit.resolveActivity(pm) != null) {
                context.startActivity(explicit)
                true
            } else {
                val fallback = pm.getLaunchIntentForPackage(packageName)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (fallback != null) {
                    context.startActivity(fallback)
                    true
                } else {
                    false
                }
            }
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun requestUninstall(packageName: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun isDefaultLauncher(): Boolean {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.resolveActivity(homeIntent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun openDefaultLauncherPicker() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = context.getSystemService(RoleManager::class.java)
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                    val settingsIntent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(settingsIntent)
                    return
                }
            }
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            }
        }
    }

    fun invalidateIconCacheForPackage(packageName: String) {
        val snapshot = iconCache.snapshot()
        snapshot.keys.filter { it.startsWith("$packageName/") }.forEach { iconCache.remove(it) }
    }

    private fun getApplicationInfoCompat(pkg: String): ApplicationInfo =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getApplicationInfo(pkg, 0)
        }

    private fun getPackageInstallTime(pkg: String): Long =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0)).firstInstallTime
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(pkg, 0).firstInstallTime
        }

    private fun resolveCategory(appInfo: ApplicationInfo?, pkg: String, label: String): AppCategory {
        val lower = "$pkg $label".lowercase()
        when (appInfo?.category) {
            ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
            ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
            ApplicationInfo.CATEGORY_AUDIO,
            ApplicationInfo.CATEGORY_VIDEO,
            ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.MEDIA
            ApplicationInfo.CATEGORY_PRODUCTIVITY,
            ApplicationInfo.CATEGORY_NEWS -> return AppCategory.PRODUCTIVITY
        }
        return when {
            listOf("phone", "dialer", "messaging", "mms", "sms", "whatsapp", "telegram", "signal", "mail", "gmail", "contacts")
                .any { lower.contains(it) } -> AppCategory.COMMUNICATION
            listOf("instagram", "tiktok", "facebook", "twitter", "reddit", "discord", "snapchat", "social")
                .any { lower.contains(it) } -> AppCategory.SOCIAL
            listOf("camera", "photo", "gallery", "music", "spotify", "youtube", "video", "netflix", "podcast")
                .any { lower.contains(it) } -> AppCategory.MEDIA
            listOf("docs", "sheet", "note", "keep", "calendar", "drive", "notion", "office", "pdf", "task", "mail")
                .any { lower.contains(it) } -> AppCategory.PRODUCTIVITY
            listOf("settings", "system", "android", "store", "vending", "security")
                .any { lower.contains(it) } -> AppCategory.SYSTEM
            listOf("calc", "clock", "alarm", "files", "browser", "chrome", "maps", "weather", "compass", "tool")
                .any { lower.contains(it) } -> AppCategory.UTILITIES
            listOf("game", "playgames", "minecraft", "roblox", "puzzle")
                .any { lower.contains(it) } -> AppCategory.GAMES
            else -> AppCategory.OTHER
        }
    }

    private fun drawableToBitmap(drawable: Drawable, targetSize: Int): Bitmap {
        return runCatching {
            if (drawable is BitmapDrawable && drawable.bitmap != null) {
                val raw = drawable.bitmap
                val safe = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && raw.config == Bitmap.Config.HARDWARE) {
                    raw.copy(Bitmap.Config.ARGB_8888, false)
                } else {
                    raw
                }
                if (safe.width > targetSize || safe.height > targetSize) {
                    Bitmap.createScaledBitmap(safe, targetSize, targetSize, true)
                } else {
                    safe
                }
            } else {
                val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth.coerceAtMost(targetSize) else targetSize
                val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight.coerceAtMost(targetSize) else targetSize
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bitmap
            }
        }.getOrElse {
            Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        }
    }
}
