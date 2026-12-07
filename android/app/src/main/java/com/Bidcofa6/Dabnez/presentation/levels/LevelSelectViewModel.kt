package com.Bidcofa6.Dabnez.presentation.levels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Bidcofa6.Dabnez.domain.repository.LevelRepository
import com.Bidcofa6.Dabnez.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DriftTile(
    val index: Int,
    val nameRes: Int,
    val unlocked: Boolean,
    val marks: Int,
    val best: Int
)

data class LevelSelectUiState(
    val loaded: Boolean = false,
    val tiles: List<DriftTile> = emptyList(),
    val totalMarks: Int = 0
)

class LevelSelectViewModel(
    private val progressRepository: ProgressRepository,
    private val levelRepository: LevelRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LevelSelectUiState())
    val state: StateFlow<LevelSelectUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val progress = progressRepository.load()
            val tiles = levelRepository.all().map { spec ->
                DriftTile(
                    index = spec.index,
                    nameRes = spec.nameRes,
                    unlocked = spec.index <= progress.highestUnlocked,
                    marks = progress.marks[spec.index] ?: 0,
                    best = progress.best[spec.index] ?: 0
                )
            }
            _state.update { it.copy(loaded = true, tiles = tiles, totalMarks = progress.totalMarks) }
        }
    }
}
