package com.campuslostandfound.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary         = Blue700,
    onPrimary       = White,
    primaryContainer = Blue100,
    secondary       = Green500,
    onSecondary     = White,
    error           = Red500,
    errorContainer  = Red100,
    background      = Grey50,
    onBackground    = Black,
    surface         = White,
    onSurface       = Black,
    surfaceVariant  = Grey100,
    outline         = Grey400,
)

@Composable
fun CampusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography  = AppTypography,
        content     = content
    )
}
