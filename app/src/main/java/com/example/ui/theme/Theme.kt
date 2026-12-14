package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DpsDarkColorScheme = darkColorScheme(
    primary = SafetyYellow,
    onPrimary = Color(0xFF161200),
    primaryContainer = SafetyYellowContainerDark,
    onPrimaryContainer = SafetyYellowOnDarkContainer,
    secondary = EmergencyCrimson,
    onSecondary = Color.White,
    secondaryContainer = CrimsonContainerDark,
    onSecondaryContainer = Color(0xFFFECACA),
    tertiary = DieselEmerald,
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = DieselEmeraldContainerDark,
    onTertiaryContainer = Color(0xFFA7F3D0),
    error = EmergencyCrimson,
    onError = Color.White,
    errorContainer = CrimsonContainerDark,
    onErrorContainer = Color(0xFFFECACA),
    background = AsphaltBgDark,
    onBackground = TextPrimaryDark,
    surface = AsphaltSurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = AsphaltCardDark,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLow = AsphaltSurfaceDark,
    surfaceContainer = AsphaltCardDark,
    surfaceContainerHigh = AsphaltElevatedDark,
    outline = AsphaltOutlineDark,
    outlineVariant = Color(0xFF252D3D),
)

private val DpsLightColorScheme = lightColorScheme(
    primary = SafetyYellowDeep,
    onPrimary = Color(0xFF161200),
    primaryContainer = SafetyYellowContainerLight,
    onPrimaryContainer = SafetyYellowDarkText,
    secondary = EmergencyCrimsonDeep,
    onSecondary = Color.White,
    secondaryContainer = CrimsonContainerLight,
    onSecondaryContainer = Color(0xFF7F1D1D),
    tertiary = DieselEmerald,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF064E3B),
    error = EmergencyCrimsonDeep,
    onError = Color.White,
    errorContainer = CrimsonContainerLight,
    onErrorContainer = Color(0xFF7F1D1D),
    background = DaylightBgLight,
    onBackground = TextPrimaryLight,
    surface = DaylightSurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = DaylightContainerLight,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLow = DaylightSurfaceLight,
    surfaceContainer = DaylightCardLight,
    surfaceContainerHigh = DaylightContainerLight,
    outline = DaylightOutlineLight,
    outlineVariant = Color(0xFFE2E8F0),
)

val DpsShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun DiezzelPowerTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DpsDarkColorScheme else DpsLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = RoadOpsTypography,
        shapes = DpsShapes,
        content = content,
    )
}
