package com.Bidcofa6.Dabnez.core.navigation

import com.Bidcofa6.Dabnez.domain.model.DriftResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val levelIndex: Int, val attempt: Int) : Screen
    data class GameOver(val result: DriftResult) : Screen
    data object Levels : Screen
    data object Tutorial : Screen
    data object Settings : Screen
}
