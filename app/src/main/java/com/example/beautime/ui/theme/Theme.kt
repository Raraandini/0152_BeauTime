package com.example.beautime.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun BeauTimeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Ink, secondary = Honey,
            background = Cream, surface = Color.White, onSurface = Ink,
            onBackground = Ink, outline = Line, error = Red),
        typography = SalonType, content = content
    )
}
