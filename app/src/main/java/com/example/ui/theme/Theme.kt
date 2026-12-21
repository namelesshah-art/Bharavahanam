package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ApnaColorScheme = lightColorScheme(
    primary = PeachOrange,
    onPrimary = SoftDarkGrey,
    primaryContainer = PeachContainer,
    onPrimaryContainer = PeachOrangeDeep,
    secondary = SkyBlue,
    onSecondary = SoftDarkGrey,
    secondaryContainer = SkyContainer,
    onSecondaryContainer = SkyBlueDeep,
    tertiary = MintGreen,
    onTertiary = SoftDarkGrey,
    tertiaryContainer = MintContainer,
    onTertiaryContainer = MintGreenDeep,
    background = CreamBackground,
    onBackground = SoftDarkGrey,
    surface = SoftOffWhite,
    onSurface = SoftDarkGrey,
    surfaceVariant = SoftCreamVariant,
    onSurfaceVariant = SoftMutedGrey,
    surfaceContainerLowest = WarmWhite,
    surfaceContainerLow = SoftOffWhite,
    surfaceContainer = SoftCreamVariant,
    outline = WarmOutline,
    outlineVariant = WarmOutline,
    error = SoftCoralDeep,
    onError = WarmWhite,
    errorContainer = SoftCoralContainer,
    onErrorContainer = SoftCoralDeep
)

val ApnaShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ApnaTransportTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ApnaColorScheme,
        typography = Typography,
        shapes = ApnaShapes,
        content = content
    )
}
