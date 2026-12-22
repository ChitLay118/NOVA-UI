package com.novanex.novaui.services

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import com.novanex.novaui.domain.models.BatterySnapshot
import com.novanex.novaui.domain.models.WeatherSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt

class DeviceTelemetryService(private val context: Context) {

    fun readBatterySnapshot(): BatterySnapshot {
        val intent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull() ?: return BatterySnapshot()

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val percent = if (level >= 0) ((level * 100f) / scale).roundToInt().coerceIn(0, 100) else 0
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 280)
        val statusText = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Charged"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Idle"
            else -> "Discharging"
        }
        return BatterySnapshot(
            percent = percent,
            isCharging = isCharging,
            statusText = statusText,
            temperatureC = tempTenths / 10f
        )
    }

    fun getMediaVolumeFraction(): Float {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 0.5f
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        return (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }

    fun setMediaVolumeFraction(fraction: Float) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = (fraction.coerceIn(0f, 1f) * max).roundToInt()
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    fun readSystemBrightnessFraction(): Float {
        return runCatching {
            val value = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
            (value / 255f).coerceIn(0.05f, 1f)
        }.getOrDefault(0.6f)
    }

    fun canWriteSystemSettings(): Boolean = Settings.System.canWrite(context)

    fun openWifiPanel() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_WIFI)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }
        startSafely(intent, Settings.ACTION_WIFI_SETTINGS)
    }

    fun openBluetoothSettings() = startSafely(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    fun openAirplaneSettings() = startSafely(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
    fun openDisplaySettings() = startSafely(Intent(Settings.ACTION_DISPLAY_SETTINGS))
    fun openSoundPanel() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_VOLUME)
        } else {
            Intent(Settings.ACTION_SOUND_SETTINGS)
        }
        startSafely(intent, Settings.ACTION_SOUND_SETTINGS)
    }
    fun openSystemSettings() = startSafely(Intent(Settings.ACTION_SETTINGS))
    fun openBatterySettings() = startSafely(Intent(Intent.ACTION_POWER_USAGE_SUMMARY), Settings.ACTION_SETTINGS)

    @SuppressLint("WrongConstant")
    fun expandNotificationShade() {
        runCatching {
            val service = context.getSystemService("statusbar")
            val manager = Class.forName("android.app.StatusBarManager")
            val expand = manager.getMethod("expandNotificationsPanel")
            expand.invoke(service)
        }
    }

    private fun startSafely(intent: Intent, fallbackAction: String? = null) {
        runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.onFailure {
            if (fallbackAction != null) {
                runCatching {
                    val fb = Intent(fallbackAction).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    context.startActivity(fb)
                }
            }
        }
    }

    /**
     * Optional no-key Open-Meteo weather lookup when user enables online weather.
     * Falls back gracefully to manual/offline data on any error or missing connectivity.
     */
    suspend fun fetchOptionalWeather(
        city: String,
        fallbackTempC: Int,
        fallbackCondition: String
    ): WeatherSnapshot = withContext(Dispatchers.IO) {
        val trimmed = city.trim()
        if (trimmed.isEmpty()) {
            return@withContext WeatherSnapshot(
                city = "Local",
                tempC = fallbackTempC,
                condition = fallbackCondition,
                isLive = false
            )
        }
        runCatching {
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            val geoUrl = URL("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&format=json")
            val geoJson = httpGet(geoUrl)
            val first = JSONObject(geoJson).optJSONArray("results")?.optJSONObject(0)
                ?: return@runCatching WeatherSnapshot(trimmed, fallbackTempC, fallbackCondition, isLive = false)
            val lat = first.getDouble("latitude")
            val lon = first.getDouble("longitude")
            val resolvedName = first.optString("name", trimmed)

            val wxUrl = URL("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code")
            val wxJson = httpGet(wxUrl)
            val current = JSONObject(wxJson).getJSONObject("current")
            val temp = current.getDouble("temperature_2m").roundToInt()
            val code = current.optInt("weather_code", 0)
            WeatherSnapshot(
                city = resolvedName,
                tempC = temp,
                condition = wmoCodeToCondition(code),
                isLive = true
            )
        }.getOrElse {
            WeatherSnapshot(
                city = trimmed,
                tempC = fallbackTempC,
                condition = fallbackCondition,
                isLive = false
            )
        }
    }

    private fun httpGet(url: URL): String {
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 5000
            readTimeout = 5000
            requestMethod = "GET"
        }
        return try {
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun wmoCodeToCondition(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1, 2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Mist"
        51, 53, 55 -> "Drizzle"
        61, 63, 65 -> "Rain"
        71, 73, 75 -> "Snow"
        80, 81, 82 -> "Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Variable"
    }
}
