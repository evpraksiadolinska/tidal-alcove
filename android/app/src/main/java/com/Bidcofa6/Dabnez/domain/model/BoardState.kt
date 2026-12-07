package com.Bidcofa6.Dabnez.domain.model

data class FishMarker(
    val cell: Int,
    val depth: Depth,
    val fed: Boolean = false
)

enum class RouteOutcome { COMPLETE, GYRE, DEAD_END }

data class TraceStep(
    val cell: Int,
    val col: Int,
    val row: Int,
    val incoming: Direction?,
    val outgoing: Direction?
)

data class RouteTrace(
    val steps: List<TraceStep>,
    val outcome: RouteOutcome,
    val loopStart: Int
) {
    val cells: List<Int>
        get() = steps.map { it.cell }

    companion object {
        val Empty = RouteTrace(emptyList(), RouteOutcome.DEAD_END, -1)
    }
}

data class RoutePlan(
    val turns: Map<Int, Int>,
    val cells: List<Int>
)

data class BoardState(
    val tiles: List<Tile>,
    val fish: List<FishMarker>,
    val seed: Long,
    val attempt: Int,
    val plans: List<RoutePlan>
)

data class LevelSpec(
    val index: Int,
    val nameRes: Int,
    val gyre: Int,
    val fishCount: Int,
    val par: Int,
    val iceCount: Int,
    val requireDeep: Boolean
) {
    val pelletBudget: Int
        get() = par + 2
}

data class GameProgress(
    val highestUnlocked: Int = 1,
    val lastLevel: Int = 1,
    val totalFishFed: Int = 0,
    val tutorialSeen: Boolean = false,
    val marks: Map<Int, Int> = emptyMap(),
    val best: Map<Int, Int> = emptyMap()
) {
    val totalMarks: Int
        get() = marks.values.sum()
}

data class GameSettings(
    val flowArrows: Boolean = true,
    val colourSafeMarkers: Boolean = false,
    val slowPellet: Boolean = false
)

data class DriftResult(
    val levelIndex: Int,
    val attempt: Int,
    val won: Boolean,
    val releases: Int,
    val par: Int,
    val fishFed: Int,
    val fishTotal: Int,
    val marks: Int
)
