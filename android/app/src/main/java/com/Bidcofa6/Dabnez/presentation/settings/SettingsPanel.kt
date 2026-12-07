package com.Bidcofa6.Dabnez.presentation.settings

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
import com.Bidcofa6.Dabnez.core.ui.SecondaryButton
import com.Bidcofa6.Dabnez.core.ui.SectionTitle
import com.Bidcofa6.Dabnez.presentation.dialog.ConfirmDialog

@Composable
fun SettingsPanel(onMenu: () -> Unit) {
    val viewModel: SettingsViewModel = viewModel(factory = AppViewModelFactory.Factory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    SettingsContent(
        state = state,
        onMenu = onMenu,
        onFlowArrows = viewModel::toggleFlowArrows,
        onColourSafe = viewModel::toggleColourSafe,
        onSlowPellet = viewModel::toggleSlowPellet,
        onAskReset = viewModel::askReset,
        onCancelReset = viewModel::cancelReset,
        onConfirmReset = viewModel::confirmReset
    )
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onMenu: () -> Unit,
    onFlowArrows: () -> Unit,
    onColourSafe: () -> Unit,
    onSlowPellet: () -> Unit,
    onAskReset: () -> Unit,
    onCancelReset: () -> Unit,
    onConfirmReset: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AuroraBackground(
            gradient = listOf(
                TidalPalette.IceBackground,
                TidalPalette.Surface1,
                TidalPalette.Surface2
            ),
            blobs = listOf(AuroraBlob(TidalPalette.Primary, 0.16f, 0.3f, 0.78f, 240.dp)),
            imageAlpha = 0.20f
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.settings_title),
                leadingLabel = stringResource(R.string.btn_menu),
                onLeading = onMenu
            )
            Spacer(modifier = Modifier.height(14.dp))
            SectionTitle(
                text = stringResource(R.string.section_options),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingRow(
                    label = stringResource(R.string.setting_flow_arrows),
                    checked = state.settings.flowArrows,
                    onToggle = onFlowArrows
                )
                SettingRow(
                    label = stringResource(R.string.setting_colour_safe),
                    checked = state.settings.colourSafeMarkers,
                    onToggle = onColourSafe
                )
                SettingRow(
                    label = stringResource(R.string.setting_slow_pellet),
                    checked = state.settings.slowPellet,
                    onToggle = onSlowPellet
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            SecondaryButton(
                text = stringResource(R.string.setting_reset),
                onClick = onAskReset,
                height = 56.dp,
                accent = TidalPalette.WarnCoral,
                labelColor = TidalPalette.WarnCoral,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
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
        if (state.confirmVisible) {
            ConfirmDialog(
                title = stringResource(R.string.dialog_reset_title),
                message = stringResource(R.string.dialog_reset_body),
                onConfirm = onConfirmReset,
                onCancel = onCancelReset
            )
        }
    }
}

@Composable
private fun SettingRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val stateLabel = if (checked) {
        stringResource(R.string.state_on)
    } else {
        stringResource(R.string.state_off)
    }
    GlassPanel(
        shape = RoundedCornerShape(18.dp),
        elevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .semantics { stateDescription = stateLabel },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TidalPalette.TextOnLight
            )
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = TidalPalette.PaperWhite,
                    checkedTrackColor = TidalPalette.Primary,
                    uncheckedThumbColor = TidalPalette.Surface3,
                    uncheckedTrackColor = TidalPalette.Surface2
                )
            )
        }
    }
}
