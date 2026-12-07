package com.Bidcofa6.Dabnez.presentation.game

import com.Bidcofa6.Dabnez.core.config.GameConfig
import com.Bidcofa6.Dabnez.domain.model.DriftResult
import com.Bidcofa6.Dabnez.domain.model.FishMarker
import com.Bidcofa6.Dabnez.domain.model.GameSettings
import com.Bidcofa6.Dabnez.domain.model.RouteTrace
import com.Bidcofa6.Dabnez.domain.model.Tile

enum class GamePhase { LOADING, IDLE, RELEASING, RESOLVING }

enum class BannerKind { NONE, GYRE, LOST }

sealed interface GameEvent {
    data class Finished(val result: DriftResult) : GameEvent
}

data class GameUiState(
    val phase: GamePhase = GamePhase.LOADING,
    val levelIndex: Int = 1,
    val levelNameRes: Int = 0,
    val gyre: Int = 1,
    val seed: Long = 0L,
    val tiles: List<Tile> = emptyList(),
    val fish: List<FishMarker> = emptyList(),
    val trace: RouteTrace = RouteTrace.Empty,
    val par: Int = 1,
    val pellets: Int = 0,
    val releases: Int = 0,
    val refundsLeft: Int = GameConfig.MAX_GYRE_REFUNDS,
    val pelletIndex: Int = -1,
    val banner: BannerKind = BannerKind.NONE,
    val hintCell: Int? = null,
    val paused: Boolean = false,
    val settings: GameSettings = GameSettings(),
    val tutorialStep: Int = 0,
    val tutorialVisible: Boolean = false
) {
    val fishFed: Int
        get() = fish.count { it.fed }

    val fishTotal: Int
        get() = fish.size

    val ready: Boolean
        get() = phase == GamePhase.IDLE && !paused

    val canDrop: Boolean
        get() = ready && pellets > 0

    val canHint: Boolean
        get() = ready && pellets > 1

    val lastPellet: Boolean
        get() = pellets == 1
}
