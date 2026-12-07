package com.Bidcofa6.Dabnez.presentation.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.Bidcofa6.Dabnez.core.ui.ScreenHeader
import com.Bidcofa6.Dabnez.core.ui.StatCard
import com.Bidcofa6.Dabnez.domain.model.DriftResult
import com.Bidcofa6.Dabnez.presentation.dialog.PauseDialog
import com.Bidcofa6.Dabnez.presentation.game.components.BoardLayout
import com.Bidcofa6.Dabnez.presentation.game.components.CurrentBoard
import com.Bidcofa6.Dabnez.presentation.game.components.FloatingControlBar
import com.Bidcofa6.Dabnez.presentation.game.components.StatusBanner
import com.Bidcofa6.Dabnez.presentation.game.components.TutorialCoach

@Composable
fun GameScreen(
    levelIndex: Int,
    attempt: Int,
    onMenu: () -> Unit,
    onFinished: (DriftResult) -> Unit
) {
    val viewModel: GameViewModel = viewModel(factory = AppViewModelFactory.Factory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(levelIndex, attempt) {
        viewModel.startDrift(levelIndex, attempt)
    }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onFinished(event.result)
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { viewModel.pause() }
    }

    GameContent(
        state = state,
        onMenu = onMenu,
        onPause = { viewModel.setPaused(true) },
        onResume = { viewModel.setPaused(false) },
        onTileTap = viewModel::rotateTile,
        onDrop = viewModel::dropPellet,
        onReset = viewModel::resetCurrents,
        onHint = viewModel::useHint,
        onTutorialNext = viewModel::advanceTutorial,
        onTutorialSkip = viewModel::dismissTutorial
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onMenu: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onTileTap: (Int) -> Unit,
    onDrop: () -> Unit,
    onReset: () -> Unit,
    onHint: () -> Unit,
    onTutorialNext: () -> Unit,
    onTutorialSkip: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AuroraBackground(
            gradient = listOf(
                TidalPalette.IceBackground,
                TidalPalette.Surface2,
                TidalPalette.Deep
            ),
            blobs = listOf(
                AuroraBlob(TidalPalette.Primary, 0.20f, 0.18f, 0.32f, 240.dp),
                AuroraBlob(TidalPalette.SuccessTeal, 0.14f, 0.86f, 0.78f, 200.dp)
            ),
            imageAlpha = 0.30f
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.fmt_gyre_drift, state.gyre, state.levelIndex),
                subtitle = if (state.levelNameRes != 0) stringResource(state.levelNameRes) else null,
                leadingLabel = stringResource(R.string.btn_menu),
                leadingPainter = painterResource(R.drawable.icon_home),
                leadingDescription = stringResource(R.string.cd_home),
                onLeading = onMenu,
                trailing = {
                    TextButton(onClick = onPause) {
                        Image(
                            painter = painterResource(R.drawable.icon_pause),
                            contentDescription = stringResource(R.string.cd_pause),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = stringResource(R.string.btn_pause),
                            style = MaterialTheme.typography.labelSmall,
                            color = TidalPalette.Secondary
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .padding(horizontal = 16.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    label = stringResource(R.string.stat_pellets),
                    value = state.pellets.toString(),
                    accent = if (state.lastPellet) {
                        TidalPalette.WarnCoral
                    } else {
                        TidalPalette.Primary
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                StatCard(
                    label = stringResource(R.string.stat_fish_fed),
                    value = stringResource(
                        R.string.fmt_fraction,
                        state.fishFed,
                        state.fishTotal
                    ),
                    accent = TidalPalette.SuccessTeal,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                StatCard(
                    label = stringResource(R.string.stat_par),
                    value = state.par.toString(),
                    accent = TidalPalette.KrillAmber,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = if (state.tutorialVisible) 262.dp else 166.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                if (state.phase == GamePhase.LOADING) {
                    CircularProgressIndicator(color = TidalPalette.Primary)
                } else {
                    val metrics = BoardLayout.measure(
                        availableWidth = maxWidth - 32.dp,
                        availableHeight = maxHeight - 38.dp
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CurrentBoard(
                            tiles = state.tiles,
                            fish = state.fish,
                            trace = state.trace,
                            metrics = metrics,
                            showArrows = state.settings.flowArrows,
                            colourSafe = state.settings.colourSafeMarkers,
                            hintCell = state.hintCell,
                            pelletIndex = state.pelletIndex,
                            onTileTap = onTileTap
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.game_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = TidalPalette.TextOnLight.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatusBanner(kind = state.banner)
            if (state.tutorialVisible) {
                TutorialCoach(
                    step = state.tutorialStep,
                    onAdvance = onTutorialNext,
                    onSkip = onTutorialSkip
                )
            }
            FloatingControlBar(
                canDrop = state.canDrop,
                canHint = state.canHint,
                canReset = state.ready,
                dropStateLabel = when {
                    state.phase == GamePhase.RELEASING -> stringResource(R.string.state_in_flight)
                    state.canDrop -> stringResource(R.string.state_ready)
                    else -> stringResource(R.string.state_disabled)
                },
                onDrop = onDrop,
                onReset = onReset,
                onHint = onHint
            )
        }

        if (state.paused) {
            PauseDialog(
                onResume = onResume,
                onReset = {
                    onResume()
                    onReset()
                },
                onMenu = onMenu
            )
        }
    }
}
