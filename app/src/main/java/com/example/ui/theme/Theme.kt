package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CustomDarkColorScheme = darkColorScheme(
    primary = NeonTurquoise,
    onPrimary = Color(0xFF00201A),
    primaryContainer = Color(0xFF004D40),
    onPrimaryContainer = Color(0xFF70FFEA),
    secondary = BrightCyan,
    onSecondary = Color(0xFF002E33),
    secondaryContainer = Color(0xFF004B54),
    onSecondaryContainer = Color(0xFFE0F7FA),
    tertiary = PastelTurquoise,
    onTertiary = Color(0xFF00201B),
    background = DeepDarkBackground,
    onBackground = TextWhite,
    surface = DarkSurface,
    onSurface = TextWhite,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextGray
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // We focus on the requested Dark Theme
    content: @Composable () -> Unit,
) {
    // We strictly use our gorgeous turquoise-fluor dark palette
    val colorScheme = CustomDarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
