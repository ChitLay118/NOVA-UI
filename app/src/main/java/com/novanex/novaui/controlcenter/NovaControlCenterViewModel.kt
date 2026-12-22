package com.novanex.novaui.controlcenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.novanex.novaui.domain.models.AppearanceMode
import com.novanex.novaui.domain.models.ControlTileType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NovaControlCenterUiState(
    val tiles: List<NovaControlTileState> = emptyList(),
    val brightnessFraction: Float = 0.6f,
    val canWriteBrightness: Boolean = false,
    val volumeFraction: Float = 0.5f,
    val isExpandedFullHeight: Boolean = false
)

class NovaControlCenterViewModel(
    private val repository: NovaControlRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NovaControlCenterUiState())
    val uiState: StateFlow<NovaControlCenterUiState> = _uiState.asStateFlow()

    private var lastAppearanceMode: AppearanceMode = AppearanceMode.DARK_AMOLED_GLASS

    init {
        repository.registerTorchCallback()
        viewModelScope.launch {
            repository.torchEnabled.collect {
                refresh(lastAppearanceMode)
            }
        }
    }

    fun refresh(appearanceMode: AppearanceMode = lastAppearanceMode) {
        lastAppearanceMode = appearanceMode
        _uiState.value = _uiState.value.copy(
            tiles = repository.readTileStates(appearanceMode),
            brightnessFraction = repository.readBrightnessFraction(),
            canWriteBrightness = repository.canWriteSystemSettings(),
            volumeFraction = repository.getMediaVolumeFraction()
        )
    }

    fun setExpandedFullHeight(expanded: Boolean) {
        _uiState.value = _uiState.value.copy(isExpandedFullHeight = expanded)
    }

    fun onTileClicked(type: ControlTileType, onCycleAppearanceMode: () -> Unit) {
        when (type) {
            ControlTileType.WIFI -> repository.openWifiPanel()
            ControlTileType.BLUETOOTH -> repository.openBluetoothSettings()
            ControlTileType.AIRPLANE -> repository.openAirplaneSettings()
            ControlTileType.MOBILE_DATA -> repository.openMobileDataPanel()
            ControlTileType.FLASHLIGHT -> {
                repository.toggleFlashlight()
                refresh(lastAppearanceMode)
            }
            ControlTileType.AUTO_ROTATE -> {
                repository.toggleAutoRotateOrOpenSettings()
                refresh(lastAppearanceMode)
            }
            ControlTileType.DARK_MODE -> {
                onCycleAppearanceMode()
            }
            ControlTileType.BATTERY_SAVER -> repository.openBatterySaverSettings()
            ControlTileType.LOCATION -> repository.openLocationSettings()
            ControlTileType.DISPLAY_SETTINGS -> repository.openDisplaySettings()
        }
    }

    fun onBrightnessChanged(fraction: Float) {
        _uiState.value = _uiState.value.copy(brightnessFraction = fraction.coerceIn(0.05f, 1f))
        repository.setBrightnessFractionIfAllowed(fraction)
    }

    fun onBrightnessChangeFinished() {
        if (!repository.canWriteSystemSettings()) {
            repository.openDisplaySettings()
        }
    }

    fun onVolumeChanged(fraction: Float) {
        _uiState.value = _uiState.value.copy(volumeFraction = fraction.coerceIn(0f, 1f))
        repository.setMediaVolumeFraction(fraction)
    }

    fun openDisplaySettings() = repository.openDisplaySettings()
    fun openSoundPanel() = repository.openSoundPanel()
    fun openSystemSettings() = repository.openSystemSettings()

    override fun onCleared() {
        repository.unregisterTorchCallback()
        super.onCleared()
    }

    class Factory(
        private val repository: NovaControlRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NovaControlCenterViewModel(repository) as T
        }
    }
}
