package com.Bidcofa6.Dabnez.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.Bidcofa6.Dabnez.R
import com.Bidcofa6.Dabnez.core.theme.TidalPalette
import com.Bidcofa6.Dabnez.core.ui.GlassPanel
import com.Bidcofa6.Dabnez.core.ui.PrimaryButton
import com.Bidcofa6.Dabnez.core.ui.SecondaryButton

@Composable
fun PauseDialog(
    onResume: () -> Unit,
    onReset: () -> Unit,
    onMenu: () -> Unit
) {
    Dialog(onDismissRequest = onResume) {
        GlassPanel(
            shape = RoundedCornerShape(24.dp),
            containerColor = TidalPalette.PaperWhite.copy(alpha = 0.96f),
            elevation = 18.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.pause_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TidalPalette.TextOnLight
                )
                PrimaryButton(
                    text = stringResource(R.string.btn_resume),
                    onClick = onResume,
                    icon = painterResource(R.drawable.ic_play),
                    height = 56.dp,
                    modifier = Modifier.fillMaxWidth()
                )
                SecondaryButton(
                    text = stringResource(R.string.btn_reset_currents),
                    onClick = onReset,
                    icon = painterResource(R.drawable.ic_refresh),
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth()
                )
                SecondaryButton(
                    text = stringResource(R.string.btn_menu),
                    onClick = onMenu,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
