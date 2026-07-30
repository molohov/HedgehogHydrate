package com.hedgehog.hydrate.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.hedgehog.hydrate.ui.theme.DustyRose
import com.hedgehog.hydrate.ui.theme.MossGreen
import com.hedgehog.hydrate.ui.theme.SoftCream
import com.hedgehog.hydrate.ui.theme.WarmPeach

@Composable
fun PresetStickerButton(
    label: String,
    oz: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = WarmPeach,
) {
    Text(
        text = label,
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(tint.copy(alpha = 0.55f))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        style = MaterialTheme.typography.titleMedium,
        color = MossGreen,
    )
}

@Composable
fun EncouragementBubble(
    message: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = message,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SoftCream)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        style = MaterialTheme.typography.bodyLarge,
        color = MossGreen,
    )
}
