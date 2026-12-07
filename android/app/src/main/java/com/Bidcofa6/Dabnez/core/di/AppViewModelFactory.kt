package com.Bidcofa6.Dabnez.core.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.Bidcofa6.Dabnez.presentation.app.AppViewModel
import com.Bidcofa6.Dabnez.presentation.game.GameViewModel
import com.Bidcofa6.Dabnez.presentation.gameover.GameOverViewModel
import com.Bidcofa6.Dabnez.presentation.levels.LevelSelectViewModel
import com.Bidcofa6.Dabnez.presentation.menu.MenuViewModel
import com.Bidcofa6.Dabnez.presentation.settings.SettingsViewModel
import com.Bidcofa6.Dabnez.presentation.splash.SplashViewModel

object AppViewModelFactory {

    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { AppViewModel() }
        initializer { SplashViewModel() }
        initializer {
            MenuViewModel(
                progressRepository = ServiceLocator.progressRepository(),
                levelRepository = ServiceLocator.levelRepository()
            )
        }
        initializer {
            GameViewModel(
                levelRepository = ServiceLocator.levelRepository(),
                progressRepository = ServiceLocator.progressRepository(),
                settingsRepository = ServiceLocator.settingsRepository(),
                generateLevel = ServiceLocator.generateLevelUseCase(),
                traceCurrent = ServiceLocator.traceCurrentUseCase(),
                evaluateDrift = ServiceLocator.evaluateDriftUseCase(),
                tideHint = ServiceLocator.tideHintUseCase()
            )
        }
        initializer { GameOverViewModel(ServiceLocator.progressRepository()) }
        initializer {
            LevelSelectViewModel(
                progressRepository = ServiceLocator.progressRepository(),
                levelRepository = ServiceLocator.levelRepository()
            )
        }
        initializer {
            SettingsViewModel(
                settingsRepository = ServiceLocator.settingsRepository(),
                progressRepository = ServiceLocator.progressRepository()
            )
        }
    }
}
