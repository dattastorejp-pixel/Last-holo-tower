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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.data.MatchMode
import com.example.data.db.ItemDrawableRegistry
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
import com.example.ui.RunEndReason
import com.example.ui.ShopUiState
import com.example.ui.components.TimberRivetFrame
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.EmeraldVictory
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
fun RunSummaryScreen(
  reason: RunEndReason,
  uiState: MainMenuUiState,
  viewModel: MainMenuViewModel,
) {
  BackHandler {
    viewModel.returnToMainMenuFromRunEnd()
  }

  val shop = uiState.shopState

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(HoloMidnight),
  ) {
    // Dusk / twilight tower backdrop matching the run-summary scene
    Image(
      painter = painterResource(id = R.drawable.img_holo_tower_backdrop_1797588608949),
      contentDescription = stringResource(R.string.cd_backdrop),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    // Warm sunset / twilight atmospheric tint
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color(0x8824192E),
              Color(0x663A2433),
              Color(0x8814101B),
            ),
          ),
        ),
    )

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
      val compact = maxHeight < 420.dp

      Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // LEFT COLUMN: Mode/Version/Level + Perk/Day strip + 3x3 Tower + HP Bar (No rank banner / user name)
        RunSummaryLeftTowerColumn(
          shop = shop,
          compact = compact,
          onTapTowerSlot = { idx ->
            shop.towerSlots.getOrNull(idx)?.let { viewModel.openItemDetail(it) }
          },
          onTapPerk = {
            viewModel.openPlaceholder(
              title = "Run Perk",
              category = "Placeholder",
              description = "Perk summary details are a placeholder in this build.",
            )
          },
          modifier = Modifier
            .weight(0.35f)
            .fillMaxHeight(),
        )

        // RIGHT COLUMN: Top HUD & Build Code buttons + Center Summary + Right Action Buttons + Bottom Inventory Tray
        Column(
          modifier = Modifier
            .weight(0.65f)
            .fillMaxHeight(),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          // Top Row: Center Day/Wins/Losses HUD + Copy/Paste Build Code buttons
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xE6261E1B))
                .border(1.5.dp, StageWoodLight, RoundedCornerShape(6.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RunHudStat(icon = Icons.Filled.WbSunny, tint = IdolGold, text = "${shop.day}")
              RunHudStat(icon = Icons.Filled.EmojiEvents, tint = IdolGoldHighlight, text = "${shop.wins}/${shop.maxWins}")
              RunHudStat(
                icon = Icons.Filled.SentimentVeryDissatisfied,
                tint = HoloCyanBright,
                text = "${shop.maxHearts - shop.hearts}/${shop.maxHearts}",
              )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              SmallWoodHeaderButton(
                label = "Copy Build Code",
                testTag = "run_summary_copy_code_button",
                onClick = {
                  viewModel.openPlaceholder(
                    title = "Copy Build Code",
                    category = "Placeholder",
                    description = "Build code export will be implemented once save/share format is defined.",
                  )
                },
              )
              SmallWoodHeaderButton(
                label = "Paste Build Code",
                testTag = "run_summary_paste_code_button",
                onClick = {
                  viewModel.openPlaceholder(
                    title = "Paste Build Code",
                    category = "Placeholder",
                    description = "Build code import will be implemented once save/share format is defined.",
                  )
                },
              )
            }
          }

          // Middle Area: Center Summary Text + Right Vertical Buttons (Endless only on 10 Wins!)
          Row(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            // Center Run Summary / Rating Change Callout (no rank banner or user name)
            Column(
              modifier = Modifier.weight(1f),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Text(
                text = if (reason == RunEndReason.TEN_WINS) "10 Battles Won!" else "10 Lives Lost",
                style = MaterialTheme.typography.headlineSmall.copy(
                  fontFamily = CinzelFontFamily,
                  color = if (reason == RunEndReason.TEN_WINS) EmeraldVictory else Color(0xFFF39696),
                  fontSize = if (compact) 20.sp else 24.sp,
                  fontWeight = FontWeight.Bold,
                  shadow = Shadow(Color.Black, Offset(0f, 2f), 4f),
                ),
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Rating Change:",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = CinzelFontFamily,
                  color = IdolGoldHighlight,
                  fontSize = if (compact) 14.sp else 16.sp,
                  shadow = Shadow(Color.Black, Offset(0f, 1.5f), 3f),
                ),
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = if (shop.mode == MatchMode.CASUAL) "None (Casual)" else "Ranked Placeholder",
                style = MaterialTheme.typography.headlineSmall.copy(
                  fontFamily = CinzelFontFamily,
                  color = StarlightWhite,
                  fontSize = if (compact) 19.sp else 23.sp,
                  fontWeight = FontWeight.Bold,
                  shadow = Shadow(Color.Black, Offset(0f, 2f), 4f),
                ),
                textAlign = TextAlign.Center,
              )
            }

            // Right Action Column: Endless Mode (10 Wins only) + Fight The Oak + To Menu
            Column(
              modifier = Modifier.width(if (compact) 156.dp else 176.dp),
              verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp),
              horizontalAlignment = Alignment.End,
            ) {
              if (reason == RunEndReason.TEN_WINS) {
                RunSummaryMenuButton(
                  label = "Endless Mode",
                  gradientColors = listOf(Color(0xFF5D2D3D), Color(0xFF421F2B), Color(0xFF2B141C)),
                  borderColor = Color(0xFF9F5A6E),
                  testTag = "run_summary_endless_button",
                  compact = compact,
                  onClick = {
                    viewModel.openPlaceholder(
                      title = "Endless Mode",
                      category = "Placeholder",
                      description = "Endless Mode progression has not been defined yet.",
                    )
                  },
                )
              }

              RunSummaryMenuButton(
                label = "Fight The Oak",
                gradientColors = listOf(Color(0xFF7D532B), Color(0xFF5C3B1E), Color(0xFF3E2612)),
                borderColor = IdolGold.copy(alpha = 0.7f),
                testTag = "run_summary_fight_oak_button",
                compact = compact,
                onClick = {
                  viewModel.openPlaceholder(
                    title = "Fight The Oak",
                    category = "Placeholder",
                    description = "The Oak boss encounter has not been defined yet.",
                  )
                },
              )

              RunSummaryMenuButton(
                label = "To Menu",
                gradientColors = listOf(StageWoodPlank, StageWoodMid, StageWoodDark),
                borderColor = StageWoodLight,
                testTag = "run_summary_to_menu_button",
                compact = compact,
                onClick = { viewModel.returnToMainMenuFromRunEnd() },
              )
            }
          }

          // Bottom Bar: Gold/Income + Level/XP/Luck + Inventory 6-slot Tray + Types/Bag strip
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
          ) {
            // Gold & Income
            Column(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xE6261E1B))
                .border(1.5.dp, StageWoodLight, RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = IdolGold, modifier = Modifier.size(16.dp))
                Text("${shop.gold}", style = MaterialTheme.typography.titleMedium.copy(color = StarlightWhite))
              }
              Text("Income: ${shop.income}", style = MaterialTheme.typography.labelSmall.copy(color = IdolGoldHighlight, fontSize = 10.sp))
            }

            // Level & XP Progress
            Column(
              modifier = Modifier
                .width(108.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xE6261E1B))
                .border(1.5.dp, StageWoodLight, RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
              Text("Level: ${shop.level}", style = MaterialTheme.typography.labelSmall.copy(color = StarlightWhite, fontSize = 10.sp))
              Spacer(modifier = Modifier.height(2.dp))
              LinearProgressIndicator(
                progress = { (shop.xp.toFloat() / shop.maxXp.toFloat()).coerceIn(0f, 1f) },
                color = Color(0xFFC084FC),
                trackColor = HoloMidnight,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(6.dp)
                  .clip(RoundedCornerShape(3.dp)),
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "${shop.xp}/${shop.maxXp} • Luck ${shop.luckPercent}%",
                style = MaterialTheme.typography.labelSmall.copy(color = StarlightMuted, fontSize = 9.sp),
              )
            }

            // Inventory 6-slot wooden bench tray
            Column(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xE62A201B))
                .border(2.dp, StageWoodLight, RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "Inventory",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontFamily = CinzelFontFamily,
                  color = StarlightWhite.copy(alpha = 0.85f),
                  fontSize = 11.sp,
                ),
              )
              Spacer(modifier = Modifier.height(3.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                shop.benchSlots.forEachIndexed { idx, item ->
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .minimumInteractiveComponentSize()
                      .height(38.dp)
                      .clip(RoundedCornerShape(5.dp))
                      .background(Color(0xFF1A1615))
                      .border(
                        width = 1.dp,
                        color = item?.rarityTier?.color?.copy(alpha = 0.7f) ?: Color(0xFF4D3E35),
                        shape = RoundedCornerShape(5.dp),
                      )
                      .clickable(enabled = item != null) {
                        if (item != null) viewModel.openItemDetail(item)
                      }
                      .testTag("run_summary_inventory_slot_$idx"),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (item != null) {
                      Image(
                        painter = painterResource(id = ItemDrawableRegistry.resIdFor(item.drawableKey)),
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                          .fillMaxSize()
                          .padding(2.dp)
                          .clip(RoundedCornerShape(4.dp)),
                      )
                    }
                  }
                }
              }
            }

            // Rightmost Types / Swap / Bag column
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(4.dp))
                  .background(Color(0xE6261E1B))
                  .border(1.dp, StageWoodLight, RoundedCornerShape(4.dp))
                  .padding(horizontal = 6.dp, vertical = 2.dp),
              ) {
                Text("Types", style = MaterialTheme.typography.labelSmall.copy(color = StarlightWhite, fontSize = 9.sp))
              }
              Box(
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .size(28.dp)
                  .clip(RoundedCornerShape(5.dp))
                  .background(Color(0xE6261E1B))
                  .border(1.dp, StageWoodLight, RoundedCornerShape(5.dp))
                  .clickable {
                    viewModel.openPlaceholder(
                      title = "Item Types",
                      category = "Placeholder",
                      description = "Build synergy breakdown is a placeholder in this build.",
                    )
                  },
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.SwapHoriz, contentDescription = "Item types", tint = StarlightWhite, modifier = Modifier.size(16.dp))
              }
              Box(
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .size(28.dp)
                  .clip(RoundedCornerShape(5.dp))
                  .background(Color(0xE6261E1B))
                  .border(1.dp, StageWoodLight, RoundedCornerShape(5.dp))
                  .clickable {
                    viewModel.openPlaceholder(
                      title = "Run Stats",
                      category = "Placeholder",
                      description = "Detailed run statistics are a placeholder in this build.",
                    )
                  },
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.Backpack, contentDescription = "Run stats", tint = IdolGold, modifier = Modifier.size(16.dp))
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
private fun RunSummaryLeftTowerColumn(
  shop: ShopUiState,
  compact: Boolean,
  onTapTowerSlot: (Int) -> Unit,
  onTapPerk: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text = shop.mode.title,
          style = MaterialTheme.typography.labelLarge.copy(color = IdolGoldHighlight, fontSize = 12.sp),
        )
        Text(
          text = stringResource(R.string.version_label),
          style = MaterialTheme.typography.labelSmall.copy(color = StarlightMuted, fontSize = 10.sp),
        )
      }

      Text(
        text = "Level: ${shop.level}",
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = CinzelFontFamily,
          color = StarlightWhite,
          fontSize = 15.sp,
          shadow = Shadow(Color.Black, Offset(0f, 2f), 4f),
        ),
      )
    }

    Row(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Side Perk / Day Strip
      Column(
        modifier = Modifier.width(38.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text("Perk", style = MaterialTheme.typography.labelSmall.copy(color = StarlightWhite, fontSize = 9.sp))
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF1F273B))
            .border(1.2.dp, HoloCyan, RoundedCornerShape(6.dp))
            .clickable(onClick = onTapPerk),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Filled.AutoAwesome, contentDescription = "Perk", tint = HoloCyanBright, modifier = Modifier.size(16.dp))
        }
        Text("Day ${shop.day}", style = MaterialTheme.typography.labelSmall.copy(color = IdolGold, fontSize = 9.sp))
        Box(
          modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF1A2A24))
            .border(1.2.dp, EmeraldVictory, RoundedCornerShape(6.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Filled.WbSunny, contentDescription = null, tint = IdolGold, modifier = Modifier.size(16.dp))
        }
      }

      // 3x3 Tower Frame + HP Bar
      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          repeat(5) {
            Box(
              modifier = Modifier
                .width(22.dp)
                .height(7.dp)
                .background(
                  Brush.verticalGradient(listOf(StageWoodLight, StageWoodMid)),
                  RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp),
                )
                .border(1.dp, StageWoodDark, RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)),
            )
          }
        }

        TimberRivetFrame(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .testTag("run_summary_tower_3x3"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .background(Color(0xCC221B17))
              .padding(5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            for (row in 0 until 3) {
              Row(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                for (col in 0 until 3) {
                  val slotIdx = row * 3 + col
                  val item = shop.towerSlots.getOrNull(slotIdx)
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .fillMaxHeight()
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(5.dp))
                      .background(Color(0xFF1A1615))
                      .border(
                        width = 1.2.dp,
                        color = if (item != null) item.rarityTier.color.copy(alpha = 0.85f) else Color(0xFF4D3E35),
                        shape = RoundedCornerShape(5.dp),
                      )
                      .clickable(enabled = item != null) { onTapTowerSlot(slotIdx) }
                      .padding(3.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (item != null) {
                      Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                      ) {
                        val statBadge = item.damage?.let { "$it" }
                          ?: item.heal?.let { "+$it" }
                          ?: item.shield?.let { "S$it" }
                          ?: "${item.cost}G"
                        Box(
                          modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(IdolCrimson.copy(alpha = 0.9f))
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                        ) {
                          Text(
                            text = statBadge,
                            color = StarlightWhite,
                            fontSize = if (compact) 8.sp else 9.sp,
                            fontWeight = FontWeight.Bold,
                          )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Image(
                          painter = painterResource(id = ItemDrawableRegistry.resIdFor(item.drawableKey)),
                          contentDescription = item.name,
                          contentScale = ContentScale.Fit,
                          modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(4.dp)),
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .background(Brush.verticalGradient(listOf(StageWoodPlank, StageWoodMid, StageWoodDark)))
            .border(1.dp, StageWoodDark),
        )

        Spacer(modifier = Modifier.height(3.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(30.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(StageWoodDark)
            .border(2.5.dp, StageWoodLight, RoundedCornerShape(5.dp))
            .padding(3.dp),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .clip(RoundedCornerShape(3.dp))
              .background(Brush.horizontalGradient(listOf(Color(0xFF4ADE80), Color(0xFF5EEAD4)))),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "${shop.towerHp}/${shop.maxTowerHp}",
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = CinzelFontFamily,
                color = StarlightWhite,
                fontSize = 14.sp,
                shadow = Shadow(Color.Black, Offset(0f, 1.5f), 3f),
              ),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun RunHudStat(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
  text: String,
) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.titleMedium.copy(
        fontFamily = CinzelFontFamily,
        color = StarlightWhite,
        fontSize = 15.sp,
      ),
    )
  }
}

@Composable
private fun SmallWoodHeaderButton(
  label: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(5.dp))
      .background(Brush.verticalGradient(listOf(StageWoodPlank, StageWoodMid, StageWoodDark)))
      .border(1.2.dp, StageWoodLight, RoundedCornerShape(5.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 7.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(
        color = StarlightWhite,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
      ),
    )
  }
}

@Composable
private fun RunSummaryMenuButton(
  label: String,
  gradientColors: List<Color>,
  borderColor: Color,
  testTag: String,
  compact: Boolean,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .minimumInteractiveComponentSize()
      .shadow(8.dp, RoundedCornerShape(6.dp))
      .clip(RoundedCornerShape(6.dp))
      .background(Brush.verticalGradient(gradientColors))
      .border(1.8.dp, borderColor, RoundedCornerShape(6.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = if (compact) 11.dp else 14.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.titleMedium.copy(
        fontFamily = CinzelFontFamily,
        color = StarlightWhite,
        fontSize = if (compact) 14.sp else 16.sp,
        fontWeight = FontWeight.Bold,
        shadow = Shadow(Color.Black, Offset(0f, 2f), 4f),
      ),
      textAlign = TextAlign.Center,
    )
  }
}
