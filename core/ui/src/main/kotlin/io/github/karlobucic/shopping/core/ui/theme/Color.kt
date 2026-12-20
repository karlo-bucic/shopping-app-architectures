package io.github.karlobucic.shopping.core.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val Ink = Color(0xFF2C2C2A)
private val InkMuted = Color(0xFF5F5E5A)
private val Stone = Color(0xFFB4B2A9)
private val StoneLight = Color(0xFFD3D1C7)
private val Sand = Color(0xFFF1EFE8)

internal val ShoppingColorScheme = lightColorScheme(
    primary = Color(0xFF7F77DD),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEEDFE),
    onPrimaryContainer = Color(0xFF3C3489),
    background = Color.White,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Sand,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    inverseSurface = Ink,
    inverseOnSurface = Color.White,
    outline = Stone,
    outlineVariant = StoneLight,
    error = Color(0xFFE24B4A),
    onError = Color.White,
    errorContainer = Color(0xFFFCEBEB),
    onErrorContainer = Color(0xFFA32D2D),
)
