package com.Bidcofa6.Dabnez.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Bidcofa6.Dabnez.core.config.GameConfig
import com.Bidcofa6.Dabnez.domain.model.DriftResult
import com.Bidcofa6.Dabnez.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameOverUiState(
    val loaded: Boolean = false,
    val hasNextDrift: Boolean = false,
    val nextDrift: Int = 1,
    val bestReleases: Int = 0,
    val totalMarks: Int = 0
)

class GameOverViewModel(
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    fun load(result: DriftResult) {
        viewModelScope.launch {
            val progress = progressRepository.load()
            val next = (result.levelIndex + 1).coerceAtMost(GameConfig.TOTAL_DRIFTS)
            _state.update {
                it.copy(
                    loaded = true,
                    hasNextDrift = result.won &&
                        result.levelIndex < GameConfig.TOTAL_DRIFTS &&
                        progress.highestUnlocked >= next,
                    nextDrift = next,
                    bestReleases = progress.best[result.levelIndex] ?: 0,
                    totalMarks = progress.totalMarks
                )
            }
        }
    }
}
