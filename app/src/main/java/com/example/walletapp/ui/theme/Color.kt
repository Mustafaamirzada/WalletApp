package com.example.walletapp.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val NavyBg = Color(0xFF0B0E1D)
val NavySurface = Color(0xFF131831)
val NavySurfaceHigh = Color(0xFF1B2242)
val NavyOutline = Color(0xFF2A3357)

val MintGreen = Color(0xFF3AE5B0)
val MintGreenDark = Color(0xFF00A97E)
val Violet = Color(0xFF8B7CF6)
val VioletDark = Color(0xFF5B48D8)
val Coral = Color(0xFFFF6B6B)
val Amber = Color(0xFFFFC24B)
val SkyBlue = Color(0xFF54C5F8)

val LightBg = Color(0xFFF6F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceHigh = Color(0xFFEEF0F8)
val DarkText = Color(0xFF151A2E)
val MutedTextLight = Color(0xFF6B7392)

val IncomeGreen = Color(0xFF2BD79A)
val ExpenseRed = Color(0xFFFF6B7D)

val CardGradientViolet = Brush.linearGradient(
    listOf(Color(0xFF6C5CE7), Color(0xFF4834B3), Color(0xFF2A1D7A))
)
val CardGradientMint = Brush.linearGradient(
    listOf(Color(0xFF00B894), Color(0xFF00875F), Color(0xFF03563F))
)
val CardGradientSunset = Brush.linearGradient(
    listOf(Color(0xFFFF8C6A), Color(0xFFE64A78), Color(0xFF8E1E5A))
)
val CardGradientOcean = Brush.linearGradient(
    listOf(Color(0xFF3D8BFF), Color(0xFF2A4FD8), Color(0xFF151F66))
)

val cardGradients = listOf(CardGradientViolet, CardGradientMint, CardGradientSunset, CardGradientOcean)
