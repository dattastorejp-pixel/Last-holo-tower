package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.GameItemEntity
import com.example.data.db.ItemDrawableRegistry
import com.example.ui.HistoryTab
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
import com.example.ui.MatchHistoryEntry
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloCyanBright
import com.example.ui.theme.HoloMidnight
import com.example.ui.theme.IdolCrimson
import com.example.ui.theme.IdolGold
import com.example.ui.theme.IdolGoldHighlight
import com.example.ui.theme.StageWoodDark
import com.example.ui.theme.StageWoodLight
import com.example.ui.theme.StageWoodMid
import com.example.ui.theme.StageWoodPlank
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightWhite

@Composable
fun MatchHistoryScreen(
  uiState: MainMenuUiState,
  viewModel: MainMenuViewModel,
) {
  BackHandler {
    viewModel.closeHistory()
  }

  val displayedEntries = if (uiState.historyTab == HistoryTab.FAVOURITES) {
    uiState.matchHistory.filter { it.isFavorite }
  } else {
    uiState.matchHistory
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(HoloMidnight),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_holo_tower_backdrop_1797588608949),
      contentDescription = stringResource(R.string.cd_backdrop),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    // Soft slate atmospheric overlay matching the Match History reference
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0x88181D2B)),
    )

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
      val compact = maxHeight < 420.dp

      Column(modifier = Modifier.fillMaxSize()) {
        // Top Title: Match History
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Match History",
            style = MaterialTheme.typography.headlineMedium.copy(
              fontFamily = CinzelFontFamily,
              color = StarlightWhite,
              fontSize = if (compact) 22.sp else 26.sp,
              fontWeight = FontWeight.Bold,
              shadow = Shadow(Color.Black, Offset(0f, 2f), 4f),
            ),
          )
        }

        Row(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Left Sidebar: Recent, Favourites, Back
          Column(
            modifier = Modifier
              .width(126.dp)
              .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              HistorySideButton(
                label = "Recent",
                selected = uiState.historyTab == HistoryTab.RECENT,
                testTag = "history_recent_tab",
                onClick = { viewModel.selectHistoryTab(HistoryTab.RECENT) },
              )
              HistorySideButton(
                label = "Favourites",
                selected = uiState.historyTab == HistoryTab.FAVOURITES,
                testTag = "history_favourites_tab",
                onClick = { viewModel.selectHistoryTab(HistoryTab.FAVOURITES) },
              )
            }

            HistorySideButton(
              label = "Back",
              selected = false,
              testTag = "history_back_button",
              onClick = { viewModel.closeHistory() },
            )
          }

          // Main History List Area
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight(),
          ) {
            if (displayedEntries.isEmpty()) {
              Column(
                modifier = Modifier
                  .align(Alignment.Center)
                  .clip(RoundedCornerShape(8.dp))
                  .background(Color(0xCC242834))
                  .border(1.5.dp, StageWoodLight.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                  .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = if (uiState.historyTab == HistoryTab.FAVOURITES) {
                    "No favourite runs yet."
                  } else {
                    "No matches recorded yet."
                  },
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = CinzelFontFamily,
                    color = StarlightWhite,
                  ),
                )
                Text(
                  text = if (uiState.historyTab == HistoryTab.FAVOURITES) {
                    "Tap the star icon on any match row to bookmark it here."
                  } else {
                    "Finish a 10-win or 10-loss run to record your 9-slot tower build."
                  },
                  style = MaterialTheme.typography.bodyMedium.copy(color = StarlightMuted),
                  textAlign = TextAlign.Center,
                )
                if (uiState.historyTab == HistoryTab.RECENT) {
                  Spacer(modifier = Modifier.height(2.dp))
                  HistorySideButton(
                    label = "Preview 9-Slot Row",
                    selected = true,
                    testTag = "history_preview_sample_button",
                    onClick = { viewModel.addSampleHistoryPreview() },
                    modifier = Modifier.width(190.dp),
                  )
                }
              }
            } else {
              LazyColumn(
                modifier = Modifier
                  .fillMaxSize()
                  .testTag("history_list"),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
              ) {
                items(displayedEntries, key = { it.id }) { entry ->
                  MatchHistoryRow(
                    entry = entry,
                    compact = compact,
                    onTapItem = { item -> viewModel.openItemDetail(item) },
                    onTapPerk = {
                      viewModel.openPlaceholder(
                        title = "Match Perk",
                        category = "Placeholder",
                        description = "Perk history details are a placeholder in this build.",
                      )
                    },
                    onToggleFavorite = { viewModel.toggleHistoryFavorite(entry.id) },
                  )
                }
              }
            }
          }
        }
      }

      if (uiState.selectedItemDetail != null || uiState.activePlaceholder != null || uiState.showQuitConfirm) {
        HoloOverlayHost(
          uiState = uiState,
          viewModel = viewModel,
          onQuitConfirmed = {},
        )
      }
    }
  }
}

@Composable
private fun MatchHistoryRow(
  entry: MatchHistoryEntry,
  compact: Boolean,
  onTapItem: (GameItemEntity) -> Unit,
  onTapPerk: () -> Unit,
  onToggleFavorite: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(4.dp))
      .background(Color(0xD9343741))
      .border(1.dp, Color(0x557C8599), RoundedCornerShape(4.dp))
      .padding(horizontal = 10.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Date Column
    Text(
      text = entry.dateLabel,
      style = MaterialTheme.typography.titleSmall.copy(
        fontFamily = CinzelFontFamily,
        color = StarlightWhite,
        fontSize = if (compact) 11.sp else 13.sp,
        fontWeight = FontWeight.SemiBold,
      ),
      modifier = Modifier.width(86.dp),
    )

    // Horizontally Scrollable 9-Slot Tower Item Strip (~6 visible slots at a time, scroll L/R for slots 7-9)
    LazyRow(
      modifier = Modifier
        .weight(1f)
        .testTag("history_row_items_${entry.id}"),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      itemsIndexed(entry.towerSlots) { slotIdx, item ->
        HistoryTowerSlotItem(
          item = item,
          compact = compact,
          onClick = { if (item != null) onTapItem(item) },
          modifier = Modifier.testTag("history_item_slot_${entry.id}_$slotIdx"),
        )
      }
    }

    // Stats Column: Sun Day / Trophy Wins / Heart Lives
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      HistoryMiniStat(iconRes = R.drawable.ic_expo_sun, value = "${entry.day}")
      HistoryMiniStat(iconRes = R.drawable.ic_expo_trophy, value = "${entry.wins}")
      HistoryMiniStat(iconRes = R.drawable.ic_expo_heart, value = "${entry.hearts}")
    }

    // Perk Column
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
      Text(
        text = "Perk",
        style = MaterialTheme.typography.labelSmall.copy(
          color = StarlightWhite,
          fontSize = 8.sp,
        ),
      )
      Box(
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .size(26.dp)
          .clip(RoundedCornerShape(4.dp))
          .background(Color(0xFF1F273B))
          .border(1.dp, HoloCyan, RoundedCornerShape(4.dp))
          .clickable(onClick = onTapPerk),
        contentAlignment = Alignment.Center,
      ) {
        Image(
          painter = painterResource(id = R.drawable.ic_expo_star),
          contentDescription = "Perk",
          contentScale = ContentScale.Fit,
          modifier = Modifier.size(17.dp),
        )
      }
    }

    // Favorite Star Toggle (48.dp touch target via IconButton)
    IconButton(
      onClick = onToggleFavorite,
      modifier = Modifier.testTag("history_favorite_button_${entry.id}"),
    ) {
      if (entry.isFavorite) {
        Image(
          painter = painterResource(id = R.drawable.ic_expo_star),
          contentDescription = "Remove from favourites",
          contentScale = ContentScale.Fit,
          modifier = Modifier.size(24.dp),
        )
      } else {
        Icon(
          imageVector = Icons.Outlined.StarOutline,
          contentDescription = "Add to favourites",
          tint = StarlightMuted,
          modifier = Modifier.size(24.dp),
        )
      }
    }
  }
}

@Composable
private fun HistoryTowerSlotItem(
  item: GameItemEntity?,
  compact: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val slotSize = if (compact) 38.dp else 44.dp
  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .size(slotSize)
      .clip(RoundedCornerShape(5.dp))
      .background(Color(0xFF21242D))
      .border(
        width = 1.dp,
        color = item?.rarityTier?.color?.copy(alpha = 0.75f) ?: Color(0xFF474C59),
        shape = RoundedCornerShape(5.dp),
      )
      .clickable(enabled = item != null, onClick = onClick)
      .padding(2.dp),
    contentAlignment = Alignment.Center,
  ) {
    if (item != null) {
      Image(
        painter = painterResource(id = ItemDrawableRegistry.resIdFor(item.drawableKey)),
        contentDescription = item.name,
        contentScale = ContentScale.Fit,
        modifier = Modifier
          .fillMaxSize()
          .padding(bottom = 6.dp)
          .clip(RoundedCornerShape(3.dp)),
      )
      Text(
        text = item.rarityTier.label,
        color = item.rarityTier.color,
        fontSize = 8.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.align(Alignment.BottomCenter),
      )
    }
  }
}

@Composable
private fun HistoryMiniStat(
  @androidx.annotation.DrawableRes iconRes: Int,
  value: String,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Image(
      painter = painterResource(id = iconRes),
      contentDescription = null,
      contentScale = ContentScale.Fit,
      modifier = Modifier.size(16.dp),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge.copy(
        fontFamily = CinzelFontFamily,
        color = StarlightWhite,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
      ),
    )
  }
}

@Composable
private fun HistorySideButton(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .minimumInteractiveComponentSize()
      .shadow(6.dp, RoundedCornerShape(6.dp))
      .clip(RoundedCornerShape(6.dp))
      .background(Brush.verticalGradient(listOf(StageWoodPlank, StageWoodMid, StageWoodDark)))
      .border(
        width = if (selected) 2.dp else 1.5.dp,
        color = if (selected) IdolGoldHighlight else StageWoodLight,
        shape = RoundedCornerShape(6.dp),
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 10.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.titleMedium.copy(
        fontFamily = CinzelFontFamily,
        color = StarlightWhite,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        shadow = Shadow(Color.Black, Offset(0f, 1.5f), 3f),
      ),
      textAlign = TextAlign.Center,
    )
  }
}
