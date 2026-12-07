package com.Bidcofa6.Dabnez.presentation.game.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import com.Bidcofa6.Dabnez.domain.model.Direction
import com.Bidcofa6.Dabnez.domain.model.Tile
import com.Bidcofa6.Dabnez.domain.model.TileType

@Composable
fun CurrentTile(
    tile: Tile,
    side: Dp,
    highlighted: Boolean,
    onTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val deep = tile.row >= GameConfig.SURFACE_ROWS
    val spin by animateFloatAsState(
        targetValue = tile.turns * 90f,
        animationSpec = spring(
            dampingRatio = GameConfig.SPRING_DAMPING,
            stiffness = GameConfig.SPRING_STIFFNESS
        ),
        label = "tileSpin"
    )
    val channel = if (deep) TidalPalette.DeepChannel else TidalPalette.Primary
    val chipColor = when {
        highlighted -> TidalPalette.KrillAmber.copy(alpha = 0.42f)
        tile.locked -> Color.Transparent
        deep -> TidalPalette.DeepGlass.copy(alpha = 0.55f)
        else -> TidalPalette.PaperWhite.copy(alpha = 0.42f)
    }
    val stateLabel = when {
        tile.frozen -> stringResource(R.string.state_frozen)
        tile.rotatable -> stringResource(R.string.state_rotatable)
        else -> stringResource(R.string.state_locked)
    }

    Box(
        modifier = modifier
            .size(side)
            .semantics { stateDescription = stateLabel }
            .then(
                if (tile.rotatable) {
                    Modifier.clickable { onTap(tile.cell) }
                } else {
                    Modifier
                }
            )
            .padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(chipColor, RoundedCornerShape(14.dp))
                .then(
                    if (tile.locked && tile.type != TileType.ICE_BLOCK) {
                        Modifier.border(
                            1.5.dp,
                            TidalPalette.Secondary.copy(alpha = 0.55f),
                            RoundedCornerShape(14.dp)
                        )
                    } else {
                        Modifier
                    }
                )
        )
        when (tile.type) {
            TileType.STRAIGHT, TileType.ELBOW -> Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = spin }
            ) {
                drawChannel(tile.type, channel)
            }
            TileType.SHAFT_DOWN, TileType.SHAFT_UP -> Canvas(modifier = Modifier.fillMaxSize()) {
                drawShaft(tile.type == TileType.SHAFT_DOWN, channel)
            }
            TileType.INTAKE -> Canvas(modifier = Modifier.fillMaxSize()) {
                drawTerminal(tile.port, TidalPalette.Secondary, true)
            }
            TileType.OUTLET -> Canvas(modifier = Modifier.fillMaxSize()) {
                drawTerminal(tile.port, TidalPalette.SuccessTeal, false)
            }
            TileType.ICE_BLOCK -> Canvas(modifier = Modifier.fillMaxSize()) {
                drawRoundRect(
                    color = TidalPalette.Deep.copy(alpha = 0.55f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
                )
            }
        }
        if (tile.frozen) {
            Image(
                painter = painterResource(R.drawable.sprite_4),
                contentDescription = stringResource(R.string.cd_ice),
                contentScale = ContentScale.Fit,
                alpha = 0.9f,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (tile.type == TileType.INTAKE || tile.type == TileType.OUTLET) {
            Text(
                text = if (tile.type == TileType.INTAKE) {
                    stringResource(R.string.label_intake)
                } else {
                    stringResource(R.string.label_outlet)
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (deep) TidalPalette.TextOnDarkSoft else TidalPalette.Secondary,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

private fun DrawScope.drawChannel(type: TileType, color: Color) {
    val width = size.minDimension * 0.17f
    val cx = size.width / 2f
    val cy = size.height / 2f
    val path = Path()
    if (type == TileType.STRAIGHT) {
        path.moveTo(cx, 0f)
        path.lineTo(cx, size.height)
    } else {
        path.moveTo(cx, 0f)
        path.lineTo(cx, cy)
        path.lineTo(size.width, cy)
    }
    drawPath(
        path = path,
        color = color.copy(alpha = 0.28f),
        style = Stroke(width = width * 1.8f, cap = StrokeCap.Round)
    )
    drawPath(path = path, color = color, style = Stroke(width = width, cap = StrokeCap.Round))
}

private fun DrawScope.drawShaft(down: Boolean, color: Color) {
    val width = size.minDimension * 0.15f
    val cx = size.width / 2f
    val cy = size.height / 2f
    drawLine(
        color = TidalPalette.Primary.copy(alpha = 0.85f),
        start = Offset(0f, cy),
        end = Offset(size.width, cy),
        strokeWidth = width,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(cx, 0f),
        end = Offset(cx, size.height),
        strokeWidth = width * 1.2f,
        cap = StrokeCap.Round
    )
    val tipY = if (down) size.height * 0.84f else size.height * 0.16f
    val baseY = if (down) size.height * 0.62f else size.height * 0.38f
    val arrow = Path()
    arrow.moveTo(cx, tipY)
    arrow.lineTo(cx - width * 0.9f, baseY)
    arrow.lineTo(cx + width * 0.9f, baseY)
    arrow.close()
    drawPath(path = arrow, color = TidalPalette.KrillAmber)
}

private fun DrawScope.drawTerminal(port: Direction, color: Color, intake: Boolean) {
    val width = size.minDimension * 0.16f
    val cx = size.width / 2f
    val cy = size.height / 2f
    val end = when (port) {
        Direction.NORTH -> Offset(cx, 0f)
        Direction.SOUTH -> Offset(cx, size.height)
        Direction.WEST -> Offset(0f, cy)
        Direction.EAST -> Offset(size.width, cy)
    }
    drawLine(
        color = color,
        start = Offset(cx, cy),
        end = end,
        strokeWidth = width,
        cap = StrokeCap.Round
    )
    if (intake) {
        for (index in 0 until 3) {
            val offsetX = cx - size.width * (0.12f + 0.12f * index)
            val chevron = Path()
            chevron.moveTo(offsetX, cy - width)
            chevron.lineTo(offsetX + width * 0.8f, cy)
            chevron.lineTo(offsetX, cy + width)
            drawPath(
                path = chevron,
                color = color.copy(alpha = 0.8f - 0.2f * index),
                style = Stroke(width = width * 0.45f, cap = StrokeCap.Round)
            )
        }
    } else {
        drawCircle(
            color = color,
            radius = size.minDimension * 0.22f,
            center = Offset(cx, cy),
            style = Stroke(width = width * 0.6f)
        )
    }
}
