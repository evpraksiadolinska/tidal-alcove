package com.Bidcofa6.Dabnez.presentation.game.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Bidcofa6.Dabnez.core.config.GameConfig
import kotlin.math.floor

data class BoardMetrics(
    val tile: Dp,
    val frame: Dp,
    val gap: Dp
) {
    val boardWidth: Dp
        get() = tile * GameConfig.COLS + frame * 2

    val boardHeight: Dp
        get() = tile * GameConfig.ROWS + frame * 2 + gap

    val bandWidth: Dp
        get() = tile * GameConfig.COLS

    val surfaceHeight: Dp
        get() = tile * GameConfig.SURFACE_ROWS

    val deepHeight: Dp
        get() = tile * (GameConfig.ROWS - GameConfig.SURFACE_ROWS)

    fun offsetX(col: Int): Dp = frame + tile * col

    fun offsetY(row: Int): Dp =
        frame + tile * row + if (row >= GameConfig.SURFACE_ROWS) gap else 0.dp

    fun centerX(col: Int): Dp = offsetX(col) + tile / 2

    fun centerY(row: Int): Dp = offsetY(row) + tile / 2
}

object BoardLayout {
    private const val FRAME_PAD = 6
    private const val FRAME_BORDER = 2
    private const val GAP = 14

    fun measure(availableWidth: Dp, availableHeight: Dp): BoardMetrics {
        val frame = (FRAME_PAD + FRAME_BORDER).dp
        val gap = GAP.dp
        val widthBudget = minOf(availableWidth, 380.dp) - frame * 2
        val heightBudget = availableHeight - frame * 2 - gap
        val fromWidth = floor(widthBudget.value / GameConfig.COLS)
        val fromHeight = floor(heightBudget.value / GameConfig.ROWS)
        val side = minOf(fromWidth, fromHeight).coerceIn(34f, 76f)
        return BoardMetrics(tile = side.dp, frame = frame, gap = gap)
    }
}
