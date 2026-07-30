package com.hedgehog.hydrate.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.hedgehog.hydrate.ui.theme.LeafGreen
import com.hedgehog.hydrate.ui.theme.Parchment
import com.hedgehog.hydrate.ui.theme.ParchmentDeep
import com.hedgehog.hydrate.ui.theme.SoftCream

@Composable
fun ParchmentBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(SoftCream, Parchment, ParchmentDeep),
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 1400f),
                ),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            LeafGreen.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                        center = Offset(900f, 200f),
                        radius = 600f,
                    ),
                ),
        )
        content()
    }
}
