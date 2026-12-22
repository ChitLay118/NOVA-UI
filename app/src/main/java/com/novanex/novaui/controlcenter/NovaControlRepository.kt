package com.novanex.novaui.controlcenter

import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.LocationManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import com.novanex.novaui.domain.models.AppearanceMode
import com.novanex.novaui.domain.models.ControlTileType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

/**
 * Provides legitimate, policy-compliant Android control center state and actions.
 * Restricted toggles honestly launch the native Android Settings panel instead of
 * claiming unsupported silent writes or using Accessibility/root workarounds.
 */
class NovaControlRepository(private val context: Context) {

    private val appContext = context.applicationContext
    private val cameraManager = appContext.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
    private val locationManager = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    private val connectivityManager = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val torchCameraId: String? = findTorchCameraId()
    private val _torchEnabled = MutableStateFlow(false)
    val torchEnabled: StateFlow<Boolean> = _torchEnabled.asStateFlow()

    private var torchCallbackRegistered = false
    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchCameraId) {
                _torchEnabled.value = enabled
            }
        }
    }

    fun registerTorchCallback() {
        if (torchCallbackRegistered || torchCameraId == null) return
        runCatching {
            cameraManager?.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
            torchCallbackRegistered = true
        }
    }

    fun unregisterTorchCallback() {
        if (!torchCallbackRegistered) return
        runCatching {
            cameraManager?.unregisterTorchCallback(torchCallback)
        }
        torchCallbackRegistered = false
    }

    fun hasFlashlight(): Boolean = torchCameraId != null

    fun toggleFlashlight(): Boolean {
        val camId = torchCameraId ?: return false
        val target = !_torchEnabled.value
        val ok = runCatching {
            cameraManager?.setTorchMode(camId, target)
            _torchEnabled.value = target
            true
        }.getOrDefault(false)
        return ok
    }

    fun readTileStates(currentAppearanceMode: AppearanceMode): List<NovaControlTileState> {
        val wifiOn = isWifiActive()
        val mobileOn = isCellularActive()
        val airplaneOn = isAirplaneModeOn()
        val btState = readBluetoothEnabledOrNull()
        val rotateOn = isAutoRotateOn()
        val saverOn = isBatterySaverOn()
        val locationOn = isLocationEnabled()
        val torchOn = _torchEnabled.value

        return listOf(
            NovaControlTileState(
                type = ControlTileType.WIFI,
                title = "Wi-Fi",
                subtitle = if (wifiOn) "Connected" else "Open Panel",
                isActive = wifiOn
            ),
            NovaControlTileState(
                type = ControlTileType.BLUETOOTH,
                title = "Bluetooth",
                subtitle = when (btState) {
                    true -> "On · Settings"
                    false -> "Off · Settings"
                    null -> "Settings"
                },
                isActive = btState == true
            ),
            NovaControlTileState(
                type = ControlTileType.AIRPLANE,
                title = "Airplane",
                subtitle = if (airplaneOn) "On" else "Settings",
                isActive = airplaneOn
            ),
            NovaControlTileState(
                type = ControlTileType.MOBILE_DATA,
                title = "Mobile Data",
                subtitle = if (mobileOn && !airplaneOn) "Active" else "Panel",
                isActive = mobileOn && !airplaneOn
            ),
            NovaControlTileState(
                type = ControlTileType.FLASHLIGHT,
                title = "Flashlight",
                subtitle = when {
                    !hasFlashlight() -> "Unavailable"
                    torchOn -> "On"
                    else -> "Off"
                },
                isActive = torchOn,
                isAvailable = hasFlashlight()
            ),
            NovaControlTileState(
                type = ControlTileType.AUTO_ROTATE,
                title = "Auto Rotate",
                subtitle = if (rotateOn) "On" else "Locked",
                isActive = rotateOn
            ),
            NovaControlTileState(
                type = ControlTileType.DARK_MODE,
                title = "Theme",
                subtitle = currentAppearanceMode.label.substringBefore(" "),
                isActive = currentAppearanceMode != AppearanceMode.LIGHT_GLASS
            ),
            NovaControlTileState(
                type = ControlTileType.BATTERY_SAVER,
                title = "Battery Saver",
                subtitle = if (saverOn) "On" else "Settings",
                isActive = saverOn
            ),
            NovaControlTileState(
                type = ControlTileType.LOCATION,
                title = "Location",
                subtitle = if (locationOn) "On · Settings" else "Off · Settings",
                isActive = locationOn
            ),
            NovaControlTileState(
                type = ControlTileType.DISPLAY_SETTINGS,
                title = "Display",
                subtitle = "Screen Settings",
                isActive = false
            )
        )
    }

    fun toggleAutoRotateOrOpenSettings(): Boolean {
        return if (Settings.System.canWrite(appContext)) {
            val next = if (isAutoRotateOn()) 0 else 1
            runCatching {
                Settings.System.putInt(appContext.contentResolver, Settings.System.ACCELEROMETER_ROTATION, next)
                true
            }.getOrDefault(false)
        } else {
            openDisplaySettings()
            false
        }
    }

    fun readBrightnessFraction(): Float {
        return runCatching {
            val value = Settings.System.getInt(appContext.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
            (value / 255f).coerceIn(0.05f, 1f)
        }.getOrDefault(0.6f)
    }

    fun canWriteSystemSettings(): Boolean = Settings.System.canWrite(appContext)

    fun setBrightnessFractionIfAllowed(fraction: Float): Boolean {
        if (!Settings.System.canWrite(appContext)) return false
        val value = (fraction.coerceIn(0.05f, 1f) * 255f).roundToInt()
        return runCatching {
            Settings.System.putInt(appContext.contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
            true
        }.getOrDefault(false)
    }

    fun getMediaVolumeFraction(): Float {
        val am = audioManager ?: return 0.5f
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        return (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }

    fun setMediaVolumeFraction(fraction: Float) {
        val am = audioManager ?: return
        runCatching {
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = (fraction.coerceIn(0f, 1f) * max).roundToInt()
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    fun openWifiPanel() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_WIFI)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }
        startSafely(intent, Settings.ACTION_WIFI_SETTINGS)
    }

    fun openMobileDataPanel() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        } else {
            Intent(Settings.ACTION_DATA_ROAMING_SETTINGS)
        }
        startSafely(intent, Settings.ACTION_WIRELESS_SETTINGS)
    }

    fun openBluetoothSettings() = startSafely(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    fun openAirplaneSettings() = startSafely(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
    fun openBatterySaverSettings() = startSafely(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS), Intent.ACTION_POWER_USAGE_SUMMARY)
    fun openLocationSettings() = startSafely(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
    fun openDisplaySettings() = startSafely(Intent(Settings.ACTION_DISPLAY_SETTINGS))
    fun openSystemSettings() = startSafely(Intent(Settings.ACTION_SETTINGS))

    fun openSoundPanel() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_VOLUME)
        } else {
            Intent(Settings.ACTION_SOUND_SETTINGS)
        }
        startSafely(intent, Settings.ACTION_SOUND_SETTINGS)
    }

    private fun startSafely(intent: Intent, fallbackAction: String? = null) {
        runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(intent)
        }.onFailure {
            if (fallbackAction != null) {
                runCatching {
                    appContext.startActivity(
                        Intent(fallbackAction).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    )
                }
            }
        }
    }

    private fun findTorchCameraId(): String? {
        val cm = cameraManager ?: return null
        return runCatching {
            cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val lensFacing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && lensFacing == CameraCharacteristics.LENS_FACING_BACK
            } ?: cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    private fun isWifiActive(): Boolean {
        return runCatching {
            val net = connectivityManager?.activeNetwork ?: return false
            val caps = connectivityManager.getNetworkCapabilities(net) ?: return false
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        }.getOrDefault(false)
    }

    private fun isCellularActive(): Boolean {
        return runCatching {
            val net = connectivityManager?.activeNetwork ?: return false
            val caps = connectivityManager.getNetworkCapabilities(net) ?: return false
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        }.getOrDefault(false)
    }

    private fun isAirplaneModeOn(): Boolean {
        return runCatching {
            Settings.Global.getInt(appContext.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        }.getOrDefault(false)
    }

    private fun isAutoRotateOn(): Boolean {
        return runCatching {
            Settings.System.getInt(appContext.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) == 1
        }.getOrDefault(false)
    }

    private fun isBatterySaverOn(): Boolean {
        return runCatching {
            powerManager?.isPowerSaveMode == true
        }.getOrDefault(false)
    }

    private fun isLocationEnabled(): Boolean {
        val lm = locationManager ?: return false
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                lm.isLocationEnabled
            } else {
                @Suppress("DEPRECATION")
                lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            }
        }.getOrDefault(false)
    }

    private fun readBluetoothEnabledOrNull(): Boolean? {
        return runCatching {
            @Suppress("DEPRECATION")
            BluetoothAdapter.getDefaultAdapter()?.isEnabled
        }.getOrNull()
    }
}
