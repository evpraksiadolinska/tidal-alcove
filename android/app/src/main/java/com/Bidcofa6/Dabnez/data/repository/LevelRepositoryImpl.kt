package com.Bidcofa6.Dabnez.data.repository

import com.Bidcofa6.Dabnez.core.config.GameConfig
import com.Bidcofa6.Dabnez.data.sample.SampleData
import com.Bidcofa6.Dabnez.domain.model.BoardState
import com.Bidcofa6.Dabnez.domain.model.LevelSpec
import com.Bidcofa6.Dabnez.domain.repository.LevelRepository

class LevelRepositoryImpl : LevelRepository {

    override fun all(): List<LevelSpec> = SampleData.drifts

    override fun spec(levelIndex: Int): LevelSpec {
        val safe = levelIndex.coerceIn(1, GameConfig.TOTAL_DRIFTS)
        return SampleData.drifts[safe - 1]
    }

    override fun fallback(spec: LevelSpec): BoardState = SampleData.fallbackBoard(spec)
}
