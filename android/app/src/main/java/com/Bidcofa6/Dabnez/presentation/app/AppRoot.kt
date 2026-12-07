package com.Bidcofa6.Dabnez.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bidcofa6.Dabnez.core.config.GameConfig
import com.Bidcofa6.Dabnez.core.di.AppViewModelFactory
import com.Bidcofa6.Dabnez.core.navigation.Screen
import com.Bidcofa6.Dabnez.core.theme.TidalPalette
import com.Bidcofa6.Dabnez.presentation.game.GameScreen
import com.Bidcofa6.Dabnez.presentation.gameover.GameOverScreen
import com.Bidcofa6.Dabnez.presentation.levels.LevelSelectPanel
import com.Bidcofa6.Dabnez.presentation.menu.MenuScreen
import com.Bidcofa6.Dabnez.presentation.settings.SettingsPanel
import com.Bidcofa6.Dabnez.presentation.splash.SplashScreen
import com.Bidcofa6.Dabnez.presentation.tutorial.TutorialPanel

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory.Factory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val canGoBack by appViewModel.canGoBack.collectAsStateWithLifecycle()

    BackHandler(enabled = canGoBack) {
        appViewModel.back()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TidalPalette.Abyss)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (
                    fadeIn(tween(GameConfig.SCREEN_FADE_MS)) +
                        scaleIn(initialScale = 0.96f, animationSpec = tween(GameConfig.SCREEN_FADE_MS))
                    ) togetherWith fadeOut(tween(300))
            },
            label = "screens"
        ) { target ->
            when (target) {
                Screen.Splash -> SplashScreen(
                    onFinished = { appViewModel.openMenu() }
                )
                Screen.Menu -> MenuScreen(
                    onPlay = { levelIndex -> appViewModel.push(Screen.Game(levelIndex, 0)) },
                    onLevels = { appViewModel.push(Screen.Levels) },
                    onTutorial = { appViewModel.push(Screen.Tutorial) },
                    onSettings = { appViewModel.push(Screen.Settings) }
                )
                is Screen.Game -> GameScreen(
                    levelIndex = target.levelIndex,
                    attempt = target.attempt,
                    onMenu = { appViewModel.openMenu() },
                    onFinished = { result -> appViewModel.showResult(result) }
                )
                is Screen.GameOver -> GameOverScreen(
                    result = target.result,
                    onPlayAgain = {
                        appViewModel.replaceWithGame(
                            target.result.levelIndex,
                            target.result.attempt + 1
                        )
                    },
                    onNextDrift = { next -> appViewModel.replaceWithGame(next, 0) },
                    onMenu = { appViewModel.openMenu() }
                )
                Screen.Levels -> LevelSelectPanel(
                    onMenu = { appViewModel.back() },
                    onDriftSelected = { levelIndex ->
                        appViewModel.replaceWithGame(levelIndex, 0)
                    }
                )
                Screen.Tutorial -> TutorialPanel(
                    onMenu = { appViewModel.back() }
                )
                Screen.Settings -> SettingsPanel(
                    onMenu = { appViewModel.back() }
                )
            }
        }
    }
}
