package com.campus.inspection.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val CampusGreen = Color(0xFF0F5132)
val CampusGreenLight = Color(0xFF198754)
val CampusMint = Color(0xFFD1E7DD)
val CampusGold = Color(0xFFF0B429)
val CampusInk = Color(0xFF17322A)
val CampusSurface = Color(0xFFF6F8F5)
val CampusError = Color(0xFFB3261E)

private val LightColors = lightColorScheme(
    primary = CampusGreen,
    onPrimary = Color.White,
    primaryContainer = CampusMint,
    onPrimaryContainer = CampusInk,
    secondary = CampusGreenLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6F3EA),
    onSecondaryContainer = CampusInk,
    tertiary = CampusGold,
    onTertiary = Color(0xFF3B2A00),
    background = CampusSurface,
    onBackground = CampusInk,
    surface = Color.White,
    onSurface = CampusInk,
    surfaceVariant = Color(0xFFE8EFE9),
    onSurfaceVariant = Color(0xFF4A5F55),
    error = CampusError
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7BD3A4),
    onPrimary = Color(0xFF00391F),
    primaryContainer = Color(0xFF0B5B36),
    onPrimaryContainer = Color(0xFFC6F1D7),
    secondary = Color(0xFF9AD5B3),
    background = Color(0xFF101713),
    surface = Color(0xFF17211B),
    surfaceVariant = Color(0xFF26332B),
    onSurface = Color(0xFFE1EFE5),
    onSurfaceVariant = Color(0xFFB8C9BE),
    error = Color(0xFFFFB4AB)
)

private val CampusShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

private val CampusTypography = Typography(
    headlineMedium = Typography().headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.sp
    ),
    titleLarge = Typography().titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = Typography().titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = Typography().labelLarge.copy(fontWeight = FontWeight.SemiBold)
)

@Composable
fun CampusInspectionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = CampusShapes,
        typography = CampusTypography,
        content = content
    )
}
