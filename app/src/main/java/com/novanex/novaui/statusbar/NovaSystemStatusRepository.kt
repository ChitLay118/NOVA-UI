package com.novanex.novaui.statusbar

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import android.telephony.SignalStrength
import android.telephony.TelephonyManager
import android.text.format.DateFormat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date
import kotlin.math.roundToInt

/**
 * Provides real Android system status information (time, date, battery, Wi-Fi,
 * mobile network type & signal when permitted) with zero hardcoded/fake bars.
 */
class NovaSystemStatusRepository(private val context: Context) {

    private val appContext = context.applicationContext
    private val connectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val wifiManager =
        appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val telephonyManager =
        appContext.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager

    private val _state = MutableStateFlow(readInitialSnapshot())
    val state: StateFlow<NovaStatusBarState> = _state.asStateFlow()

    private var started = false
    private var lastWifiRssiLevel: Int? = null
    private var lastCellSignalLevel: Int? = null

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            refreshNetworkState()
        }

        override fun onLost(network: Network) {
            refreshNetworkState()
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val dbm = networkCapabilities.signalStrength
                if (dbm != Int.MIN_VALUE && dbm != SignalStrength.INVALID) {
                    if (networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                        lastWifiRssiLevel = rssiToLevel(dbm)
                    } else if (networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                        lastCellSignalLevel = rssiToLevel(dbm)
                    }
                }
            }
            refreshNetworkState()
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            updateBatteryFromIntent(intent)
        }
    }

    private val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshClock()
        }
    }

    fun start() {
        if (started) {
            refreshAll()
            return
        }
        started = true
        registerReceivers()
        registerNetworkCallback()
        refreshAll()
    }

    fun stop() {
        if (!started) return
        started = false
        runCatching { appContext.unregisterReceiver(batteryReceiver) }
        runCatching { appContext.unregisterReceiver(timeReceiver) }
        runCatching { connectivityManager?.unregisterNetworkCallback(networkCallback) }
    }

    fun refreshAll() {
        refreshClock()
        refreshBattery()
        refreshNetworkState()
    }

    private fun registerReceivers() {
        runCatching {
            ContextCompat.registerReceiver(
                appContext,
                batteryReceiver,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }
        val timeFilter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        runCatching {
            ContextCompat.registerReceiver(
                appContext,
                timeReceiver,
                timeFilter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }
    }

    private fun registerNetworkCallback() {
        val cm = connectivityManager ?: return
        runCatching {
            val request = NetworkRequest.Builder().build()
            cm.registerNetworkCallback(request, networkCallback)
        }
    }

    private fun readInitialSnapshot(): NovaStatusBarState {
        val (timeStr, dateStr) = readFormattedClock()
        val airplane = isAirplaneModeOn()
        return NovaStatusBarState(
            timeText = timeStr,
            dateText = dateStr,
            isAirplaneMode = airplane
        )
    }

    private fun refreshClock() {
        val (timeStr, dateStr) = readFormattedClock()
        _state.value = _state.value.copy(timeText = timeStr, dateText = dateStr)
    }

    private fun readFormattedClock(): Pair<String, String> {
        val now = Date()
        val timePattern = if (DateFormat.is24HourFormat(appContext)) "HH:mm" else "h:mm"
        val timeStr = DateFormat.format(timePattern, now).toString()
        val dateStr = DateFormat.format("EEE, MMM d", now).toString()
        return timeStr to dateStr
    }

    private fun refreshBattery() {
        val intent = runCatching {
            appContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        updateBatteryFromIntent(intent)
    }

    private fun updateBatteryFromIntent(intent: Intent?) {
        if (intent == null) return
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val percent = if (level >= 0) ((level * 100f) / scale).roundToInt().coerceIn(0, 100) else _state.value.batteryPercent
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val statusText = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Charged"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
            else -> "Discharging"
        }
        _state.value = _state.value.copy(
            batteryPercent = percent,
            isBatteryCharging = charging,
            batteryStatusText = statusText
        )
    }

    @SuppressLint("MissingPermission")
    private fun refreshNetworkState() {
        val airplane = isAirplaneModeOn()
        val cm = connectivityManager
        var wifiConnected = false
        var mobileConnected = false
        var wifiLevel: Int? = lastWifiRssiLevel
        var cellLevel: Int? = lastCellSignalLevel

        runCatching {
            val activeNet = cm?.activeNetwork
            val caps = activeNet?.let { cm.getNetworkCapabilities(it) }
            if (caps != null) {
                wifiConnected = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                mobileConnected = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val dbm = caps.signalStrength
                    if (dbm != Int.MIN_VALUE && dbm != SignalStrength.INVALID) {
                        if (wifiConnected) wifiLevel = rssiToLevel(dbm)
                        if (mobileConnected) cellLevel = rssiToLevel(dbm)
                    }
                }
            }
            if (!wifiConnected) {
                @Suppress("DEPRECATION")
                cm?.allNetworks?.forEach { net ->
                    val nc = cm.getNetworkCapabilities(net)
                    if (nc?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true &&
                        nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    ) {
                        wifiConnected = true
                    }
                    if (nc?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true &&
                        nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    ) {
                        mobileConnected = true
                    }
                }
            }
        }

        if (wifiConnected && wifiLevel == null) {
            wifiLevel = readLegacyWifiLevel()
        } else if (!wifiConnected) {
            wifiLevel = null
        }

        val hasSim = readHasSimCard()
        if (!hasSim || airplane) {
            cellLevel = null
        } else if (cellLevel == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            cellLevel = runCatching {
                telephonyManager?.signalStrength?.level?.coerceIn(0, 4)
            }.getOrNull()
        }

        val netType = if (airplane || !hasSim) "" else readNetworkTypeLabel()

        _state.value = _state.value.copy(
            isAirplaneMode = airplane,
            isWifiConnected = wifiConnected,
            wifiSignalLevel = wifiLevel,
            isMobileConnected = mobileConnected,
            mobileSignalLevel = cellLevel,
            hasSimCard = hasSim,
            networkTypeLabel = netType
        )
    }

    @Suppress("DEPRECATION")
    private fun readLegacyWifiLevel(): Int? {
        return runCatching {
            val info = wifiManager?.connectionInfo ?: return null
            val rssi = info.rssi
            if (rssi == -127 || rssi == 0) return null
            rssiToLevel(rssi)
        }.getOrNull()
    }

    private fun rssiToLevel(rssiDbm: Int): Int {
        return when {
            rssiDbm >= -55 -> 4
            rssiDbm >= -67 -> 3
            rssiDbm >= -78 -> 2
            rssiDbm >= -88 -> 1
            else -> 0
        }
    }

    private fun isAirplaneModeOn(): Boolean {
        return runCatching {
            Settings.Global.getInt(appContext.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        }.getOrDefault(false)
    }

    private fun readHasSimCard(): Boolean {
        val tm = telephonyManager ?: return false
        return runCatching {
            tm.simState == TelephonyManager.SIM_STATE_READY
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    private fun readNetworkTypeLabel(): String {
        val tm = telephonyManager ?: return ""
        val hasPhonePerm = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPhonePerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return ""
        }
        return runCatching {
            @Suppress("DEPRECATION")
            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                tm.dataNetworkType
            } else {
                tm.networkType
            }
            when (type) {
                TelephonyManager.NETWORK_TYPE_NR -> "5G"
                TelephonyManager.NETWORK_TYPE_LTE -> "4G"
                TelephonyManager.NETWORK_TYPE_HSPAP,
                TelephonyManager.NETWORK_TYPE_HSPA,
                TelephonyManager.NETWORK_TYPE_HSDPA,
                TelephonyManager.NETWORK_TYPE_HSUPA,
                TelephonyManager.NETWORK_TYPE_UMTS,
                TelephonyManager.NETWORK_TYPE_EVDO_0,
                TelephonyManager.NETWORK_TYPE_EVDO_A,
                TelephonyManager.NETWORK_TYPE_EVDO_B,
                TelephonyManager.NETWORK_TYPE_TD_SCDMA -> "3G"
                TelephonyManager.NETWORK_TYPE_EDGE -> "E"
                TelephonyManager.NETWORK_TYPE_GPRS,
                TelephonyManager.NETWORK_TYPE_CDMA,
                TelephonyManager.NETWORK_TYPE_1xRTT,
                TelephonyManager.NETWORK_TYPE_IDEN -> "2G"
                else -> ""
            }
        }.getOrDefault("")
    }
}
