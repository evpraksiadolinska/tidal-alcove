package com.Bidcofa6.Dabnez.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.Bidcofa6.Dabnez.core.theme.TidalPalette

@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TidalPalette.TextOnLightSoft,
    accent: Color = TidalPalette.Primary
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .width(24.dp)
                .height(3.dp)
                .background(accent, RoundedCornerShape(2.dp))
        )
    }
}
