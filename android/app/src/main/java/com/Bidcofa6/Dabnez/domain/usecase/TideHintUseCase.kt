package com.Bidcofa6.Dabnez.domain.usecase

import com.Bidcofa6.Dabnez.domain.model.BoardState
import com.Bidcofa6.Dabnez.domain.model.FishMarker
import com.Bidcofa6.Dabnez.domain.model.RoutePlan
import com.Bidcofa6.Dabnez.domain.model.Tile

class TideHintUseCase {

    operator fun invoke(
        board: BoardState,
        tiles: List<Tile>,
        fish: List<FishMarker>
    ): Int? {
        val unfed = fish.filter { !it.fed }.map { it.cell }.toSet()
        if (unfed.isEmpty()) return null
        val ranked = board.plans.sortedWith(
            compareByDescending<RoutePlan> { plan ->
                plan.cells.count { it in unfed }
            }.thenBy { plan ->
                plan.turns.count { (cell, turns) -> tiles[cell].rotation != normalise(turns) }
            }
        )
        for (plan in ranked) {
            if (plan.cells.none { it in unfed }) continue
            for (cell in plan.cells) {
                val wanted = plan.turns[cell] ?: continue
                val tile = tiles[cell]
                if (!tile.rotatable) continue
                if (tile.rotation != normalise(wanted)) return cell
            }
        }
        return null
    }

    private fun normalise(turns: Int): Int = ((turns % 4) + 4) % 4
}
