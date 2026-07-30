package com.hedgehog.hydrate.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val HedgehogLightColors = lightColorScheme(
    primary = MossGreen,
    onPrimary = Color.White,
    primaryContainer = LeafGreen,
    onPrimaryContainer = WoodlandText,
    secondary = WarmPeach,
    onSecondary = WoodlandText,
    secondaryContainer = DustyRose.copy(alpha = 0.35f),
    onSecondaryContainer = WoodlandText,
    tertiary = WaterBlue,
    onTertiary = Color.White,
    background = Parchment,
    onBackground = WoodlandText,
    surface = SoftCream,
    onSurface = WoodlandText,
    surfaceVariant = ParchmentDeep,
    onSurfaceVariant = WoodlandTextMuted,
    outline = MossGreen.copy(alpha = 0.4f),
)

@Composable
fun HedgehogHydrateTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = HedgehogLightColors,
        typography = HedgehogTypography,
        content = content,
    )
}
