package com.Bidcofa6.Dabnez.domain.usecase

import com.Bidcofa6.Dabnez.core.config.GameConfig
import com.Bidcofa6.Dabnez.domain.model.Direction
import com.Bidcofa6.Dabnez.domain.model.RouteOutcome
import com.Bidcofa6.Dabnez.domain.model.RouteTrace
import com.Bidcofa6.Dabnez.domain.model.Tile
import com.Bidcofa6.Dabnez.domain.model.TileType
import com.Bidcofa6.Dabnez.domain.model.TraceStep

class TraceCurrentUseCase {

    operator fun invoke(tiles: List<Tile>): RouteTrace {
        val intake = tiles.firstOrNull { it.type == TileType.INTAKE } ?: return RouteTrace.Empty
        val steps = mutableListOf(
            TraceStep(intake.cell, intake.col, intake.row, null, intake.port)
        )
        val visited = mutableSetOf(intake.cell)
        var current = intake
        var heading = intake.port
        var guard = 0

        while (guard < GameConfig.TRACE_STEP_LIMIT) {
            guard++
            val nextCol = current.col + heading.deltaCol
            val nextRow = current.row + heading.deltaRow
            if (nextCol !in 0 until GameConfig.COLS || nextRow !in 0 until GameConfig.ROWS) {
                return RouteTrace(steps, RouteOutcome.DEAD_END, -1)
            }
            val next = tiles[nextRow * GameConfig.COLS + nextCol]
            val incoming = heading.opposite()
            val crossing = (current.row < GameConfig.SURFACE_ROWS) != (nextRow < GameConfig.SURFACE_ROWS)

            if (next.type == TileType.ICE_BLOCK || next.type == TileType.INTAKE) {
                return RouteTrace(steps, RouteOutcome.DEAD_END, -1)
            }
            if (crossing && !next.shaft) {
                return RouteTrace(steps, RouteOutcome.DEAD_END, -1)
            }

            val outgoing: Direction? = resolveExit(next, heading, incoming)
            if (next.type == TileType.OUTLET) {
                return if (next.port == incoming) {
                    RouteTrace(
                        steps + TraceStep(next.cell, next.col, next.row, incoming, null),
                        RouteOutcome.COMPLETE,
                        -1
                    )
                } else {
                    RouteTrace(steps, RouteOutcome.DEAD_END, -1)
                }
            }
            if (outgoing == null) {
                return RouteTrace(steps, RouteOutcome.DEAD_END, -1)
            }
            if (!visited.add(next.cell)) {
                val loopStart = steps.indexOfFirst { it.cell == next.cell }
                return RouteTrace(
                    steps + TraceStep(next.cell, next.col, next.row, incoming, outgoing),
                    RouteOutcome.GYRE,
                    loopStart
                )
            }
            steps += TraceStep(next.cell, next.col, next.row, incoming, outgoing)
            current = next
            heading = outgoing
        }
        return RouteTrace(steps, RouteOutcome.DEAD_END, -1)
    }

    private fun resolveExit(
        tile: Tile,
        heading: Direction,
        incoming: Direction
    ): Direction? = when (tile.type) {
        TileType.SHAFT_DOWN ->
            if (!heading.vertical) heading
            else if (heading == Direction.SOUTH) heading
            else null
        TileType.SHAFT_UP ->
            if (!heading.vertical) heading
            else if (heading == Direction.NORTH) heading
            else null
        TileType.OUTLET -> null
        else -> {
            val ports = tile.ports()
            if (incoming in ports) ports.firstOrNull { it != incoming } else null
        }
    }
}
