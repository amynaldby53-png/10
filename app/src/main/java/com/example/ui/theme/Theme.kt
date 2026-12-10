package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = DeepBronzeGold,
    onPrimary = ObsidianBlack,
    primaryContainer = Color(0xFFF2E6CE),
    onPrimaryContainer = Color(0xFF3E2D0F),
    secondary = ObsidianCharcoal,
    onSecondary = CreamSurface,
    secondaryContainer = CreamSurfaceAlt,
    onSecondaryContainer = ObsidianBlack,
    tertiary = ChampagneGold,
    onTertiary = ObsidianBlack,
    background = CreamBackground,
    onBackground = ObsidianBlack,
    surface = CreamSurface,
    onSurface = ObsidianBlack,
    surfaceVariant = CreamSurfaceAlt,
    onSurfaceVariant = MutedSlate,
    outline = CreamBorder,
    outlineVariant = CreamBorder,
    error = Color(0xFFB33A3A),
    onError = Color.White,
    errorContainer = Color(0xFFFBE9E9),
    onErrorContainer = Color(0xFFB33A3A)
)

private val DarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianBlack,
    primaryContainer = SoftGoldContainer,
    onPrimaryContainer = OnGoldContainer,
    secondary = BrightGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = DarkSurfaceAlt,
    onSecondaryContainer = DarkOnSurface,
    tertiary = DeepBronzeGold,
    onTertiary = ObsidianBlack,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceAlt,
    onSurfaceVariant = DarkMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = CrimsonSale,
    onError = ObsidianBlack,
    errorContainer = CrimsonSoft,
    onErrorContainer = Color(0xFFFFD8D6)
)

val AldabaiShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AldabaiTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AldabaiShapes,
        content = content
    )
}
