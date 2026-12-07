package com.Bidcofa6.Dabnez.domain.repository

import com.Bidcofa6.Dabnez.domain.model.DriftResult
import com.Bidcofa6.Dabnez.domain.model.GameProgress

interface ProgressRepository {
    fun load(): GameProgress
    fun record(result: DriftResult)
    fun rememberLevel(levelIndex: Int)
    fun markTutorialSeen()
    fun reset()
}
