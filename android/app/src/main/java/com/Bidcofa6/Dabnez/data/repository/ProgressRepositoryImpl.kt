package com.Bidcofa6.Dabnez.data.repository

import com.Bidcofa6.Dabnez.core.config.GameConfig
import com.Bidcofa6.Dabnez.data.local.TidalPreferences
import com.Bidcofa6.Dabnez.domain.model.DriftResult
import com.Bidcofa6.Dabnez.domain.model.GameProgress
import com.Bidcofa6.Dabnez.domain.repository.ProgressRepository

class ProgressRepositoryImpl(
    private val preferences: TidalPreferences
) : ProgressRepository {

    override fun load(): GameProgress {
        val marks = HashMap<Int, Int>()
        val best = HashMap<Int, Int>()
        for (level in 1..GameConfig.TOTAL_DRIFTS) {
            val mark = preferences.int(TidalPreferences.marksKey(level), 0)
            if (mark > 0) marks[level] = mark
            val bestRun = preferences.int(TidalPreferences.bestKey(level), 0)
            if (bestRun > 0) best[level] = bestRun
        }
        return GameProgress(
            highestUnlocked = preferences.int(TidalPreferences.KEY_HIGHEST_UNLOCKED, 1)
                .coerceIn(1, GameConfig.TOTAL_DRIFTS),
            lastLevel = preferences.int(TidalPreferences.KEY_LAST_LEVEL, 1)
                .coerceIn(1, GameConfig.TOTAL_DRIFTS),
            totalFishFed = preferences.int(TidalPreferences.KEY_TOTAL_FISH_FED, 0),
            tutorialSeen = preferences.flag(TidalPreferences.KEY_TUTORIAL_SEEN, false),
            marks = marks,
            best = best
        )
    }

    override fun record(result: DriftResult) {
        val fed = preferences.int(TidalPreferences.KEY_TOTAL_FISH_FED, 0)
        preferences.putInt(TidalPreferences.KEY_TOTAL_FISH_FED, fed + result.fishFed)
        preferences.putInt(TidalPreferences.KEY_LAST_LEVEL, result.levelIndex)
        if (!result.won) return

        val marksKey = TidalPreferences.marksKey(result.levelIndex)
        val storedMarks = preferences.int(marksKey, 0)
        if (result.marks > storedMarks) preferences.putInt(marksKey, result.marks)

        val bestKey = TidalPreferences.bestKey(result.levelIndex)
        val storedBest = preferences.int(bestKey, 0)
        if (storedBest == 0 || result.releases < storedBest) {
            preferences.putInt(bestKey, result.releases)
        }

        val unlocked = preferences.int(TidalPreferences.KEY_HIGHEST_UNLOCKED, 1)
        val next = (result.levelIndex + 1).coerceAtMost(GameConfig.TOTAL_DRIFTS)
        if (next > unlocked) preferences.putInt(TidalPreferences.KEY_HIGHEST_UNLOCKED, next)
    }

    override fun rememberLevel(levelIndex: Int) {
        preferences.putInt(TidalPreferences.KEY_LAST_LEVEL, levelIndex)
    }

    override fun markTutorialSeen() {
        preferences.putFlag(TidalPreferences.KEY_TUTORIAL_SEEN, true)
    }

    override fun reset() {
        preferences.clear()
    }
}
