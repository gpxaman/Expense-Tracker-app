package com.expensetracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = AccentBlue,
    onPrimary = CardWhite,
    background = OffWhite,
    onBackground = NearBlack,
    surface = CardWhite,
    onSurface = NearBlack,
    surfaceVariant = LightGray,
    onSurfaceVariant = MediumGray,
    outline = LightGrayBorder,
    outlineVariant = LightGrayBorder
)

@Composable
fun ExpenseTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
