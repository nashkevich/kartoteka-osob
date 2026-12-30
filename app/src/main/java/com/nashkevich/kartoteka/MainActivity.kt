package com.nashkevich.kartoteka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F5F5B),
    secondaryContainer = Color(0xFFCDE5E2),
    onSecondaryContainer = Color(0xFF0B2E2B),
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FD0CA),
    onPrimary = Color(0xFF003733),
    secondaryContainer = Color(0xFF1F4B47),
    onSecondaryContainer = Color(0xFFCDE5E2),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors) {
                KartotekaApp()
            }
        }
    }
}
