package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorErrorDark = androidx.compose.ui.graphics.Color(0xFFF28B82)
private val ColorErrorContainerDark = androidx.compose.ui.graphics.Color(0xFF5C2320)

private val DarkColorScheme = darkColorScheme(
    primary = MintPrimaryDark,
    onPrimary = OnMintPrimaryDark,
    primaryContainer = ForestContainerDark,
    onPrimaryContainer = OnForestContainerDark,
    secondary = SageSecondaryDark,
    onSecondary = OnSageSecondaryDark,
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = OnSageContainerDark,
    tertiary = CoralTertiaryDark,
    onTertiary = OnCoralTertiaryDark,
    tertiaryContainer = CoralContainerDark,
    onTertiaryContainer = OnCoralContainerDark,
    background = PineBackgroundDark,
    onBackground = OffWhiteOnDark,
    surface = MossSurfaceDark,
    onSurface = OffWhiteOnDark,
    surfaceVariant = DeepMossVariantDark,
    onSurfaceVariant = MutedSageTextDark,
    outline = DarkOutline,
    outlineVariant = DarkHairline,
    error = ColorErrorDark,
    errorContainer = ColorErrorContainerDark
)

private val LightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = OnForestPrimary,
    primaryContainer = ForestContainer,
    onPrimaryContainer = OnForestContainer,
    secondary = EucalyptusSecondary,
    onSecondary = OnEucalyptusSecondary,
    secondaryContainer = EucalyptusContainer,
    onSecondaryContainer = OnEucalyptusContainer,
    tertiary = TerracottaTertiary,
    onTertiary = OnTerracottaTertiary,
    tertiaryContainer = TerracottaContainer,
    onTertiaryContainer = OnTerracottaContainer,
    background = LinenBackground,
    onBackground = BarkOnBackground,
    surface = CreamSurface,
    onSurface = BarkOnBackground,
    surfaceVariant = SageSurfaceVariant,
    onSurfaceVariant = MossOnSurfaceVariant,
    outline = SoftOutline,
    outlineVariant = HairlineOutline,
    error = AlertRed,
    errorContainer = AlertRedSoft
)

val PlantShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PlantBuddyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PlantShapes,
        content = content
    )
}
