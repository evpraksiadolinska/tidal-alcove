package com.Bidcofa6.Dabnez.presentation.menu

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bidcofa6.Dabnez.R
import com.Bidcofa6.Dabnez.core.di.AppViewModelFactory
import com.Bidcofa6.Dabnez.core.theme.TidalPalette
import com.Bidcofa6.Dabnez.core.ui.AuroraBackground
import com.Bidcofa6.Dabnez.core.ui.AuroraBlob
import com.Bidcofa6.Dabnez.core.ui.GlassPanel
import com.Bidcofa6.Dabnez.core.ui.PrimaryButton
import com.Bidcofa6.Dabnez.core.ui.StatCard

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    val viewModel: MenuViewModel = viewModel(factory = AppViewModelFactory.Factory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    MenuContent(
        state = state,
        onPlay = { onPlay(state.nextLevel) },
        onLevels = onLevels,
        onTutorial = onTutorial,
        onSettings = onSettings
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onLevels: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "menu")
    val swirl by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "swirl"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        AuroraBackground(
            gradient = listOf(
                TidalPalette.IceBackground,
                TidalPalette.Surface1,
                TidalPalette.Surface2
            ),
            blobs = listOf(
                AuroraBlob(TidalPalette.Primary, 0.18f, 0.78f, 0.18f, 260.dp)
            ),
            imageAlpha = 0.22f
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = stringResource(R.string.cd_logo),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.splash_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = TidalPalette.TextOnLight
                    )
                }
                if (state.totalMarks > 0) {
                    GlassPanel(
                        shape = RoundedCornerShape(17.dp),
                        elevation = 6.dp,
                        modifier = Modifier.height(34.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_star),
                                contentDescription = null,
                                tint = TidalPalette.KrillAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(
                                    R.string.fmt_fraction,
                                    state.totalMarks,
                                    state.maxMarks
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = TidalPalette.TextOnLight
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            GlassPanel(
                shape = RoundedCornerShape(28.dp),
                containerColor = TidalPalette.PaperWhite.copy(alpha = 0.64f),
                elevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 196.dp)
                    .weight(1f)
                    .clickable(onClick = onPlay)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    TidalPalette.Surface1,
                                    TidalPalette.PaperWhite.copy(alpha = 0.2f)
                                )
                            )
                        )
                ) {
                    Image(
                        painter = painterResource(R.drawable.sprite_5),
                        contentDescription = stringResource(R.string.cd_gyre),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 16.dp)
                            .size(112.dp)
                            .graphicsLayer { rotationZ = swirl }
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 20.dp, end = 130.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.menu_next_drift),
                            style = MaterialTheme.typography.labelSmall,
                            color = TidalPalette.Secondary
                        )
                        if (state.nextLevelNameRes != 0) {
                            Text(
                                text = stringResource(state.nextLevelNameRes),
                                style = MaterialTheme.typography.headlineMedium,
                                color = TidalPalette.TextOnLight
                            )
                        }
                        Text(
                            text = stringResource(
                                R.string.fmt_gyre_drift,
                                state.gyre,
                                state.nextLevel
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TidalPalette.TextOnLightSoft
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HeroChip(text = stringResource(R.string.fmt_fish_count, state.fishCount))
                            HeroChip(text = stringResource(R.string.fmt_par, state.par))
                        }
                        Text(
                            text = stringResource(R.string.menu_hero_cta),
                            style = MaterialTheme.typography.labelSmall,
                            color = TidalPalette.TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (state.statCardsVisible) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_fish_fed),
                        value = state.totalFishFed.toString(),
                        accent = TidalPalette.Primary,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    StatCard(
                        label = stringResource(R.string.stat_best_releases),
                        value = state.bestReleases.toString(),
                        accent = TidalPalette.KrillAmber,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.menu_empty),
                    style = MaterialTheme.typography.labelSmall,
                    color = TidalPalette.TextOnLightSoft.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = stringResource(R.string.cta_play),
                onClick = onPlay,
                icon = painterResource(R.drawable.ic_play),
                height = 76.dp,
                cornerRadius = 24.dp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RouteTile(
                    label = stringResource(R.string.route_levels),
                    icon = painterResource(R.drawable.ic_list),
                    onClick = onLevels,
                    modifier = Modifier.weight(1f)
                )
                RouteTile(
                    label = stringResource(R.string.route_tutorial),
                    icon = painterResource(R.drawable.ic_info),
                    onClick = onTutorial,
                    modifier = Modifier.weight(1f)
                )
                RouteTile(
                    label = stringResource(R.string.route_settings),
                    icon = painterResource(R.drawable.ic_settings),
                    onClick = onSettings,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroChip(text: String) {
    Box(
        modifier = Modifier
            .height(34.dp)
            .background(
                TidalPalette.Primary.copy(alpha = 0.14f),
                RoundedCornerShape(17.dp)
            )
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = TidalPalette.Secondary
        )
    }
}

@Composable
private fun RouteTile(
    label: String,
    icon: Painter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassPanel(
        shape = RoundedCornerShape(20.dp),
        containerColor = TidalPalette.PaperWhite.copy(alpha = 0.58f),
        elevation = 8.dp,
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = TidalPalette.Secondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TidalPalette.TextOnLight,
                textAlign = TextAlign.Center
            )
        }
    }
}
