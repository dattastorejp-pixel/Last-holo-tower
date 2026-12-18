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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.GameItemEntity
import com.example.data.db.ItemDrawableRegistry
import com.example.ui.BattleOutcome
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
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
fun BattleScreen(
  uiState: MainMenuUiState,
  viewModel: MainMenuViewModel,
) {
  BackHandler {
    viewModel.returnToShopFromBattle()
  }

  val shop = uiState.shopState
  val outcome = uiState.battleOutcome
  val isYagooBoss = uiState.isYagooBossBattle

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(HoloMidnight),
  ) {
    // Mountain valley backdrop matching the battle scene
    Image(
      painter = painterResource(id = R.drawable.img_holo_tower_backdrop_1797588608949),
      contentDescription = stringResource(R.string.cd_backdrop),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    // Soft atmospheric scrim
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0x400A101E)),
    )

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
      val compact = maxHeight < 420.dp

      Column(modifier = Modifier.fillMaxSize()) {
        // Top Bar: Left Mode/Version/Back + Center Flag & Day/Wins/Lives HUD
        Box(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.align(Alignment.TopStart),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(36.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(StageWoodDark.copy(alpha = 0.9f))
                .border(1.dp, IdolGold.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                .clickable { viewModel.returnToShopFromBattle() }
                .testTag("battle_back_to_shop_button"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = if (isYagooBoss) "Back to Summary" else "Back to Shop",
                tint = StarlightWhite,
                modifier = Modifier.size(18.dp),
              )
            }
            Column {
              Text(
                text = if (isYagooBoss) "Yagoo Best Girl" else "${shop.mode.title} Mode",
                style = MaterialTheme.typography.labelLarge.copy(
                  color = if (isYagooBoss) IdolGoldHighlight else StarlightWhite,
                  fontSize = 12.sp,
                  shadow = Shadow(Color.Black, Offset(0f, 1.5f), 3f),
                ),
              )
              Text(
                text = if (isYagooBoss) "Boss Tower • Level ${shop.level}" else "${stringResource(R.string.version_label)} • Level ${shop.level}",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = HoloCyanBright,
                  fontSize = 10.sp,
                  shadow = Shadow(Color.Black, Offset(0f, 1.5f), 3f),
                ),
              )
            }
          }

          // Top-center HUD Bar (Surrender Flag + Day / Wins / Hearts or Losses + Victory Gold Pill)
          Column(
            modifier = Modifier.align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .size(32.dp)
                  .clip(RoundedCornerShape(5.dp))
                  .background(Color(0xE63D2B24))
                  .border(1.5.dp, StageWoodLight, RoundedCornerShape(5.dp))
                  .clickable {
                    viewModel.openPlaceholder(
                      title = "Match Options",
                      category = "Placeholder",
                      description = "Surrender and match options are placeholders until combat is defined.",
                    )
                  }
                  .testTag("battle_flag_button"),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.Flag,
                  contentDescription = "Match options",
                  tint = Color(0xFFF59E0B),
                  modifier = Modifier.size(16.dp),
                )
              }

              Row(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(Color(0xE6261E1B))
                  .border(1.5.dp, StageWoodLight, RoundedCornerShape(6.dp))
                  .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                BattleHudStat(icon = Icons.Filled.WbSunny, tint = IdolGold, text = "${shop.day}")
                BattleHudStat(icon = Icons.Filled.EmojiEvents, tint = IdolGoldHighlight, text = "${shop.wins}/${shop.maxWins}")
                if (outcome == BattleOutcome.DEFEAT) {
                  BattleHudStat(
                    icon = Icons.Filled.SentimentVeryDissatisfied,
                    tint = HoloCyanBright,
                    text = "${shop.maxHearts - shop.hearts}/${shop.maxHearts}",
                  )
                } else {
                  BattleHudStat(
                    icon = Icons.Filled.Favorite,
                    tint = IdolCrimson,
                    text = "${shop.hearts}/${shop.maxHearts}",
                  )
                }
              }
            }

            if (outcome == BattleOutcome.VICTORY) {
              Row(
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .background(Color(0xAA1F2937))
                  .border(1.dp, IdolGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                  .padding(horizontal = 10.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.MonetizationOn,
                  contentDescription = null,
                  tint = IdolGold,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = "+0",
                  style = MaterialTheme.typography.labelLarge.copy(
                    color = StarlightWhite,
                    fontSize = 12.sp,
                  ),
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Main Battle Area: Left Player 3x3 Tower + Center Area + Right Enemy 3x3 Tower
        Row(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          // Left Side: Perk/Day strip + Player 3x3 Crenellated Tower
          Row(
            modifier = Modifier
              .weight(0.36f)
              .fillMaxHeight(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            // Leftmost Perk & Day column
            Column(
              modifier = Modifier.width(38.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text("Perk", style = MaterialTheme.typography.labelSmall.copy(color = StarlightWhite, fontSize = 9.sp))
              Box(
                modifier = Modifier
                  .size(32.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .background(Color(0xFF1F273B))
                  .border(1.2.dp, HoloCyan, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = HoloCyanBright, modifier = Modifier.size(16.dp))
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

            // Player 3x3 Tower
            BattleTowerStructure(
              slots = shop.towerSlots,
              hpText = if (outcome == BattleOutcome.DEFEAT) "0/${shop.maxTowerHp}" else "${shop.towerHp}/${shop.maxTowerHp}",
              isEnemy = false,
              isDefeated = outcome == BattleOutcome.DEFEAT,
              isDamageMeter = false,
              compact = compact,
              testTag = "battle_player_tower_3x3",
              onTapSlot = { idx ->
                shop.towerSlots.getOrNull(idx)?.let { viewModel.openItemDetail(it) }
              },
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            )
          }

          // Center Area: FIGHT! OR VICTORY / DEFEAT + Continue + Log + Status Stacks
          Box(
            modifier = Modifier
              .weight(0.30f)
              .fillMaxHeight()
              .padding(horizontal = 6.dp),
          ) {
            if (outcome == BattleOutcome.NONE) {
              WoodenPlankButton(
                label = "FIGHT!",
                fontSize = if (compact) 20 else 24,
                testTag = "battle_fight_button",
                onClick = { viewModel.openBattleOutcomeSelector() },
                modifier = Modifier.align(Alignment.Center),
              )
            } else {
              val isVictory = outcome == BattleOutcome.VICTORY
              val bannerText = if (isVictory) "VICTORY" else "DEFEAT"
              val bannerColor = if (isVictory) Color(0xFF9EEB9A) else Color(0xFFF39696)

              Column(
                modifier = Modifier
                  .align(Alignment.TopCenter)
                  .padding(top = if (compact) 22.dp else 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 16.dp),
              ) {
                OutlinedBannerTitle(
                  text = bannerText,
                  fillColor = bannerColor,
                  compact = compact,
                )

                WoodenPlankButton(
                  label = "CONTINUE",
                  fontSize = if (compact) 14 else 16,
                  testTag = "battle_continue_button",
                  onClick = { viewModel.continueAfterBattle() },
                  modifier = Modifier.width(if (compact) 130.dp else 150.dp),
                )

                WoodenPlankButton(
                  label = "Log",
                  trailingIcon = Icons.Filled.Search,
                  trailingTint = HoloCyanBright,
                  fontSize = if (compact) 14 else 16,
                  testTag = "battle_log_button",
                  onClick = {
                    viewModel.openPlaceholder(
                      title = "Battle Log",
                      category = "Placeholder",
                      description = "Round-by-round item triggers and damage breakdown will appear here once combat is defined.",
                    )
                  },
                  modifier = Modifier.width(if (compact) 130.dp else 150.dp),
                )
              }

              // Bottom-left Player status stacks (matching Victory/Defeat screenshots)
              Column(
                modifier = Modifier
                  .align(Alignment.BottomStart)
                  .padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
              ) {
                StatusStackItem(icon = Icons.Filled.Bolt, tint = Color(0xFF38BDF8), value = "0", alignedEnd = false)
                StatusStackItem(icon = Icons.Filled.Shield, tint = Color(0xFF60A5FA), value = "0", alignedEnd = false)
                StatusStackItem(icon = Icons.Filled.LocalFireDepartment, tint = Color(0xFFFB923C), value = "0", alignedEnd = false)
                StatusStackItem(icon = Icons.Filled.Science, tint = Color(0xFF4ADE80), value = "0", alignedEnd = false)
                StatusStackItem(icon = Icons.Filled.WaterDrop, tint = Color(0xFFF87171), value = "0", alignedEnd = false)
              }

              // Bottom-right Enemy status stacks
              Column(
                modifier = Modifier
                  .align(Alignment.BottomEnd)
                  .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
              ) {
                StatusStackItem(icon = Icons.Filled.Bolt, tint = Color(0xFF38BDF8), value = "0", alignedEnd = true)
                StatusStackItem(icon = Icons.Filled.LocalFireDepartment, tint = Color(0xFFFB923C), value = "0", alignedEnd = true)
                StatusStackItem(icon = Icons.Filled.Science, tint = Color(0xFF4ADE80), value = "0", alignedEnd = true)
                StatusStackItem(icon = Icons.Filled.WaterDrop, tint = Color(0xFFF87171), value = "0", alignedEnd = true)
              }
            }
          }

          // Right Side: Enemy 3x3 Crenellated Tower (Fixed 9x yagoo_god in Yagoo Boss Battle, otherwise placeholder)
          val enemySlots = if (isYagooBoss) {
            List(9) { ItemDrawableRegistry.YAGOO_GOD_BOSS_ITEM }
          } else {
            List(9) { null }
          }
          BattleTowerStructure(
            slots = enemySlots,
            hpText = if (isYagooBoss) "DMG: ${uiState.playerDamageDealtToBoss}" else "0",
            isEnemy = true,
            isDefeated = outcome == BattleOutcome.VICTORY,
            isDamageMeter = isYagooBoss,
            compact = compact,
            testTag = "battle_enemy_tower_3x3",
            onTapSlot = { idx ->
              val slotItem = enemySlots.getOrNull(idx)
              if (slotItem != null) {
                viewModel.openItemDetail(slotItem)
              } else {
                viewModel.openPlaceholder(
                  title = "Enemy Tower Slot",
                  category = "Placeholder",
                  description = "Enemy tower items will appear here once combat is configured.",
                )
              }
            },
            modifier = Modifier
              .weight(0.34f)
              .fillMaxHeight(),
          )
        }
      }

      if (
        uiState.selectedItemDetail != null ||
        uiState.activePlaceholder != null ||
        uiState.showQuitConfirm ||
        uiState.showBattleOutcomeSelector
      ) {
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
private fun OutlinedBannerTitle(
  text: String,
  fillColor: Color,
  compact: Boolean,
) {
  val textStyle = MaterialTheme.typography.displaySmall.copy(
    fontFamily = CinzelFontFamily,
    fontWeight = FontWeight.ExtraBold,
    fontSize = if (compact) 28.sp else 36.sp,
    letterSpacing = 2.sp,
  )
  Box(contentAlignment = Alignment.Center) {
    Text(
      text = text,
      style = textStyle.copy(
        color = Color(0xFF0A0A0D),
        drawStyle = Stroke(width = 7f, join = StrokeJoin.Round),
      ),
    )
    Text(
      text = text,
      style = textStyle.copy(
        color = fillColor,
        shadow = Shadow(Color.Black, Offset(0f, 3f), 4f),
      ),
    )
  }
}

@Composable
private fun WoodenPlankButton(
  label: String,
  fontSize: Int,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  trailingIcon: ImageVector? = null,
  trailingTint: Color = StarlightWhite,
) {
  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .shadow(8.dp, RoundedCornerShape(6.dp))
      .clip(RoundedCornerShape(6.dp))
      .background(Brush.verticalGradient(listOf(StageWoodPlank, StageWoodMid, StageWoodDark)))
      .border(2.dp, StageWoodLight.copy(alpha = 0.9f), RoundedCornerShape(6.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 20.dp, vertical = 10.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleLarge.copy(
          fontFamily = CinzelFontFamily,
          color = StarlightWhite,
          fontSize = fontSize.sp,
          fontWeight = FontWeight.Bold,
          shadow = Shadow(Color.Black, Offset(0f, 2f), 4f),
        ),
      )
      if (trailingIcon != null) {
        Icon(
          imageVector = trailingIcon,
          contentDescription = null,
          tint = trailingTint,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
private fun StatusStackItem(
  icon: ImageVector,
  tint: Color,
  value: String,
  alignedEnd: Boolean,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    if (alignedEnd) {
      Text(
        text = value,
        style = MaterialTheme.typography.labelLarge.copy(
          color = StarlightWhite,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          shadow = Shadow(Color.Black, Offset(0f, 1.5f), 3f),
        ),
      )
      Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
    } else {
      Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.labelLarge.copy(
          color = StarlightWhite,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          shadow = Shadow(Color.Black, Offset(0f, 1.5f), 3f),
        ),
      )
    }
  }
}

@Composable
private fun BattleHudStat(
  icon: ImageVector,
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
private fun BattleTowerStructure(
  slots: List<GameItemEntity?>,
  hpText: String,
  isEnemy: Boolean,
  isDefeated: Boolean,
  isDamageMeter: Boolean,
  compact: Boolean,
  testTag: String,
  onTapSlot: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    // Crenellated wooden battlements at top of tower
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
            .height(8.dp)
            .background(
              Brush.verticalGradient(listOf(StageWoodLight, StageWoodMid)),
              RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp),
            )
            .border(1.dp, StageWoodDark, RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)),
        )
      }
    }

    // 3x3 Tower Grid inside TimberRivetFrame
    TimberRivetFrame(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .testTag(testTag),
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
              val item = slots.getOrNull(slotIdx)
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
                  .clickable { onTapSlot(slotIdx) }
                  .padding(3.dp),
                contentAlignment = Alignment.Center,
              ) {
                if (item != null) {
                  Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                  ) {
                    val statBadge = if (item.id < 0) {
                      "BOSS"
                    } else {
                      item.damage?.let { "$it" }
                        ?: item.heal?.let { "+$it" }
                        ?: item.shield?.let { "S$it" }
                        ?: "${item.cost}G"
                    }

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
                } else if (isEnemy) {
                  Icon(
                    imageVector = Icons.Filled.HelpOutline,
                    contentDescription = "Enemy placeholder slot",
                    tint = StarlightMuted.copy(alpha = 0.45f),
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }
    }

    // Wooden base planks
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(14.dp)
        .background(Brush.verticalGradient(listOf(StageWoodPlank, StageWoodMid, StageWoodDark)))
        .border(1.dp, StageWoodDark),
    )

    Spacer(modifier = Modifier.height(3.dp))

    // Bottom HP Bar
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(32.dp)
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
          .background(
            when {
              isDamageMeter -> Brush.horizontalGradient(listOf(Color(0xFF7F1D1D), Color(0xFFB91C1C)))
              isEnemy || isDefeated -> Brush.horizontalGradient(listOf(Color(0xFF28242A), Color(0xFF1C1920)))
              else -> Brush.horizontalGradient(listOf(Color(0xFF4ADE80), Color(0xFF5EEAD4)))
            },
          ),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = hpText,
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
