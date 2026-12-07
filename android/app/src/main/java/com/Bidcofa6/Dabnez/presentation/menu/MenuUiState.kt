package com.Bidcofa6.Dabnez.presentation.menu

import com.Bidcofa6.Dabnez.core.config.GameConfig

data class MenuUiState(
    val loaded: Boolean = false,
    val nextLevel: Int = 1,
    val nextLevelNameRes: Int = 0,
    val gyre: Int = 1,
    val fishCount: Int = 0,
    val par: Int = 1,
    val totalFishFed: Int = 0,
    val bestReleases: Int = 0,
    val totalMarks: Int = 0,
    val maxMarks: Int = GameConfig.MAX_TIDE_MARKS
) {
    val statCardsVisible: Boolean
        get() = totalFishFed > 0 && bestReleases > 0
}
