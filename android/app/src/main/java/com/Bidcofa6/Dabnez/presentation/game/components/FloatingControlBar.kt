package com.Bidcofa6.Dabnez.presentation.game.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Bidcofa6.Dabnez.R
import com.Bidcofa6.Dabnez.core.theme.TidalPalette
import com.Bidcofa6.Dabnez.core.ui.GlassPanel
import com.Bidcofa6.Dabnez.core.ui.PrimaryButton
import com.Bidcofa6.Dabnez.core.ui.SecondaryButton

@Composable
fun FloatingControlBar(
    canDrop: Boolean,
    canHint: Boolean,
    canReset: Boolean,
    dropStateLabel: String,
    onDrop: () -> Unit,
    onReset: () -> Unit,
    onHint: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassPanel(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        containerColor = TidalPalette.PaperWhite.copy(alpha = 0.72f),
        borderColor = TidalPalette.Surface3.copy(alpha = 0.6f),
        elevation = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PrimaryButton(
                text = stringResource(R.string.cta_drop_pellet),
                onClick = onDrop,
                icon = painterResource(R.drawable.ic_arrow_down),
                enabled = canDrop,
                height = 60.dp,
                stateLabel = dropStateLabel,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(
                    text = stringResource(R.string.btn_reset_currents),
                    onClick = onReset,
                    icon = painterResource(R.drawable.ic_refresh),
                    enabled = canReset,
                    height = 44.dp,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.btn_tide_hint),
                    onClick = onHint,
                    icon = painterResource(R.drawable.ic_star),
                    enabled = canHint,
                    height = 44.dp,
                    accent = TidalPalette.KrillAmber,
                    labelColor = TidalPalette.Secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
