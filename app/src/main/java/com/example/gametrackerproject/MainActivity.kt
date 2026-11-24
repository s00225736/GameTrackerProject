package com.example.gametrackerproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gametrackerproject.ui.GameTrackerApp
import com.example.gametrackerproject.ui.GameViewModel
import com.example.gametrackerproject.ui.theme.GameTrackerProjectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val gameViewModel: GameViewModel = viewModel()
            val isDarkTheme by gameViewModel.isDarkTheme.collectAsState()

            GameTrackerProjectTheme(darkTheme = isDarkTheme) {
                GameTrackerApp(viewModel = gameViewModel)
            }
        }
    }
}