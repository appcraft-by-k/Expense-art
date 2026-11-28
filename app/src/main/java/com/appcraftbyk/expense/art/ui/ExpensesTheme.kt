package com.appcraftbyk.expense.art.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

@Composable
internal fun expensesColorScheme() = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) {
    darkColorScheme(
        primary = Color(0xFFABC7FF), onPrimary = Color(0xFF002F66),
        primaryContainer = Color(0xFF0C1C33), onPrimaryContainer = Color(0xFFABC7FF),
        secondary = Color(0xFF69DBAC), secondaryContainer = Color(0xFF1D4036),
        background = Color(0xFF121316), onBackground = Color(0xFFE3E2E6),
        surface = Color(0xFF121316), onSurface = Color(0xFFE3E2E6),
        surfaceContainerLow = Color(0xFF1B1B1F), surfaceContainer = Color(0xFF1F1F23),
        surfaceContainerHighest = Color(0xFF343538), surfaceContainerLowest = Color(0xFF0D0E11),
        onSurfaceVariant = Color(0xFFC2C6D3), outlineVariant = Color(0xFF343538),
        error = Color(0xFFFFB3B0), errorContainer = Color(0xFF471217)
    )
} else {
    lightColorScheme(
        primary = Color(0xFF225DB0), onPrimary = Color.White,
        primaryContainer = Color(0xFFD7E2FF), onPrimaryContainer = Color(0xFF003B7D),
        secondary = Color(0xFF006C49), secondaryContainer = Color(0xFFCEEFDF),
        background = Color(0xFFE9EDF3), onBackground = Color(0xFF17191D),
        surface = Color(0xFFE9EDF3), onSurface = Color(0xFF17191D),
        surfaceContainerLow = Color.White, surfaceContainer = Color(0xFFF0F2F5),
        surfaceContainerHighest = Color(0xFFE1E3E8), surfaceContainerLowest = Color(0xFFECEEF2),
        onSurfaceVariant = Color(0xFF555D6A), outlineVariant = Color(0xFFE1E3E8),
        error = Color(0xFFB32632), errorContainer = Color(0xFFFFDAD8)
    )
}
