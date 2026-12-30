package com.example.clutchteam

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.clutchteam.ui.navigation.ClutchTeamRoot
import com.example.clutchteam.ui.theme.ClutchTeamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Tema aplikasi selalu gelap, jadi ikon status bar dibuat terang
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        val container = (application as ClutchTeamApplication).container
        setContent {
            ClutchTeamTheme {
                ClutchTeamRoot(container)
            }
        }
    }
}
