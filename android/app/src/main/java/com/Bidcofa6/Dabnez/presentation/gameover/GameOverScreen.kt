package com.Bidcofa6.Dabnez.presentation.gameover

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bidcofa6.Dabnez.R
import com.Bidcofa6.Dabnez.core.di.AppViewModelFactory
import com.Bidcofa6.Dabnez.core.theme.TidalPalette
import com.Bidcofa6.Dabnez.core.ui.AuroraBackground
import com.Bidcofa6.Dabnez.core.ui.AuroraBlob
import com.Bidcofa6.Dabnez.core.ui.PrimaryButton
import com.Bidcofa6.Dabnez.core.ui.SecondaryButton
import com.Bidcofa6.Dabnez.core.ui.StatCard
import com.Bidcofa6.Dabnez.core.ui.TidePips
import com.Bidcofa6.Dabnez.domain.model.DriftResult

@Composable
fun GameOverScreen(
    result: DriftResult,
    onPlayAgain: () -> Unit,
    onNextDrift: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: GameOverViewModel = viewModel(factory = AppViewModelFactory.Factory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(result) {
        viewModel.load(result)
    }

    GameOverContent(
        result = result,
        state = state,
        onPlayAgain = onPlayAgain,
        onNextDrift = { onNextDrift(state.nextDrift) },
        onMenu = onMenu
    )
}

@Composable
private fun GameOverContent(
    result: DriftResult,
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onNextDrift: () -> Unit,
    onMenu: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "result")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "emblem"
    )
    val float by transition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pelletFloat"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        AuroraBackground(
            gradient = if (result.won) {
                listOf(TidalPalette.Abyss, TidalPalette.DeepUpper, TidalPalette.Primary)
            } else {
                listOf(TidalPalette.Abyss, TidalPalette.LossSlate, TidalPalette.LossMist)
            },
            blobs = listOf(
                AuroraBlob(
                    if (result.won) TidalPalette.SuccessTeal else TidalPalette.WarnCoral,
                    0.18f,
                    0.5f,
                    0.26f,
                    250.dp
                )
            ),
            imageAlpha = 0.26f
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Image(
                painter = painterResource(
                    if (result.won) R.drawable.sprite_5 else R.drawable.sprite_1
                ),
                contentDescription = stringResource(
                    if (result.won) R.string.cd_gyre else R.string.cd_pellet
                ),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(108.dp)
                    .graphicsLayer {
                        if (result.won) {
                            rotationZ = sweep
                        } else {
                            translationY = float
                        }
                    }
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(
                    if (result.won) R.string.result_win else R.string.result_loss
                ),
                style = MaterialTheme.typography.displaySmall,
                color = TidalPalette.TextOnDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (result.won) {
                    stringResource(R.string.result_sub_win, result.fishFed, result.releases)
                } else {
                    stringResource(
                        R.string.result_sub_loss,
                        result.fishTotal - result.fishFed
                    )
                },
                style = MaterialTheme.typography.bodyLarge,
                color = TidalPalette.TextOnDarkSoft,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            TidePips(
                earned = result.marks,
                size = 26.dp,
                contentDescription = stringResource(R.string.cd_tide_marks)
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = stringResource(R.string.stat_releases),
                    value = result.releases.toString(),
                    accent = TidalPalette.Primary,
                    onDark = true,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                StatCard(
                    label = stringResource(R.string.stat_par),
                    value = result.par.toString(),
                    accent = TidalPalette.KrillAmber,
                    onDark = true,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                if (result.fishFed > 0) {
                    StatCard(
                        label = stringResource(R.string.stat_fish_fed),
                        value = result.fishFed.toString(),
                        accent = TidalPalette.SuccessTeal,
                        onDark = true,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
            if (result.fishFed == 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.result_empty),
                    style = MaterialTheme.typography.labelSmall,
                    color = TidalPalette.TextOnDarkSoft.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )
            }
            if (state.bestReleases > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.fmt_best, state.bestReleases),
                    style = MaterialTheme.typography.labelSmall,
                    color = TidalPalette.TextOnDarkSoft
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                text = stringResource(R.string.cta_drop_again),
                onClick = onPlayAgain,
                icon = painterResource(R.drawable.ic_refresh),
                height = 64.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.hasNextDrift) {
                    SecondaryButton(
                        text = stringResource(R.string.btn_next_drift),
                        onClick = onNextDrift,
                        height = 56.dp,
                        accent = TidalPalette.SuccessTeal,
                        labelColor = TidalPalette.TextOnDark,
                        modifier = Modifier.weight(1f)
                    )
                }
                SecondaryButton(
                    text = stringResource(R.string.btn_menu),
                    onClick = onMenu,
                    height = 56.dp,
                    accent = TidalPalette.Primary,
                    labelColor = TidalPalette.TextOnDark,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
