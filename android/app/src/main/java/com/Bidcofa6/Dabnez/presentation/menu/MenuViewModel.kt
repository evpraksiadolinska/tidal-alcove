package com.Bidcofa6.Dabnez.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Bidcofa6.Dabnez.domain.repository.LevelRepository
import com.Bidcofa6.Dabnez.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(
    private val progressRepository: ProgressRepository,
    private val levelRepository: LevelRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val progress = progressRepository.load()
            val spec = levelRepository.spec(progress.highestUnlocked)
            _state.update {
                it.copy(
                    loaded = true,
                    nextLevel = spec.index,
                    nextLevelNameRes = spec.nameRes,
                    gyre = spec.gyre,
                    fishCount = spec.fishCount,
                    par = spec.par,
                    totalFishFed = progress.totalFishFed,
                    bestReleases = progress.best[spec.index] ?: 0,
                    totalMarks = progress.totalMarks
                )
            }
        }
    }
}
