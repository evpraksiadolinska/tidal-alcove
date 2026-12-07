package com.Bidcofa6.Dabnez.presentation.tutorial

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Bidcofa6.Dabnez.R
import com.Bidcofa6.Dabnez.core.theme.TidalPalette
import com.Bidcofa6.Dabnez.core.ui.AuroraBackground
import com.Bidcofa6.Dabnez.core.ui.AuroraBlob
import com.Bidcofa6.Dabnez.core.ui.GlassPanel
import com.Bidcofa6.Dabnez.core.ui.ScreenHeader
import com.Bidcofa6.Dabnez.core.ui.SecondaryButton

private data class RuleCard(
    val titleRes: Int,
    val bodyRes: Int,
    val diagram: Int
)

@Composable
fun TutorialPanel(onMenu: () -> Unit) {
    val cards = listOf(
        RuleCard(R.string.tutorial_card_1_title, R.string.tutorial_card_1_body, 0),
        RuleCard(R.string.tutorial_card_2_title, R.string.tutorial_card_2_body, 1),
        RuleCard(R.string.tutorial_card_3_title, R.string.tutorial_card_3_body, 2),
        RuleCard(R.string.tutorial_card_4_title, R.string.tutorial_card_4_body, 3)
    )
    Box(modifier = Modifier.fillMaxSize()) {
        AuroraBackground(
            gradient = listOf(
                TidalPalette.IceBackground,
                TidalPalette.Surface1,
                TidalPalette.Surface2
            ),
            blobs = listOf(AuroraBlob(TidalPalette.SuccessTeal, 0.16f, 0.8f, 0.3f, 230.dp)),
            imageAlpha = 0.20f
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.tutorial_panel_title),
                leadingLabel = stringResource(R.string.btn_menu),
                onLeading = onMenu
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                cards.forEach { card ->
                    GlassPanel(
                        shape = RoundedCornerShape(20.dp),
                        elevation = 8.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Canvas(modifier = Modifier.size(56.dp)) {
                                drawDiagram(card.diagram)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = stringResource(card.titleRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TidalPalette.Secondary
                                )
                                Text(
                                    text = stringResource(card.bodyRes),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TidalPalette.TextOnLight
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            SecondaryButton(
                text = stringResource(R.string.btn_menu),
                onClick = onMenu,
                height = 56.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

private fun DrawScope.drawDiagram(kind: Int) {
    val line = 5f * density
    val accent = TidalPalette.Primary
    val warm = TidalPalette.KrillAmber
    when (kind) {
        0 -> {
            val path = Path()
            path.moveTo(size.width / 2f, 0f)
            path.lineTo(size.width / 2f, size.height / 2f)
            path.lineTo(size.width, size.height / 2f)
            drawPath(path, accent, style = Stroke(width = line, cap = StrokeCap.Round))
            drawArc(
                color = warm,
                startAngle = 200f,
                sweepAngle = 230f,
                useCenter = false,
                style = Stroke(width = line * 0.6f, cap = StrokeCap.Round)
            )
        }
        1 -> {
            drawLine(
                color = accent,
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = line,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(line * 2f, line * 1.4f), 0f)
            )
            drawCircle(color = warm, radius = line, center = Offset(size.width, size.height / 2f))
        }
        2 -> {
            drawLine(
                color = accent,
                start = Offset(0f, size.height * 0.3f),
                end = Offset(size.width, size.height * 0.3f),
                strokeWidth = line,
                cap = StrokeCap.Round
            )
            drawLine(
                color = TidalPalette.DeepChannel,
                start = Offset(size.width / 2f, 0f),
                end = Offset(size.width / 2f, size.height),
                strokeWidth = line,
                cap = StrokeCap.Round
            )
            drawLine(
                color = TidalPalette.Surface3,
                start = Offset(0f, size.height * 0.62f),
                end = Offset(size.width, size.height * 0.62f),
                strokeWidth = line * 0.4f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(line, line), 0f)
            )
        }
        else -> {
            drawCircle(
                color = accent,
                radius = size.minDimension * 0.34f,
                style = Stroke(width = line, cap = StrokeCap.Round)
            )
            drawCircle(
                color = warm,
                radius = line * 0.8f,
                center = Offset(size.width / 2f + size.minDimension * 0.34f, size.height / 2f)
            )
        }
    }
}
