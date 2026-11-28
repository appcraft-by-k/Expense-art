package com.appcraftbyk.expense.art.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal val LightColorScheme = lightColorScheme(
    primary = Color(0xFF246B45), onPrimary = Color.White,
    primaryContainer = Color(0xFFA9F2BF), onPrimaryContainer = Color(0xFF00210F),
    secondary = Color(0xFF506352), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD3E8D2), onSecondaryContainer = Color(0xFF0E1F12),
    tertiary = Color(0xFF3C6655), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFBEECD7), onTertiaryContainer = Color(0xFF002116),
    background = Color(0xFFF0F5EF), onBackground = Color(0xFF181D18),
    surface = Color(0xFFF0F5EF), onSurface = Color(0xFF181D18),
    surfaceVariant = Color(0xFFDDE5DB), onSurfaceVariant = Color(0xFF414941),
    surfaceTint = Color(0xFF246B45),
    surfaceBright = Color(0xFFF6FBF4), surfaceDim = Color(0xFFD6DCD4),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF6FBF4),
    surfaceContainer = Color(0xFFEBF1E9), surfaceContainerHigh = Color(0xFFE5EBE3),
    surfaceContainerHighest = Color(0xFFDFE5DD),
    outline = Color(0xFF717970), outlineVariant = Color(0xFFC1C9BE),
    inverseSurface = Color(0xFF2D332D), inverseOnSurface = Color(0xFFEDF3EB),
    inversePrimary = Color(0xFF8DD5A4),
    error = Color(0xFFB32632), onError = Color.White,
    errorContainer = Color(0xFFFFDAD8), onErrorContainer = Color(0xFF410009)
)

internal val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8DD5A4), onPrimary = Color(0xFF00391E),
    primaryContainer = Color(0xFF155232), onPrimaryContainer = Color(0xFFA9F2BF),
    secondary = Color(0xFFB7CCB6), onSecondary = Color(0xFF233426),
    secondaryContainer = Color(0xFF394B3B), onSecondaryContainer = Color(0xFFD3E8D2),
    tertiary = Color(0xFFA3D0BC), onTertiary = Color(0xFF07382A),
    tertiaryContainer = Color(0xFF244F3F), onTertiaryContainer = Color(0xFFBEECD7),
    background = Color(0xFF101510), onBackground = Color(0xFFDFE5DD),
    surface = Color(0xFF101510), onSurface = Color(0xFFDFE5DD),
    surfaceVariant = Color(0xFF414941), onSurfaceVariant = Color(0xFFC1C9BE),
    surfaceTint = Color(0xFF8DD5A4),
    surfaceBright = Color(0xFF363C35), surfaceDim = Color(0xFF101510),
    surfaceContainerLowest = Color(0xFF0B100B), surfaceContainerLow = Color(0xFF181D18),
    surfaceContainer = Color(0xFF1C211C), surfaceContainerHigh = Color(0xFF262C26),
    surfaceContainerHighest = Color(0xFF313731),
    outline = Color(0xFF8B9388), outlineVariant = Color(0xFF414941),
    inverseSurface = Color(0xFFDFE5DD), inverseOnSurface = Color(0xFF2D332D),
    inversePrimary = Color(0xFF246B45),
    error = Color(0xFFFFB3B0), onError = Color(0xFF680014),
    errorContainer = Color(0xFF471217), onErrorContainer = Color(0xFFFFDAD8)
)
