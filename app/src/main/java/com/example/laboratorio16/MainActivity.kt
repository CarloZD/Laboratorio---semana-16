package com.example.laboratorio16

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.laboratorio16.navigation.AppNavigation
import com.example.laboratorio16.ui.theme.Laboratorio16Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Laboratorio16Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White  // ← CAMBIAR A BLANCO
                ) {
                    AppNavigation()
                }
            }
        }
    }
}