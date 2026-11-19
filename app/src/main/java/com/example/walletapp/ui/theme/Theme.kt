package com.example.walletapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkScheme = darkColorScheme(
    primary = MintGreen,
    onPrimary = Color(0xFF04291D),
    primaryContainer = Color(0xFF0E5B45),
    onPrimaryContainer = MintGreen,
    secondary = Violet,
    onSecondary = Color(0xFF150B3D),
    secondaryContainer = Color(0xFF3A2E8F),
    onSecondaryContainer = Color(0xFFC9C0FF),
    tertiary = Amber,
    onTertiary = Color(0xFF2E2100),
    error = Coral,
    onError = Color(0xFF3B0A12),
    background = NavyBg,
    onBackground = Color(0xFFE7EAF6),
    surface = NavySurface,
    onSurface = Color(0xFFE7EAF6),
    surfaceVariant = NavySurfaceHigh,
    onSurfaceVariant = Color(0xFFA3ABC9),
    outline = NavyOutline,
    outlineVariant = NavyOutline,
    surfaceContainerLow = Color(0xFF0F1330),
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavySurfaceHigh,
    surfaceContainerHighest = Color(0xFF222A52)
)

private val LightScheme = lightColorScheme(
    primary = VioletDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE4DFFF),
    onPrimaryContainer = Color(0xFF2A1D7A),
    secondary = MintGreenDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD3F8EC),
    onSecondaryContainer = Color(0xFF00513B),
    tertiary = Amber,
    onTertiary = Color(0xFF2E2100),
    error = Color(0xFFD8394E),
    onError = Color.White,
    background = LightBg,
    onBackground = DarkText,
    surface = LightSurface,
    onSurface = DarkText,
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = MutedTextLight,
    outline = Color(0xFFD5D9E8),
    outlineVariant = Color(0xFFE2E5F0),
    surfaceContainerLow = Color(0xFFF9FAFD),
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = Color(0xFFE4E7F1)
)

@Composable
fun WalletAppTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = Typography,
        content = content
    )
}
