package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkTerminalColorScheme = darkColorScheme(
    primary = TerminalBlue,
    onPrimary = TerminalTextPrimary,
    secondary = TerminalGreen,
    onSecondary = TerminalTextPrimary,
    background = TerminalBackground,
    onBackground = TerminalTextPrimary,
    surface = TerminalSurface,
    onSurface = TerminalTextPrimary,
    error = TerminalRed,
    onError = TerminalTextPrimary,
    outline = TerminalBorder
)

@Composable
fun ERobotTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkTerminalColorScheme,
        typography = Typography,
        content = content
    )
}
