package com.Bidcofa6.Dabnez.domain.repository

import com.Bidcofa6.Dabnez.domain.model.GameSettings

interface SettingsRepository {
    fun load(): GameSettings
    fun setFlowArrows(value: Boolean)
    fun setColourSafeMarkers(value: Boolean)
    fun setSlowPellet(value: Boolean)
}
