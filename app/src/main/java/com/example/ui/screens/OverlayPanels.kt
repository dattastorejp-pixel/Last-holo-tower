package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
import com.example.ui.PlaceholderModalData
import com.example.ui.components.HoloPanelFrame
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloCyanBright
import com.example.ui.theme.HoloMidnight
import com.example.ui.theme.HoloNavySurface
import com.example.ui.theme.IdolCrimson
import com.example.ui.theme.IdolGold
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightWhite

@Composable
fun HoloOverlayHost(
  uiState: MainMenuUiState,
  viewModel: MainMenuViewModel,
  onQuitConfirmed: () -> Unit,
) {
  BackHandler {
    viewModel.closeOverlays()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xB8050A17))
      .clickable(enabled = true, onClick = { viewModel.closeOverlays() })
      .padding(16.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .widthIn(max = 480.dp)
        .fillMaxWidth()
        .height(270.dp)
        .clickable(enabled = true, onClick = {}),
    ) {
      val placeholder = uiState.activePlaceholder
      when {
        placeholder != null -> PlaceholderModal(
          data = placeholder,
          onClose = { viewModel.closeOverlays() },
        )
        uiState.showQuitConfirm -> QuitConfirmPanel(
          onCancel = { viewModel.closeOverlays() },
          onQuitConfirmed = onQuitConfirmed,
        )
      }
    }
  }
}

@Composable
private fun PlaceholderModal(
  data: PlaceholderModalData,
  onClose: () -> Unit,
) {
  HoloPanelFrame(
    title = data.title,
    subtitle = "${data.category} • Placeholder",
    onClose = onClose,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .clip(RoundedCornerShape(12.dp))
        .background(HoloNavySurface)
        .border(1.dp, HoloCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
        .padding(16.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = Icons.Filled.AutoAwesome,
        contentDescription = null,
        tint = HoloCyanBright,
        modifier = Modifier.size(34.dp),
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = data.description,
        style = MaterialTheme.typography.bodyLarge.copy(color = StarlightWhite),
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Placeholder screen — main menu preview",
        style = MaterialTheme.typography.labelSmall.copy(color = StarlightMuted),
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(14.dp))
      Button(
        onClick = onClose,
        colors = ButtonDefaults.buttonColors(containerColor = HoloCyan, contentColor = HoloMidnight),
        modifier = Modifier.testTag("placeholder_back_button"),
      ) {
        Text("Back to Menu")
      }
    }
  }
}

@Composable
private fun QuitConfirmPanel(
  onCancel: () -> Unit,
  onQuitConfirmed: () -> Unit,
) {
  HoloPanelFrame(
    title = "Leave Stage?",
    subtitle = "Return to your device home screen",
    onClose = onCancel,
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = Icons.Filled.Star,
        contentDescription = null,
        tint = IdolGold,
        modifier = Modifier.size(38.dp),
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = "Exit HoloTower main menu?",
        style = MaterialTheme.typography.bodyLarge.copy(color = StarlightWhite),
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(16.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = onCancel) {
          Text("Cancel")
        }
        Button(
          onClick = onQuitConfirmed,
          colors = ButtonDefaults.buttonColors(containerColor = IdolCrimson, contentColor = StarlightWhite),
          modifier = Modifier.testTag("confirm_quit_button"),
        ) {
          Text("Quit")
        }
      }
    }
  }
}
