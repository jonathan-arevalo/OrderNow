package com.tuapp.ordernow.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = EcoGreen,
    secondary = RescueOrange,
    background = SurfaceLight,
    onPrimary = Color.White
)

private val DarkColors = darkColorScheme(
    primary = EcoGreenLight,
    secondary = RescueOrange
)

@Composable
fun OrderNowTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = OrderNowTypography,
        shapes = OrderNowShapes,
        content = content
    )
}