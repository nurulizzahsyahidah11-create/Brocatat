package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BryoLightColorScheme = lightColorScheme(
    primary = ForestMoss,
    onPrimary = OnForestMoss,
    primaryContainer = SoftMossContainer,
    onPrimaryContainer = OnSoftMossContainer,
    secondary = LeafEmerald,
    onSecondary = OnLeafEmerald,
    secondaryContainer = MintPillBg,
    onSecondaryContainer = OnMintPill,
    tertiary = BryoYellow,
    onTertiary = OnBryoYellow,
    tertiaryContainer = SoftYellowContainer,
    onTertiaryContainer = OnSoftYellowContainer,
    background = MintPageBg,
    onBackground = InkForest,
    surface = PureWhite,
    onSurface = InkForest,
    surfaceVariant = MintPillBg,
    onSurfaceVariant = SageMuted,
    surfaceContainerLow = PureWhite,
    surfaceContainer = PureWhite,
    surfaceContainerHigh = MintPillBg,
    outline = MintOutline,
    outlineVariant = MintDivider,
    error = TerracottaError,
    onError = OnTerracottaError,
    errorContainer = TerracottaContainer,
    onErrorContainer = OnTerracottaContainer,
)

private val BryoDarkColorScheme = darkColorScheme(
    primary = LuminousLichen,
    onPrimary = OnLuminousLichen,
    primaryContainer = DeepMossContainer,
    onPrimaryContainer = OnDeepMossContainer,
    secondary = NightLichenTeal,
    onSecondary = OnNightLichenTeal,
    secondaryContainer = DeepSageContainer,
    onSecondaryContainer = OnDeepSageContainer,
    tertiary = WarmSporeGold,
    onTertiary = OnWarmSporeGold,
    tertiaryContainer = DeepAmberContainer,
    onTertiaryContainer = OnDeepAmberContainer,
    background = NightCanopyBg,
    onBackground = OnNightCanopy,
    surface = NightCanopySurface,
    onSurface = OnNightCanopy,
    surfaceVariant = NightCanopySurfaceHigh,
    onSurfaceVariant = OnNightCanopyMuted,
    surfaceContainerLow = NightCanopySurface,
    surfaceContainer = NightCanopySurface,
    surfaceContainerHigh = NightCanopySurfaceHigh,
    outline = NightBotanicalOutline,
    outlineVariant = NightBotanicalOutline.copy(alpha = 0.6f),
    error = NightError,
    onError = OnNightError,
    errorContainer = NightErrorContainer,
    onErrorContainer = OnNightErrorContainer,
)

val BryoShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BryoCatatTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) BryoDarkColorScheme else BryoLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BryoTypography,
        shapes = BryoShapes,
        content = content,
    )
}
