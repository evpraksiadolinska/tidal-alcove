package com.Bidcofa6.Dabnez.core.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Bidcofa6.Dabnez.R
import com.Bidcofa6.Dabnez.core.theme.TidalPalette

@Composable
fun TidePips(
    earned: Int,
    modifier: Modifier = Modifier,
    total: Int = 3,
    size: Dp = 22.dp,
    contentDescription: String? = null
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until total) {
            val active = index < earned
            val scale by animateFloatAsState(
                targetValue = if (active) 1f else 0.82f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = 600f
                ),
                label = "pip"
            )
            Icon(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = if (index == 0) contentDescription else null,
                tint = if (active) {
                    TidalPalette.KrillAmber
                } else {
                    TidalPalette.Surface3.copy(alpha = 0.35f)
                },
                modifier = Modifier
                    .size(size)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
            )
        }
    }
}
