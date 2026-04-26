package com.example.menulive.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary   = OrangePrimary,
    background = BgColor,
    onPrimary  = Color.White,
    onBackground = DarkBrown
)

@Composable
fun MenuLiveTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content     = content
    )
}