package com.Bidcofa6.Dabnez.presentation.levels

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.Bidcofa6.Dabnez.core.ui.ScreenHeader
import com.Bidcofa6.Dabnez.core.ui.SectionTitle
import com.Bidcofa6.Dabnez.core.ui.TidePips

@Composable
fun LevelSelectPanel(
    onMenu: () -> Unit,
    onDriftSelected: (Int) -> Unit
) {
    val viewModel: LevelSelectViewModel = viewModel(factory = AppViewModelFactory.Factory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    LevelSelectContent(state = state, onMenu = onMenu, onDriftSelected = onDriftSelected)
}

@Composable
private fun LevelSelectContent(
    state: LevelSelectUiState,
    onMenu: () -> Unit,
    onDriftSelected: (Int) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AuroraBackground(
            gradient = listOf(
                TidalPalette.IceBackground,
                TidalPalette.Surface1,
                TidalPalette.Surface2
            ),
            blobs = listOf(AuroraBlob(TidalPalette.Primary, 0.16f, 0.22f, 0.24f, 240.dp)),
            imageAlpha = 0.20f
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.levels_title),
                leadingLabel = stringResource(R.string.btn_menu),
                onLeading = onMenu
            )
            Spacer(modifier = Modifier.height(14.dp))
            SectionTitle(
                text = stringResource(R.string.section_drifts),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(state.tiles) { drift ->
                    DriftCard(drift = drift, onSelect = onDriftSelected)
                }
            }
        }
    }
}

@Composable
private fun DriftCard(
    drift: DriftTile,
    onSelect: (Int) -> Unit
) {
    GlassPanel(
        shape = RoundedCornerShape(20.dp),
        containerColor = if (drift.unlocked) {
            TidalPalette.PaperWhite.copy(alpha = 0.68f)
        } else {
            TidalPalette.Surface2.copy(alpha = 0.42f)
        },
        borderColor = if (drift.unlocked) {
            TidalPalette.Primary.copy(alpha = 0.45f)
        } else {
            TidalPalette.Surface3.copy(alpha = 0.4f)
        },
        elevation = if (drift.unlocked) 8.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .then(
                if (drift.unlocked) {
                    Modifier.clickable { onSelect(drift.index) }
                } else {
                    Modifier
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (drift.unlocked) {
                Text(
                    text = stringResource(R.string.fmt_drift_number, drift.index),
                    style = MaterialTheme.typography.labelSmall,
                    color = TidalPalette.Secondary
                )
                Text(
                    text = stringResource(drift.nameRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = TidalPalette.TextOnLight,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                TidePips(earned = drift.marks, size = 14.dp)
                if (drift.best > 0) {
                    Text(
                        text = stringResource(R.string.fmt_best, drift.best),
                        style = MaterialTheme.typography.labelSmall,
                        color = TidalPalette.TextMuted
                    )
                } else if (drift.index == 1 && drift.marks == 0) {
                    Text(
                        text = stringResource(R.string.levels_first),
                        style = MaterialTheme.typography.labelSmall,
                        color = TidalPalette.TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_lock),
                    contentDescription = null,
                    tint = TidalPalette.Surface3,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.levels_locked, drift.index - 1),
                    style = MaterialTheme.typography.labelSmall,
                    color = TidalPalette.TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
