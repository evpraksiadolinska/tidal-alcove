package com.Bidcofa6.Dabnez.domain.repository

import com.Bidcofa6.Dabnez.domain.model.BoardState
import com.Bidcofa6.Dabnez.domain.model.LevelSpec

interface LevelRepository {
    fun all(): List<LevelSpec>
    fun spec(levelIndex: Int): LevelSpec
    fun fallback(spec: LevelSpec): BoardState
}
