package com.Bidcofa6.Dabnez.presentation.game.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Bidcofa6.Dabnez.R
import com.Bidcofa6.Dabnez.core.config.GameConfig
import com.Bidcofa6.Dabnez.core.theme.TidalPalette
import com.Bidcofa6.Dabnez.domain.model.Depth
import com.Bidcofa6.Dabnez.domain.model.FishMarker
import com.Bidcofa6.Dabnez.domain.model.RouteOutcome
import com.Bidcofa6.Dabnez.domain.model.RouteTrace
import com.Bidcofa6.Dabnez.domain.model.Tile

@Composable
fun CurrentBoard(
    tiles: List<Tile>,
    fish: List<FishMarker>,
    trace: RouteTrace,
    metrics: BoardMetrics,
    showArrows: Boolean,
    colourSafe: Boolean,
    hintCell: Int?,
    pelletIndex: Int,
    onTileTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(metrics.boardWidth, metrics.boardHeight)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(
                    2.dp,
                    TidalPalette.Secondary.copy(alpha = 0.55f),
                    RoundedCornerShape(24.dp)
                )
        )
        Box(
            modifier = Modifier
                .offset(metrics.frame, metrics.frame)
                .size(metrics.bandWidth, metrics.surfaceHeight)
                .background(
                    Brush.verticalGradient(
                        listOf(TidalPalette.Surface1, TidalPalette.Surface3)
                    ),
                    RoundedCornerShape(16.dp)
                )
        )
        Box(
            modifier = Modifier
                .offset(
                    metrics.frame,
                    metrics.frame + metrics.surfaceHeight + metrics.gap
                )
                .size(metrics.bandWidth, metrics.deepHeight)
                .background(
                    Brush.verticalGradient(
                        listOf(TidalPalette.DeepUpper, TidalPalette.Abyss)
                    ),
                    RoundedCornerShape(16.dp)
                )
        )
        ThermoclineDivider(
            width = metrics.bandWidth,
            height = metrics.gap,
            modifier = Modifier.offset(metrics.frame, metrics.frame + metrics.surfaceHeight)
        )

        tiles.forEach { tile ->
            CurrentTile(
                tile = tile,
                side = metrics.tile,
                highlighted = hintCell == tile.cell,
                onTap = onTileTap,
                modifier = Modifier.offset(metrics.offsetX(tile.col), metrics.offsetY(tile.row))
            )
        }

        FlowPreviewOverlay(
            trace = trace,
            metrics = metrics,
            showArrows = showArrows,
            modifier = Modifier.matchParentSize()
        )

        fish.forEach { marker ->
            val col = marker.cell % GameConfig.COLS
            val row = marker.cell / GameConfig.COLS
            FishMarkerView(
                marker = marker,
                side = metrics.tile,
                colourSafe = colourSafe,
                modifier = Modifier.offset(metrics.offsetX(col), metrics.offsetY(row))
            )
        }

        PelletSprite(
            trace = trace,
            metrics = metrics,
            pelletIndex = pelletIndex
        )
    }
}

@Composable
private fun ThermoclineDivider(
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(width, height),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(
                color = TidalPalette.Surface3.copy(alpha = 0.7f),
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(8.dp.toPx(), 6.dp.toPx()),
                    0f
                )
            )
        }
        Text(
            text = stringResource(R.string.thermocline),
            style = MaterialTheme.typography.labelSmall,
            color = TidalPalette.Secondary,
            modifier = Modifier
                .background(TidalPalette.IceBackground.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
        )
    }
}

@Composable
private fun FlowPreviewOverlay(
    trace: RouteTrace,
    metrics: BoardMetrics,
    showArrows: Boolean,
    modifier: Modifier = Modifier
) {
    if (trace.steps.size < 2) return
    val transition = rememberInfiniteTransition(label = "flow")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(GameConfig.PREVIEW_DASH_CYCLE_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dash"
    )
    val stroke = when (trace.outcome) {
        RouteOutcome.DEAD_END -> TidalPalette.WarnCoral
        RouteOutcome.GYRE -> TidalPalette.Primary
        RouteOutcome.COMPLETE -> TidalPalette.Primary
    }
    Canvas(modifier = modifier) {
        val path = Path()
        trace.steps.forEachIndexed { index, step ->
            val x = metrics.centerX(step.col).toPx()
            val y = metrics.centerY(step.row).toPx()
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        if (trace.outcome == RouteOutcome.GYRE) {
            drawPath(
                path = path,
                color = TidalPalette.KrillAmber.copy(alpha = 0.55f),
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        drawPath(
            path = path,
            color = stroke.copy(alpha = 0.3f),
            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = path,
            color = stroke.copy(alpha = 0.85f),
            style = Stroke(
                width = 6.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(14.dp.toPx(), 10.dp.toPx()),
                    phase * 24.dp.toPx()
                )
            )
        )
        if (showArrows) {
            trace.steps.forEachIndexed { index, step ->
                if (index % 2 != 1) return@forEachIndexed
                val direction = step.outgoing ?: return@forEachIndexed
                val x = metrics.centerX(step.col).toPx()
                val y = metrics.centerY(step.row).toPx()
                val reach = 10.dp.toPx()
                val tip = Offset(
                    x + direction.deltaCol * reach,
                    y + direction.deltaRow * reach
                )
                drawLine(
                    color = TidalPalette.PaperWhite.copy(alpha = 0.9f),
                    start = Offset(x, y),
                    end = tip,
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        if (trace.outcome == RouteOutcome.DEAD_END) {
            val last = trace.steps.last()
            val x = metrics.centerX(last.col).toPx()
            val y = metrics.centerY(last.row).toPx()
            val arm = 8.dp.toPx()
            drawLine(
                color = TidalPalette.WarnCoral,
                start = Offset(x - arm, y - arm),
                end = Offset(x + arm, y + arm),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = TidalPalette.WarnCoral,
                start = Offset(x + arm, y - arm),
                end = Offset(x - arm, y + arm),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun FishMarkerView(
    marker: FishMarker,
    side: Dp,
    colourSafe: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "fish")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fishPulse"
    )
    val ringColor = if (marker.fed) TidalPalette.Primary else TidalPalette.KrillAmber
    val stateLabel = if (marker.fed) {
        stringResource(R.string.state_fed)
    } else {
        stringResource(R.string.state_waiting)
    }
    val spriteSize = minOf(side * 0.62f, 42.dp)
    Box(
        modifier = modifier
            .size(side)
            .semantics { stateDescription = stateLabel },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(spriteSize + 10.dp)) {
            drawCircle(
                color = ringColor.copy(alpha = if (marker.fed) 0.62f else 0.85f),
                radius = size.minDimension / 2f * if (marker.fed) 1f else pulse,
                style = Stroke(width = 4.dp.toPx())
            )
        }
        Image(
            painter = painterResource(
                if (marker.depth == Depth.DEEP) R.drawable.sprite_3 else R.drawable.sprite_2
            ),
            contentDescription = stringResource(
                if (marker.depth == Depth.DEEP) R.string.cd_deep_fish else R.string.cd_surface_fish
            ),
            contentScale = ContentScale.Fit,
            alpha = if (marker.fed) 0.75f else 1f,
            modifier = Modifier.size(spriteSize)
        )
        if (marker.fed) {
            Icon(
                painter = painterResource(R.drawable.ic_check_circle),
                contentDescription = null,
                tint = TidalPalette.SuccessTeal,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(14.dp)
            )
        }
        if (colourSafe) {
            Text(
                text = stringResource(
                    if (marker.depth == Depth.DEEP) R.string.marker_deep else R.string.marker_surface
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TidalPalette.PaperWhite,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .background(TidalPalette.Secondary, RoundedCornerShape(5.dp))
            )
        }
    }
}

@Composable
private fun PelletSprite(
    trace: RouteTrace,
    metrics: BoardMetrics,
    pelletIndex: Int
) {
    if (pelletIndex < 0 || pelletIndex >= trace.steps.size) return
    val step = trace.steps[pelletIndex]
    val targetX = metrics.offsetX(step.col) + metrics.tile / 2 - 14.dp
    val targetY = metrics.offsetY(step.row) + metrics.tile / 2 - 14.dp
    val x by animateDpAsState(targetValue = targetX, label = "pelletX")
    val y by animateDpAsState(targetValue = targetY, label = "pelletY")
    Image(
        painter = painterResource(R.drawable.sprite_1),
        contentDescription = stringResource(R.string.cd_pellet),
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .offset(x, y)
            .size(28.dp)
    )
}
