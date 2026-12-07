package com.Bidcofa6.Dabnez.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Bidcofa6.Dabnez.domain.model.GameSettings
import com.Bidcofa6.Dabnez.domain.repository.ProgressRepository
import com.Bidcofa6.Dabnez.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: GameSettings = GameSettings(),
    val confirmVisible: Boolean = false,
    val resetDone: Boolean = false
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = settingsRepository.load()
            _state.update { it.copy(settings = loaded) }
        }
    }

    fun toggleFlowArrows() {
        val value = !_state.value.settings.flowArrows
        viewModelScope.launch { settingsRepository.setFlowArrows(value) }
        _state.update { it.copy(settings = it.settings.copy(flowArrows = value)) }
    }

    fun toggleColourSafe() {
        val value = !_state.value.settings.colourSafeMarkers
        viewModelScope.launch { settingsRepository.setColourSafeMarkers(value) }
        _state.update { it.copy(settings = it.settings.copy(colourSafeMarkers = value)) }
    }

    fun toggleSlowPellet() {
        val value = !_state.value.settings.slowPellet
        viewModelScope.launch { settingsRepository.setSlowPellet(value) }
        _state.update { it.copy(settings = it.settings.copy(slowPellet = value)) }
    }

    fun askReset() {
        _state.update { it.copy(confirmVisible = true) }
    }

    fun cancelReset() {
        _state.update { it.copy(confirmVisible = false) }
    }

    fun confirmReset() {
        viewModelScope.launch {
            progressRepository.reset()
            val reloaded = settingsRepository.load()
            _state.update {
                it.copy(settings = reloaded, confirmVisible = false, resetDone = true)
            }
        }
    }

    fun consumeResetDone() {
        _state.update { it.copy(resetDone = false) }
    }
}
