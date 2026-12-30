package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PRSocialColorScheme = darkColorScheme(
    primary = PrOrangePrimary,
    onPrimary = ObsidianBg,

    secondary = PrOrangeAccent,
    onSecondary = TextPrimary,

    error = BlockedRose,
    onError = TextPrimary,

    background = ObsidianBg,
    onBackground = TextPrimary,

    surface = ObsidianSurface,
    onSurface = TextPrimary,

    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextMuted,

    outline = GlassBorder
)

@Composable
fun PRWorkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PRSocialColorScheme,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(10.dp),
            small = RoundedCornerShape(16.dp),
            medium = RoundedCornerShape(22.dp),
            large = RoundedCornerShape(28.dp),
            extraLarge = RoundedCornerShape(34.dp)
        ),
        typography = PRWorkTypography,
        content = content
    )
}