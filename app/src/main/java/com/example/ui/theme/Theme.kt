package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Brand500,
    onPrimary = Color.White,
    primaryContainer = Brand100,
    onPrimaryContainer = Brand900,
    secondary = Emerald500,
    onSecondary = Color.White,
    secondaryContainer = Brand50,
    onSecondaryContainer = Brand800,
    tertiary = Sky600,
    onTertiary = Color.White,
    tertiaryContainer = Sky50,
    onTertiaryContainer = Sky600,
    error = Rose500,
    onError = Color.White,
    errorContainer = Rose50,
    onErrorContainer = Rose700,
    background = MintBackground,
    onBackground = Slate800,
    surface = CardWhite,
    onSurface = Slate800,
    surfaceVariant = Slate50,
    onSurfaceVariant = Slate600,
    outline = Brand200,
    outlineVariant = Slate200,
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MyMoneyTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
