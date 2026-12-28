package com.utalk.apps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(
                primary = Color(0xFF5267E8),
                secondary = Color(0xFF16A98A),
                background = Color(0xFFF6F7FC),
                surface = Color.White
            )) {
                UtalkEntryPoint()
            }
        }
    }
}
