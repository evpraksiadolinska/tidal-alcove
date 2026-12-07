package com.Bidcofa6.Dabnez.presentation.game.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.Bidcofa6.Dabnez.R
import com.Bidcofa6.Dabnez.core.theme.TidalPalette
import com.Bidcofa6.Dabnez.core.ui.GlassPanel
import com.Bidcofa6.Dabnez.presentation.game.BannerKind

@Composable
fun StatusBanner(
    kind: BannerKind,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = kind != BannerKind.NONE,
        enter = slideInVertically { it / 2 } + fadeIn(),
        exit = slideOutVertically { it / 2 } + fadeOut(),
        modifier = modifier
    ) {
        val accent = if (kind == BannerKind.GYRE) {
            TidalPalette.KrillAmber
        } else {
            TidalPalette.WarnCoral
        }
        Box(
            modifier = Modifier
                .height(36.dp)
                .background(accent.copy(alpha = 0.18f), RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(
                    if (kind == BannerKind.GYRE) R.string.banner_gyre else R.string.banner_lost
                ),
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun TutorialCoach(
    step: Int,
    onAdvance: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val caption = when (step) {
        0 -> R.string.tutorial_step_1
        1 -> R.string.tutorial_step_2
        else -> R.string.tutorial_step_3
    }
    GlassPanel(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        containerColor = TidalPalette.Secondary.copy(alpha = 0.92f),
        borderColor = TidalPalette.Primary.copy(alpha = 0.55f),
        elevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(R.string.tutorial_title),
                style = MaterialTheme.typography.labelSmall,
                color = TidalPalette.TextOnDarkSoft
            )
            Text(
                text = stringResource(caption),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onSkip) {
                    Text(
                        text = stringResource(R.string.btn_skip),
                        style = MaterialTheme.typography.labelSmall,
                        color = TidalPalette.TextOnDarkSoft
                    )
                }
                TextButton(onClick = onAdvance) {
                    Text(
                        text = stringResource(R.string.btn_next),
                        style = MaterialTheme.typography.labelSmall,
                        color = TidalPalette.KrillAmber
                    )
                }
            }
        }
    }
}
