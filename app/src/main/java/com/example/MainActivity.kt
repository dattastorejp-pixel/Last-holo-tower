package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainMenuViewModel
import com.example.ui.screens.MainMenuScreen
import com.example.ui.theme.HoloTowerTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      HoloTowerTheme {
        val viewModel: MainMenuViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        MainMenuScreen(
          uiState = uiState,
          viewModel = viewModel,
          onQuitConfirmed = { finish() },
        )
      }
    }
  }
}
