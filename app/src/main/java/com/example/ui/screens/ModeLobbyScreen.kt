package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HoloPack
import com.example.data.HoloPackCatalog
import com.example.data.MatchMode
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
import com.example.ui.components.StagePlankButton
import com.example.ui.components.StarlightAtmosphereLayer
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloCyanBright
import com.example.ui.theme.HoloIndigoBorder
import com.example.ui.theme.HoloMidnight
import com.example.ui.theme.IdolCrimson
import com.example.ui.theme.IdolGold
import com.example.ui.theme.IdolGoldHighlight
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.StageWoodDark
import com.example.ui.theme.StageWoodLight
import com.example.ui.theme.StageWoodMid
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightWhite

@Composable
fun ModeLobbyScreen(
  mode: MatchMode,
  uiState: MainMenuUiState,
  viewModel: MainMenuViewModel,
) {
  BackHandler {
    viewModel.closeModeLobby()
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

    // Darker slate-indigo scrim matching Oaken Tower's Pack/Perk overlay backdrop
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xC8141926)),
    )

    StarlightAtmosphereLayer(enabled = uiState.particlesEnabled)

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
      val compactHeight = maxHeight < 420.dp

      Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Left Sidebar: Packs label + ?, Perks label + ?, Back button
        Column(
          modifier = Modifier
            .width(96.dp)
            .fillMaxHeight(),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 8.dp),
          ) {
            SidebarSectionTag(label = "Packs")
            SidebarHelpBadge(
              testTag = "packs_help_button",
              onClick = {
                viewModel.openPlaceholder(
                  title = "Packs Info",
                  category = "Pack Selection",
                  description = "Select up to 8 Hololive generation packs to include in your tower card pool.",
                )
              },
            )
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            SidebarSectionTag(label = "Perks")
            SidebarHelpBadge(
              testTag = "perks_help_button",
              onClick = {
                viewModel.openPlaceholder(
                  title = "Perks Placeholder",
                  category = "Stage Perks",
                  description = "Perk selection slots and effects are placeholders in this build.",
                )
              },
            )
          }

          StagePlankButton(
            label = "Back",
            icon = null,
            iconTint = StarlightWhite,
            testTag = "lobby_back_button",
            onClick = { viewModel.closeModeLobby() },
            modifier = Modifier.fillMaxWidth(),
          )
        }

        // Center Column: Packs Panel (top) + Perks Placeholder Panel (bottom)
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          PacksFramePanel(
            selectedPackIds = uiState.selectedPackIds,
            randomPackCount = uiState.randomPackCount,
            onTogglePack = { viewModel.togglePack(it) },
            onSelectAll = { viewModel.selectAllPacks() },
            onClearAll = { viewModel.clearAllPacks() },
            onRandomize = { viewModel.randomizePacks() },
            modifier = Modifier
              .weight(0.47f)
              .fillMaxWidth(),
          )

          PerksPlaceholderFramePanel(
            selectedSlots = uiState.selectedPerkPlaceholders,
            onTapPerkTile = { idx -> viewModel.togglePerkPlaceholder(idx) },
            modifier = Modifier
              .weight(0.53f)
              .fillMaxWidth(),
          )
        }

        // Right Column: Casual/Ranked Title & START button
        Column(
          modifier = Modifier
            .width(if (compactHeight) 160.dp else 184.dp)
            .fillMaxHeight(),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = mode.title,
            style = MaterialTheme.typography.displayMedium.copy(
              color = if (mode == MatchMode.RANKED) IdolGoldHighlight else StarlightWhite,
              fontSize = if (compactHeight) 25.sp else 29.sp,
              shadow = Shadow(Color.Black, Offset(0f, 3f), 6f),
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
          )

          StagePlankButton(
            label = "START",
            icon = null,
            iconTint = IdolGold,
            testTag = "lobby_start_button",
            onClick = {
              viewModel.openPlaceholder(
                title = "${mode.title} Stage",
                category = "${uiState.selectedPackIds.size}/8 Packs Ready",
                description = "Matchmaking and tower combat are placeholders in this main menu preview.",
              )
            },
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 4.dp),
          )
        }
      }

      if (uiState.activePlaceholder != null || uiState.showQuitConfirm) {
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
private fun SidebarSectionTag(label: String) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(4.dp))
      .background(Color(0xD91A1F2B))
      .border(1.5.dp, Color(0xFF475569), RoundedCornerShape(4.dp))
      .padding(vertical = 6.dp, horizontal = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.titleLarge.copy(
        fontSize = 15.sp,
        color = StarlightWhite,
      ),
      maxLines = 1,
    )
  }
}

@Composable
private fun SidebarHelpBadge(
  testTag: String,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .size(48.dp)
      .clickable(onClick = onClick)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .size(34.dp)
        .shadow(4.dp, RoundedCornerShape(6.dp))
        .clip(RoundedCornerShape(6.dp))
        .background(Brush.verticalGradient(listOf(StageWoodLight, StageWoodDark)))
        .border(1.5.dp, IdolGold.copy(alpha = 0.65f), RoundedCornerShape(6.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.QuestionMark,
        contentDescription = "Info",
        tint = IdolGoldHighlight,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun TimberRivetFrame(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(
    modifier = modifier
      .shadow(10.dp, RoundedCornerShape(6.dp))
      .background(Color(0xE8171B26), RoundedCornerShape(6.dp))
      .border(
        width = 5.dp,
        brush = Brush.verticalGradient(listOf(StageWoodLight, StageWoodMid, StageWoodDark)),
        shape = RoundedCornerShape(6.dp),
      )
      .padding(6.dp),
  ) {
    content()
    // Corner metallic rivets
    val rivetModifier = Modifier
      .size(8.dp)
      .clip(RoundedCornerShape(2.dp))
      .background(Color(0xFF94A3B8))
      .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(2.dp))
    Box(modifier = rivetModifier.align(Alignment.TopStart))
    Box(modifier = rivetModifier.align(Alignment.TopEnd))
    Box(modifier = rivetModifier.align(Alignment.BottomStart))
    Box(modifier = rivetModifier.align(Alignment.BottomEnd))
  }
}

@Composable
private fun PacksFramePanel(
  selectedPackIds: Set<String>,
  randomPackCount: Int,
  onTogglePack: (String) -> Unit,
  onSelectAll: () -> Unit,
  onClearAll: () -> Unit,
  onRandomize: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val packRows = HoloPackCatalog.packs.chunked(4)

  TimberRivetFrame(modifier = modifier) {
    Row(modifier = Modifier.fillMaxSize()) {
      // Left 4-column scrollable pack grid
      Column(
        modifier = Modifier
          .weight(0.77f)
          .fillMaxHeight()
          .verticalScroll(scrollState)
          .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        packRows.forEach { rowPacks ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowPacks.forEach { pack ->
              PackTileButton(
                pack = pack,
                selected = pack.id in selectedPackIds,
                onClick = { onTogglePack(pack.id) },
                modifier = Modifier.weight(1f),
              )
            }
            repeat(4 - rowPacks.size) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }

      // Vertical scrollbar + timber divider
      TimberScrollbarDivider(scrollState = scrollState)

      // Right controls column inside Packs panel
      Column(
        modifier = Modifier
          .weight(0.23f)
          .fillMaxHeight()
          .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xB3121620))
            .border(1.dp, Color(0xFF3E4A61), RoundedCornerShape(4.dp))
            .padding(vertical = 6.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Packs: ${selectedPackIds.size}/${HoloPackCatalog.MAX_SELECTED_PACKS}",
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = CinzelFontFamily,
              color = if (selectedPackIds.size >= HoloPackCatalog.MAX_SELECTED_PACKS) IdolGold else SakuraPink,
              fontSize = 14.sp,
            ),
            maxLines = 1,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) {
          CompactUtilityPill(
            text = "all",
            testTag = "packs_all_button",
            onClick = onSelectAll,
            modifier = Modifier.weight(1f),
          )
          CompactUtilityPill(
            text = "clear",
            testTag = "packs_clear_button",
            onClick = onClearAll,
            modifier = Modifier.weight(1f),
          )
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(2.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(6.dp))
              .background(Brush.verticalGradient(listOf(Color(0xFF3D2E42), Color(0xFF231927))))
              .border(1.5.dp, IdolGold.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
              .clickable(onClick = onRandomize)
              .padding(vertical = 8.dp)
              .testTag("packs_random_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "Random",
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = CinzelFontFamily,
                color = StarlightWhite,
                fontSize = 13.sp,
              ),
              maxLines = 1,
            )
          }
          Text(
            text = "$randomPackCount/${HoloPackCatalog.MAX_SELECTED_PACKS}",
            style = MaterialTheme.typography.labelLarge.copy(
              color = StarlightWhite,
              fontSize = 12.sp,
            ),
          )
        }
      }
    }
  }
}

@Composable
private fun PackTileButton(
  pack: HoloPack,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgColors = if (selected) {
    listOf(pack.accentColor.copy(alpha = 0.34f), Color(0xFF1A2236))
  } else {
    listOf(Color(0xFF202532), Color(0xFF141821))
  }
  val borderColor = if (selected) pack.accentColor else Color(0xFF394256)

  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .height(48.dp)
      .clip(RoundedCornerShape(5.dp))
      .background(Brush.verticalGradient(bgColors))
      .border(
        width = if (selected) 2.dp else 1.2.dp,
        color = borderColor,
        shape = RoundedCornerShape(5.dp),
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 6.dp)
      .testTag("pack_tile_${pack.id}"),
    contentAlignment = Alignment.Center,
  ) {
    // Inner subtle frame line mirroring Oaken Tower pack plaques
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(3.dp)
        .border(
          width = 0.8.dp,
          color = if (selected) IdolGoldHighlight.copy(alpha = 0.55f) else Color(0x33FFFFFF),
          shape = RoundedCornerShape(3.dp),
        ),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = pack.name,
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = CinzelFontFamily,
          fontSize = if (pack.name.length > 10) 10.sp else 13.sp,
          color = if (selected) StarlightWhite else StarlightMuted,
          shadow = Shadow(Color.Black, Offset(0f, 1.5f), 3f),
        ),
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(horizontal = 4.dp),
      )
    }
  }
}

@Composable
private fun CompactUtilityPill(
  text: String,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clickable(onClick = onClick)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(6.dp))
        .background(Color(0xFF281F20))
        .border(1.2.dp, StageWoodLight, RoundedCornerShape(6.dp))
        .padding(vertical = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
          fontFamily = CinzelFontFamily,
          fontSize = 11.sp,
          color = StarlightWhite,
        ),
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun PerksPlaceholderFramePanel(
  selectedSlots: List<Int>,
  onTapPerkTile: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val placeholderCount = 16
  val rows = (0 until placeholderCount).toList().chunked(8)

  TimberRivetFrame(modifier = modifier) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Top row: 4 Placeholder Perk Slots + "Placeholder" badge
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 6.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          repeat(4) { slotIndex ->
            val assignedTile = selectedSlots.getOrNull(slotIndex)
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                  Brush.verticalGradient(listOf(Color(0xFF2A3142), Color(0xFF171B26))),
                )
                .border(1.5.dp, IdolGold.copy(alpha = 0.7f), RoundedCornerShape(6.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                  imageVector = when ((assignedTile ?: slotIndex) % 4) {
                    0 -> Icons.Filled.HelpOutline
                    1 -> Icons.Filled.AutoAwesome
                    2 -> Icons.Filled.Star
                    else -> Icons.Filled.Lock
                  },
                  contentDescription = "Perk placeholder slot",
                  tint = HoloCyanBright.copy(alpha = 0.85f),
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = "P${slotIndex + 1}",
                  style = MaterialTheme.typography.labelSmall.copy(
                    color = StarlightMuted,
                    fontSize = 8.sp,
                  ),
                )
              }
            }
          }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
          text = "Placeholder",
          style = MaterialTheme.typography.labelLarge.copy(
            color = StarlightMuted,
            fontSize = 11.sp,
          ),
        )
      }

      // Horizontal wooden divider bar
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(5.dp)
          .background(Brush.horizontalGradient(listOf(StageWoodDark, StageWoodLight, StageWoodDark))),
      )

      // Bottom scrollable 8-column grid of placeholder perk tiles
      Row(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .verticalScroll(scrollState)
            .padding(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          rows.forEach { rowIndices ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              rowIndices.forEach { tileIdx ->
                val isSelected = tileIdx in selectedSlots
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                      if (isSelected) Color(0xFF283757) else Color(0xFF1E2330),
                    )
                    .border(
                      width = if (isSelected) 1.8.dp else 1.2.dp,
                      color = if (isSelected) HoloCyan else Color(0xFF475569),
                      shape = RoundedCornerShape(6.dp),
                    )
                    .clickable { onTapPerkTile(tileIdx) }
                    .testTag("perk_placeholder_$tileIdx"),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = when (tileIdx % 4) {
                      0 -> Icons.Filled.HelpOutline
                      1 -> Icons.Filled.AutoAwesome
                      2 -> Icons.Filled.Star
                      else -> Icons.Filled.Lock
                    },
                    contentDescription = "Perk placeholder tile",
                    tint = if (isSelected) HoloCyanBright else StarlightMuted.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }
        }

        TimberScrollbarDivider(scrollState = scrollState)
      }
    }
  }
}

@Composable
private fun TimberScrollbarDivider(scrollState: ScrollState) {
  Box(
    modifier = Modifier
      .width(12.dp)
      .fillMaxHeight()
      .background(Color(0xFF2A1C14))
      .border(1.dp, StageWoodDark),
    contentAlignment = Alignment.TopCenter,
  ) {
    val fraction = if (scrollState.maxValue > 0) {
      scrollState.value.toFloat() / scrollState.maxValue.toFloat()
    } else {
      0f
    }
    Column(modifier = Modifier.fillMaxSize().padding(2.dp)) {
      if (fraction > 0f) {
        Spacer(modifier = Modifier.weight(fraction.coerceAtLeast(0.01f)))
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(26.dp)
          .clip(RoundedCornerShape(3.dp))
          .background(StageWoodLight)
          .border(0.8.dp, IdolGold.copy(alpha = 0.5f), RoundedCornerShape(3.dp)),
      )
      if (fraction < 1f) {
        Spacer(modifier = Modifier.weight((1f - fraction).coerceAtLeast(0.01f)))
      }
    }
  }
}

