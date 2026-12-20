package com.blueprint.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BlueprintDarkColorScheme = darkColorScheme(
    primary = CyanLightPrimary,
    onPrimary = OnCyanLightPrimary,
    primaryContainer = CobaltDarkContainer,
    onPrimaryContainer = OnCobaltDarkContainer,
    secondary = DraftingIceSecondary,
    onSecondary = OnDraftingIceSecondary,
    secondaryContainer = DraftingIceContainer,
    onSecondaryContainer = OnDraftingIceContainer,
    tertiary = WarmBrassDarkTertiary,
    onTertiary = OnWarmBrassDarkTertiary,
    tertiaryContainer = WarmBrassDarkContainer,
    onTertiaryContainer = OnWarmBrassDarkContainer,
    background = CadNightBackground,
    onBackground = OnCadNightInk,
    surface = CadNightSurface,
    onSurface = OnCadNightInk,
    surfaceVariant = CadNightSurfaceVariant,
    onSurfaceVariant = OnCadNightSurfaceVariant,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark,
    outline = CadNightOutline,
    outlineVariant = CadNightOutlineVariant,
    error = BlueprintErrorDark,
    errorContainer = BlueprintErrorContainerDark,
)

private val BlueprintLightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = OnCobaltPrimary,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = CyanotypeSecondary,
    onSecondary = OnCyanotypeSecondary,
    secondaryContainer = CyanotypeContainer,
    onSecondaryContainer = OnCyanotypeContainer,
    tertiary = BrassTertiary,
    onTertiary = OnBrassTertiary,
    tertiaryContainer = BrassContainer,
    onTertiaryContainer = OnBrassContainer,
    background = VellumBackground,
    onBackground = OnVellumInk,
    surface = VellumSurface,
    onSurface = OnVellumInk,
    surfaceVariant = VellumSurfaceVariant,
    onSurfaceVariant = OnVellumSurfaceVariant,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight,
    outline = DraftingOutline,
    outlineVariant = DraftingOutlineVariant,
    error = BlueprintErrorLight,
    errorContainer = BlueprintErrorContainerLight,
)

val BlueprintShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun BlueprintTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) BlueprintDarkColorScheme else BlueprintLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BlueprintTypography,
        shapes = BlueprintShapes,
        content = content,
    )
}
