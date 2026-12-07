package com.Bidcofa6.Dabnez.data.repository

import com.Bidcofa6.Dabnez.data.local.TidalPreferences
import com.Bidcofa6.Dabnez.domain.model.GameSettings
import com.Bidcofa6.Dabnez.domain.repository.SettingsRepository

class SettingsRepositoryImpl(
    private val preferences: TidalPreferences
) : SettingsRepository {

    override fun load(): GameSettings = GameSettings(
        flowArrows = preferences.flag(TidalPreferences.KEY_FLOW_ARROWS, true),
        colourSafeMarkers = preferences.flag(TidalPreferences.KEY_COLOUR_SAFE, false),
        slowPellet = preferences.flag(TidalPreferences.KEY_SLOW_PELLET, false)
    )

    override fun setFlowArrows(value: Boolean) {
        preferences.putFlag(TidalPreferences.KEY_FLOW_ARROWS, value)
    }

    override fun setColourSafeMarkers(value: Boolean) {
        preferences.putFlag(TidalPreferences.KEY_COLOUR_SAFE, value)
    }

    override fun setSlowPellet(value: Boolean) {
        preferences.putFlag(TidalPreferences.KEY_SLOW_PELLET, value)
    }
}
