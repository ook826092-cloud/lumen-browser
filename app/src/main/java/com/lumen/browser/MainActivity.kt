package com.lumen.browser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.lumen.browser.browser.BrowserScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val dark = isSystemInDarkTheme()
            MaterialTheme(
                colorScheme = if (dark) DarkScheme else LightScheme,
            ) {
                BrowserScreen()
            }
        }
    }
}

/** 主色偏青，和「流光」的调子一致 */
private val LightScheme = lightColorScheme(
    primary = Color(0xFF0E7C86),
    onPrimary = Color.White,
    secondary = Color(0xFF3E7A8A),
    surface = Color(0xFFF7FAFB),
    background = Color(0xFFFFFFFF),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF6EE7F5),
    onPrimary = Color(0xFF00363B),
    secondary = Color(0xFF9ACBD8),
    surface = Color(0xFF12181C),
    background = Color(0xFF0B1013),
)
