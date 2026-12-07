package com.Bidcofa6.Dabnez.data.sample

import com.Bidcofa6.Dabnez.R
import com.Bidcofa6.Dabnez.core.config.GameConfig
import com.Bidcofa6.Dabnez.domain.model.BoardState
import com.Bidcofa6.Dabnez.domain.model.Depth
import com.Bidcofa6.Dabnez.domain.model.Direction
import com.Bidcofa6.Dabnez.domain.model.FishMarker
import com.Bidcofa6.Dabnez.domain.model.LevelSpec
import com.Bidcofa6.Dabnez.domain.model.RoutePlan
import com.Bidcofa6.Dabnez.domain.model.Tile
import com.Bidcofa6.Dabnez.domain.model.TileType

object SampleData {

    private val driftNames = listOf(
        R.string.drift_1,
        R.string.drift_2,
        R.string.drift_3,
        R.string.drift_4,
        R.string.drift_5,
        R.string.drift_6,
        R.string.drift_7,
        R.string.drift_8,
        R.string.drift_9,
        R.string.drift_10,
        R.string.drift_11,
        R.string.drift_12
    )

    private val fishPerDrift = listOf(3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8)
    private val parPerDrift = listOf(1, 2, 2, 2, 3, 3, 3, 3, 4, 4, 4, 4)
    private val icePerDrift = listOf(0, 0, 0, 0, 1, 1, 2, 2, 2, 3, 3, 3)

    val drifts: List<LevelSpec> = (1..GameConfig.TOTAL_DRIFTS).map { index ->
        LevelSpec(
            index = index,
            nameRes = driftNames[index - 1],
            gyre = ((index - 1) / GameConfig.DRIFTS_PER_GYRE) + 1,
            fishCount = fishPerDrift[index - 1],
            par = parPerDrift[index - 1],
            iceCount = icePerDrift[index - 1],
            requireDeep = index >= 3
        )
    }

    fun fallbackBoard(spec: LevelSpec): BoardState {
        val cols = GameConfig.COLS
        val rows = GameConfig.ROWS
        val lane = 1
        val intakeCell = lane * cols
        val outletCell = lane * cols + (cols - 1)
        val laneCells = listOf(lane * cols + 1, lane * cols + 2, lane * cols + 3)

        val tiles = (0 until cols * rows).map { cell ->
            val col = cell % cols
            val row = cell / cols
            when (cell) {
                intakeCell -> Tile(cell, col, row, TileType.INTAKE, port = Direction.EAST)
                outletCell -> Tile(cell, col, row, TileType.OUTLET, port = Direction.WEST)
                in laneCells -> Tile(cell, col, row, TileType.STRAIGHT, turns = 2)
                else -> {
                    val decor = if ((col + row) % 3 == 0) TileType.ELBOW else TileType.STRAIGHT
                    Tile(cell, col, row, decor, turns = (col + row) % 4)
                }
            }
        }

        val plan = RoutePlan(
            turns = laneCells.associateWith { 1 },
            cells = listOf(intakeCell) + laneCells + listOf(outletCell)
        )

        val fish = listOf(
            FishMarker(cell = laneCells.first(), depth = Depth.SURFACE),
            FishMarker(cell = laneCells.last(), depth = Depth.SURFACE)
        )

        return BoardState(
            tiles = tiles,
            fish = fish,
            seed = spec.index.toLong(),
            attempt = 0,
            plans = listOf(plan)
        )
    }
}
