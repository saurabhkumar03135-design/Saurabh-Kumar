package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ZyloDarkColorScheme = darkColorScheme(
    primary = ZyloOrchidDark,
    onPrimary = ZyloOnPrimaryDark,
    primaryContainer = ZyloPrimaryContainerDark,
    onPrimaryContainer = ZyloOnPrimaryContainerDark,
    secondary = ZyloSecondaryDark,
    onSecondary = ZyloOnPrimaryDark,
    secondaryContainer = ZyloSecondaryContainerDark,
    onSecondaryContainer = ZyloOnPrimaryContainerDark,
    tertiary = ZyloTertiaryDark,
    onTertiary = ZyloOnPrimaryDark,
    tertiaryContainer = ZyloTertiaryContainerDark,
    onTertiaryContainer = ZyloOnPrimaryContainerDark,
    background = ZyloBackgroundDark,
    onBackground = ZyloOnBackgroundDark,
    surface = ZyloSurfaceDark,
    onSurface = ZyloOnBackgroundDark,
    surfaceVariant = ZyloSurfaceVariantDark,
    onSurfaceVariant = ZyloOnSurfaceVariantDark,
    outline = ZyloOutlineDark
)

private val ZyloLightColorScheme = lightColorScheme(
    primary = ZyloVioletLight,
    onPrimary = ZyloOnPrimaryLight,
    primaryContainer = ZyloPrimaryContainerLight,
    onPrimaryContainer = ZyloOnPrimaryContainerLight,
    secondary = ZyloSecondaryLight,
    onSecondary = ZyloOnPrimaryLight,
    secondaryContainer = ZyloSecondaryContainerLight,
    onSecondaryContainer = ZyloOnPrimaryContainerLight,
    tertiary = ZyloTertiaryLight,
    onTertiary = ZyloOnPrimaryLight,
    tertiaryContainer = ZyloTertiaryContainerLight,
    onTertiaryContainer = ZyloOnPrimaryContainerLight,
    background = ZyloBackgroundLight,
    onBackground = ZyloOnBackgroundLight,
    surface = ZyloSurfaceLight,
    onSurface = ZyloOnBackgroundLight,
    surfaceVariant = ZyloSurfaceVariantLight,
    onSurfaceVariant = ZyloOnSurfaceVariantLight,
    outline = ZyloOutlineLight
)

val ZyloShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ZyloTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ZyloDarkColorScheme else ZyloLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ZyloTypography,
        shapes = ZyloShapes,
        content = content
    )
}
