package com.example.randomfreegame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.randomfreegame.ui.RandomFreeGameApp
import com.example.randomfreegame.ui.theme.RandomFreeGameTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RandomFreeGameTheme {
                RandomFreeGameApp()
            }
        }
    }
}
