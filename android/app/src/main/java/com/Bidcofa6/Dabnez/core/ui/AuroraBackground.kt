package com.Bidcofa6.Dabnez.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Bidcofa6.Dabnez.R

data class AuroraBlob(
    val color: Color,
    val alpha: Float,
    val centerX: Float,
    val centerY: Float,
    val radius: Dp = 220.dp
)

@Composable
fun AuroraBackground(
    gradient: List<Color>,
    blobs: List<AuroraBlob>,
    imageAlpha: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradient))
    ) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = imageAlpha
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            blobs.forEach { blob ->
                val center = Offset(size.width * blob.centerX, size.height * blob.centerY)
                val radiusPx = blob.radius.toPx()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            blob.color.copy(alpha = blob.alpha),
                            blob.color.copy(alpha = 0f)
                        ),
                        center = center,
                        radius = radiusPx
                    ),
                    radius = radiusPx,
                    center = center
                )
            }
        }
    }
}
