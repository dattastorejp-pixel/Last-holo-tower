package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.GameItemEntity
import com.example.data.db.ItemDrawableRegistry
import com.example.ui.BattleOutcome
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
import com.example.ui.PlaceholderModalData
import com.example.ui.RunEndReason
import com.example.ui.components.HoloPanelFrame
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloCyanBright
import com.example.ui.theme.HoloIndigoBorder
import com.example.ui.theme.HoloMidnight
import com.example.ui.theme.HoloNavyElevated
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
        .widthIn(max = 560.dp)
        .fillMaxWidth()
        .height(310.dp)
        .clickable(enabled = true, onClick = {}),
    ) {
      val itemDetail = uiState.selectedItemDetail
      val placeholder = uiState.activePlaceholder
      when {
        itemDetail != null -> ItemDetailModal(
          item = itemDetail,
          onClose = { viewModel.closeOverlays() },
        )
        placeholder != null -> PlaceholderModal(
          data = placeholder,
          onClose = { viewModel.closeOverlays() },
        )
        uiState.showBattleOutcomeSelector -> BattleOutcomeSelectorPanel(
          onSelectOutcome = { outcome -> viewModel.selectBattleOutcome(outcome) },
          onPreviewRunEnd = { reason -> viewModel.previewRunEnd(reason) },
          onCancel = { viewModel.closeOverlays() },
        )
        uiState.showQuitConfirm -> QuitConfirmPanel(
          onCancel = { viewModel.closeOverlays() },
          onQuitConfirmed = onQuitConfirmed,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ItemDetailModal(
  item: GameItemEntity,
  onClose: () -> Unit,
) {
  val tier = item.rarityTier
  val stats = buildList {
    item.damage?.let { add("DMG $it" to Color(0xFFFB7185)) }
    item.cooldown?.let { add("CD ${it}s" to HoloCyanBright) }
    item.charge?.let { add("CHG $it" to IdolGold) }
    item.crit?.let { add("CRIT $it%" to IdolGold) }
    item.multicast?.let { add("MULTI x$it" to Color(0xFFC084FC)) }
    item.poison?.let { add("PSN $it" to Color(0xFF4ADE80)) }
    item.burn?.let { add("BRN $it" to Color(0xFFFB923C)) }
    item.bleed?.let { add("BLD $it" to Color(0xFFF43F5E)) }
    item.shock?.let { add("SHK $it" to Color(0xFFFACC15)) }
    item.shield?.let { add("SHD $it" to Color(0xFF60A5FA)) }
    item.heal?.let { add("HEAL $it" to Color(0xFF34D399)) }
    item.lifesteal?.let { add("LS $it%" to Color(0xFFE879F9)) }
  }

  HoloPanelFrame(
    title = item.name,
    subtitle = "${item.tags} • ${item.itemType} • Cost ${item.cost}G",
    onClose = onClose,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(HoloNavySurface)
          .border(1.dp, tier.color.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
          .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Image(
          painter = painterResource(id = ItemDrawableRegistry.resIdFor(item.drawableKey)),
          contentDescription = item.name,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.5.dp, tier.color, RoundedCornerShape(10.dp)),
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "${item.starTier}-star tier  •  ${tier.label}  •  ${item.drawableKey}.png",
            style = MaterialTheme.typography.labelSmall.copy(color = tier.color),
          )
          if (stats.isNotEmpty()) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              stats.forEach { (label, color) ->
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(HoloNavyElevated)
                    .border(1.dp, color.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(color = color, fontSize = 11.sp),
                  )
                }
              }
            }
          } else {
            Text(
              text = "Support / Utility Item",
              style = MaterialTheme.typography.bodyMedium.copy(color = StarlightMuted),
            )
          }
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(HoloNavySurface)
          .border(1.dp, HoloIndigoBorder, RoundedCornerShape(12.dp))
          .padding(12.dp),
      ) {
        Text(
          text = "Ability",
          style = MaterialTheme.typography.titleMedium.copy(color = IdolGold),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = item.ability.ifBlank { "No special trigger effect listed." },
          style = MaterialTheme.typography.bodyLarge.copy(color = StarlightWhite),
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

@Composable
private fun BattleOutcomeSelectorPanel(
  onSelectOutcome: (BattleOutcome) -> Unit,
  onPreviewRunEnd: (RunEndReason) -> Unit,
  onCancel: () -> Unit,
) {
  HoloPanelFrame(
    title = "Battle Combat",
    subtitle = "Placeholder • Combat rules not implemented",
    onClose = onCancel,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .clip(RoundedCornerShape(12.dp))
        .background(HoloNavySurface)
        .border(1.dp, HoloCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
        .padding(14.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = Icons.Filled.AutoAwesome,
        contentDescription = null,
        tint = HoloCyanBright,
        modifier = Modifier.size(28.dp),
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Combat simulation has not been defined yet. Preview a battle or end-of-run result:",
        style = MaterialTheme.typography.bodyMedium.copy(color = StarlightWhite),
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(12.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
          onClick = { onSelectOutcome(BattleOutcome.VICTORY) },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldVictory, contentColor = HoloMidnight),
          modifier = Modifier.testTag("preview_victory_button"),
        ) {
          Text("Victory (+1)")
        }
        Button(
          onClick = { onSelectOutcome(BattleOutcome.DEFEAT) },
          colors = ButtonDefaults.buttonColors(containerColor = IdolCrimson, contentColor = StarlightWhite),
          modifier = Modifier.testTag("preview_defeat_button"),
        ) {
          Text("Defeat (-1)")
        }
        OutlinedButton(onClick = onCancel) {
          Text("Cancel")
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = { onPreviewRunEnd(RunEndReason.TEN_WINS) },
          modifier = Modifier.testTag("preview_ten_wins_button"),
        ) {
          Text("10 Wins Screen", color = EmeraldVictory)
        }
        OutlinedButton(
          onClick = { onPreviewRunEnd(RunEndReason.TEN_LOSSES) },
          modifier = Modifier.testTag("preview_ten_losses_button"),
        ) {
          Text("5 Lives Lost Screen", color = IdolCrimson)
        }
      }
    }
  }
}
