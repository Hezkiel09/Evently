package com.example.evently.presentation.timeline.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object EventlyColors {
    val Orange = Color(0xFFFF7A00)
    val OrangeLight = Color(0xFFFFB200)
    val Amber = Color(0xFFF59E0B)
    val Red = Color(0xFFB42318)
    val RedSoft = Color(0xFFFEECE9)
    val LiveDot = Color(0xFFE11D2A)
    val Cream = Color(0xFFFAF8F5)
    val FormBackground = Color(0xFFF8F9FB)
    val Ink = Color(0xFF1F2330)
    val Muted = Color(0xFF6B7280)
    val Border = Color(0xFFE5E7EB)
    val DoneCard = Color(0xFFD9D9D9)
    val Rail = Color(0xFFD9D6D1)
    val RailDot = Color(0xFFD1CEC8)
    val NeutralButton = Color(0xFFF1F2F4)
    val HeaderTop = Color(0xFF1B1038)
    val HeaderBottom = Color(0xFF3F2677)
    val HeaderAccent = Color(0xFFFFC83D)
}

@Composable
fun EventlyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = EventlyColors.Amber,
            onPrimary = Color.White,
            background = EventlyColors.Cream,
            onBackground = EventlyColors.Ink,
            surface = Color.White,
            onSurface = EventlyColors.Ink,
            error = EventlyColors.Red,
        ),
        content = content,
    )
}
