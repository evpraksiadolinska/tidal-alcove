package com.Bidcofa6.Dabnez.core.di

import android.content.Context
import com.Bidcofa6.Dabnez.data.local.TidalPreferences
import com.Bidcofa6.Dabnez.data.repository.LevelRepositoryImpl
import com.Bidcofa6.Dabnez.data.repository.ProgressRepositoryImpl
import com.Bidcofa6.Dabnez.data.repository.SettingsRepositoryImpl
import com.Bidcofa6.Dabnez.domain.repository.LevelRepository
import com.Bidcofa6.Dabnez.domain.repository.ProgressRepository
import com.Bidcofa6.Dabnez.domain.repository.SettingsRepository
import com.Bidcofa6.Dabnez.domain.usecase.EvaluateDriftUseCase
import com.Bidcofa6.Dabnez.domain.usecase.GenerateLevelUseCase
import com.Bidcofa6.Dabnez.domain.usecase.TideHintUseCase
import com.Bidcofa6.Dabnez.domain.usecase.TraceCurrentUseCase

object ServiceLocator {

    private var progress: ProgressRepository? = null
    private var settings: SettingsRepository? = null
    private var levels: LevelRepository? = null

    private val traceCurrent = TraceCurrentUseCase()
    private val generateLevel = GenerateLevelUseCase(traceCurrent)
    private val evaluateDrift = EvaluateDriftUseCase()
    private val tideHint = TideHintUseCase()

    fun init(context: Context) {
        if (progress != null) return
        val preferences = TidalPreferences(context.applicationContext)
        progress = ProgressRepositoryImpl(preferences)
        settings = SettingsRepositoryImpl(preferences)
        levels = LevelRepositoryImpl()
    }

    fun progressRepository(): ProgressRepository = checkNotNull(progress)

    fun settingsRepository(): SettingsRepository = checkNotNull(settings)

    fun levelRepository(): LevelRepository = checkNotNull(levels)

    fun traceCurrentUseCase(): TraceCurrentUseCase = traceCurrent

    fun generateLevelUseCase(): GenerateLevelUseCase = generateLevel

    fun evaluateDriftUseCase(): EvaluateDriftUseCase = evaluateDrift

    fun tideHintUseCase(): TideHintUseCase = tideHint
}
