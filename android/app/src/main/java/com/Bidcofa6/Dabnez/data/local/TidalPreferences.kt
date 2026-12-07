package com.Bidcofa6.Dabnez.data.local

import android.content.Context
import android.content.SharedPreferences

class TidalPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun int(key: String, fallback: Int): Int = prefs.getInt(key, fallback)

    fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun flag(key: String, fallback: Boolean): Boolean = prefs.getBoolean(key, fallback)

    fun putFlag(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val FILE_NAME = "tidal_alcove_prefs"
        const val KEY_HIGHEST_UNLOCKED = "highest_unlocked"
        const val KEY_LAST_LEVEL = "last_level"
        const val KEY_TOTAL_FISH_FED = "total_fish_fed"
        const val KEY_TUTORIAL_SEEN = "tutorial_seen"
        const val KEY_FLOW_ARROWS = "flow_arrows"
        const val KEY_COLOUR_SAFE = "colour_safe_markers"
        const val KEY_SLOW_PELLET = "slow_pellet"
        fun marksKey(levelIndex: Int): String = "level_${levelIndex}_marks"
        fun bestKey(levelIndex: Int): String = "level_${levelIndex}_best"
    }
}
