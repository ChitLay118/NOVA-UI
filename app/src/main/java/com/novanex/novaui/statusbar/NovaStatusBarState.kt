package com.novanex.novaui.statusbar

data class NovaStatusBarState(
    val timeText: String = "",
    val dateText: String = "",
    val isWifiConnected: Boolean = false,
    val wifiSignalLevel: Int? = null, // 0..4 when actually reported
    val isMobileConnected: Boolean = false,
    val mobileSignalLevel: Int? = null, // 0..4 when actually reported
    val networkTypeLabel: String = "", // e.g., "5G", "4G", "LTE", "3G", "E", or ""
    val hasSimCard: Boolean = false,
    val isAirplaneMode: Boolean = false,
    val batteryPercent: Int = 0,
    val isBatteryCharging: Boolean = false,
    val batteryStatusText: String = ""
) {
    val activeNetworkSummary: String
        get() = when {
            isAirplaneMode -> "Airplane"
            isWifiConnected -> "Wi-Fi"
            isMobileConnected && networkTypeLabel.isNotBlank() -> networkTypeLabel
            isMobileConnected -> "Mobile"
            else -> "Offline"
        }
}
