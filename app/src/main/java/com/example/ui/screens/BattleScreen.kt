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
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.db.OwnedItem
import com.example.ui.BattleOutcome
import com.example.ui.LiveBattleState
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
import com.example.ui.components.SharedTowerColumn
import com.example.ui.components.TowerSceneLayout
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
  val shop = uiState.shopState
  val outcome = uiState.battleOutcome
  val isYagooBoss = uiState.isYagooBossBattle
  val live by viewModel.liveBattle.collectAsStateWithLifecycle()

  BackHandler {
    viewModel.returnToShopFromBattle()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF8FC4EE)),
  ) {
    // Sunny pastel festival street battle backdrop (shown cleanly with no dark scrim)
    Image(
      painter = painterResource(id = R.drawable.img_battle_stage_backdrop),
      contentDescription = stringResource(R.string.cd_battle_backdrop),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(
          WindowInsets.safeDrawing
            .union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
        )
        .padding(
          start = TowerSceneLayout.ScreenHorizontalPadding,
          end = TowerSceneLayout.ScreenHorizontalPadding,
          top = TowerSceneLayout.ScreenTopPadding,
          bottom = TowerSceneLayout.ScreenBottomPadding,
        ),
    ) {
      val compact = TowerSceneLayout.isCompact(maxHeight)
      val headerHeight = TowerSceneLayout.headerHeight(compact)
      val towerTopOffset = TowerSceneLayout.topOffsetFromContent(compact)
      val towerPaneWidth = maxWidth * TowerSceneLayout.LeftTowerWidthFraction
      val towerHeight = (maxHeight - towerTopOffset).coerceAtLeast(0.dp)
      val rightAreaStart = towerPaneWidth + TowerSceneLayout.DividerGap

      // Left Header: Glossy Expo Back Button (fixed to same height as ShopScreen header)
      Row(
        modifier = Modifier
          .align(Alignment.TopStart)
          .width(towerPaneWidth)
          .height(headerHeight),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(if (compact) 36.dp else 42.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = isYagooBoss && !live.isActive && outcome != BattleOutcome.NONE) { viewModel.returnToShopFromBattle() }
            .testTag("battle_back_to_shop_button"),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_btn_ui_back),
            contentDescription = if (isYagooBoss) "Back to Summary" else "Back to Shop",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
          )
        }
      }

      // Top-center floating HUD Bar (Surrender Flag + Day / Wins / Hearts or Losses + Victory Gold Pill)
      // Floated via zIndex so Victory "+0" pill never pushes down either tower
      Column(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .zIndex(2f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .size(if (compact) 34.dp else 38.dp)
              .clip(RoundedCornerShape(10.dp))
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
            Image(
              painter = painterResource(id = R.drawable.img_btn_ui_flag),
              contentDescription = "Match options",
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize(),
            )
          }

          Box(
            modifier = Modifier
              .height(if (compact) 38.dp else 42.dp)
              .padding(vertical = 1.dp),
            contentAlignment = Alignment.Center,
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_hud_pill_frame),
              contentDescription = null,
              contentScale = ContentScale.FillBounds,
              modifier = Modifier.matchParentSize(),
            )
            Row(
              modifier = Modifier.padding(horizontal = if (compact) 24.dp else 30.dp, vertical = 4.dp),
              horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 16.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              BattleHudStat(iconRes = R.drawable.ic_expo_sun, text = "${shop.day}")
              BattleHudStat(
                iconRes = R.drawable.ic_expo_trophy,
                text = if (shop.isEndlessMode) "${shop.wins}★" else "${shop.wins}/${shop.maxWins}",
              )
              if (outcome == BattleOutcome.DEFEAT) {
                BattleHudStat(
                  iconRes = R.drawable.ic_expo_defeat,
                  text = "${shop.maxHearts - shop.hearts}/${shop.maxHearts}",
                )
              } else {
                BattleHudStat(
                  iconRes = R.drawable.ic_expo_heart,
                  text = "${shop.hearts}/${shop.maxHearts}",
                )
              }
            }
          }
        }

        if (outcome == BattleOutcome.VICTORY) {
          Row(
            modifier = Modifier
              .shadow(3.dp, RoundedCornerShape(50))
              .clip(RoundedCornerShape(50))
              .background(Brush.verticalGradient(listOf(Color(0xFFFFFDF0), Color(0xFFFDE68A))))
              .border(1.2.dp, IdolGold, RoundedCornerShape(50))
              .padding(horizontal = 10.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.ic_expo_coin),
              contentDescription = null,
              contentScale = ContentScale.Fit,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "+${live.goldGained}",
              style = MaterialTheme.typography.labelLarge.copy(
                color = Color(0xFF78350F),
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
              ),
            )
          }
        }
      }

      // SHARED TOWER LAYER: exact same size & (x, y) anchor as ShopScreen
      val displayedPlayerHp = if (live.isActive || outcome != BattleOutcome.NONE) {
        live.playerHp.toInt().coerceAtLeast(0)
      } else {
        shop.towerHp
      }
      val displayedPlayerMaxHp = if (live.isActive || outcome != BattleOutcome.NONE) {
        live.playerMaxHp.toInt().coerceAtLeast(1)
      } else {
        shop.maxTowerHp
      }
      SharedTowerColumn(
        towerSlots = shop.towerSlots,
        selectedTowerIndex = if (live.isActive) live.activePlayerSlot else null,
        triggerPulseId = if (live.isActive) live.playerPulseId else 0,
        runtimeTemporaryBonusStats = live.playerItemTemporaryBonusStats,
        towerHp = displayedPlayerHp,
        maxTowerHp = displayedPlayerMaxHp,
        towerLevel = shop.level,
        day = shop.day,
        compact = compact,
        onTapTowerSlot = { idx ->
          shop.towerSlots.getOrNull(idx)?.entity?.let { viewModel.openItemDetail(it) }
        },
        onTapPerkBadge = { viewModel.openPerkModal() },
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(top = towerTopOffset)
          .width(towerPaneWidth)
          .height(towerHeight)
          .testTag("battle_player_tower_column"),
      )

      // CENTER ARENA: FIGHT! OR LIVE BATTLE OR VICTORY / DEFEAT + Continue + Log + Status Stacks
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(
            start = rightAreaStart,
            end = rightAreaStart,
            top = towerTopOffset,
          ),
      ) {
        when {
          live.isActive -> {
            LiveBattleOverlay(
              live = live,
              compact = compact,
              onCycleSpeed = { viewModel.cycleBattleSpeed() },
              modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (compact) 6.dp else 10.dp),
            )
          }
          outcome == BattleOutcome.NONE -> {
            ExpoImageButton(
              resId = R.drawable.img_btn_battle_fight,
              contentDescription = "Fight!",
              aspectRatio = 467f / 184f,
              height = if (compact) 54.dp else 66.dp,
              testTag = "battle_fight_button",
              enabled = shop.towerSlots.any { it != null },
              onClick = { viewModel.runLiveCombat() },
              modifier = Modifier.align(Alignment.Center),
            )
          }
          else -> {
            val isVictory = outcome == BattleOutcome.VICTORY
            val bannerText = if (isVictory) "VICTORY" else "DEFEAT"
            val bannerColor = if (isVictory) Color(0xFF9EEB9A) else Color(0xFFF39696)

            Column(
              modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (compact) 24.dp else 36.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp),
            ) {
              OutlinedBannerTitle(
                text = bannerText,
                fillColor = bannerColor,
                compact = compact,
              )

              ExpoImageButton(
                resId = R.drawable.img_btn_battle_continue,
                contentDescription = "Continue",
                aspectRatio = 386f / 153f,
                height = if (compact) 46.dp else 54.dp,
                testTag = "battle_continue_button",
                onClick = { viewModel.continueAfterBattle() },
              )

              ExpoImageButton(
                resId = R.drawable.img_btn_battle_log,
                contentDescription = "Battle Log",
                aspectRatio = 300f / 125f,
                height = if (compact) 40.dp else 46.dp,
                testTag = "battle_log_button",
                onClick = {
                  viewModel.openPlaceholder(
                    title = "Battle Log",
                    category = "Combat Breakdown",
                    description = live.battleLog.takeLast(14).joinToString("\n").ifEmpty {
                      "No combat events were recorded in this round."
                    },
                  )
                },
              )
            }
          }
        }

        if (live.isActive || outcome != BattleOutcome.NONE) {
          Column(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
          ) {
            StatusStackItem(iconRes = R.drawable.ic_expo_bolt, value = "${live.playerAilments["shock"] ?: 0}", alignedEnd = false, compact = compact)
            StatusStackItem(iconRes = R.drawable.ic_expo_shield, value = "${live.playerBlock.toInt()}", alignedEnd = false, compact = compact)
            StatusStackItem(iconRes = R.drawable.ic_expo_fire, value = "${live.playerAilments["burn"] ?: 0}", alignedEnd = false, compact = compact)
            StatusStackItem(iconRes = R.drawable.ic_expo_poison, value = "${live.playerAilments["poison"] ?: 0}", alignedEnd = false, compact = compact)
            StatusStackItem(iconRes = R.drawable.ic_expo_droplet, value = "${live.playerAilments["bleed"] ?: 0}", alignedEnd = false, compact = compact)
          }

          Column(
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
          ) {
            StatusStackItem(iconRes = R.drawable.ic_expo_bolt, value = "${live.enemyAilments["shock"] ?: 0}", alignedEnd = true, compact = compact)
            StatusStackItem(iconRes = R.drawable.ic_expo_shield, value = "${live.enemyBlock.toInt()}", alignedEnd = true, compact = compact)
            StatusStackItem(iconRes = R.drawable.ic_expo_fire, value = "${live.enemyAilments["burn"] ?: 0}", alignedEnd = true, compact = compact)
            StatusStackItem(iconRes = R.drawable.ic_expo_poison, value = "${live.enemyAilments["poison"] ?: 0}", alignedEnd = true, compact = compact)
            StatusStackItem(iconRes = R.drawable.ic_expo_droplet, value = "${live.enemyAilments["bleed"] ?: 0}", alignedEnd = true, compact = compact)
          }
        }
      }

      // RIGHT ENEMY TOWER: mirrored SharedTowerColumn (same exact size & baseline, PERK only, no DAY banner)
      val enemySlots = shop.enemyTowerSlots
      val enemyOwnedSlots = enemySlots.map { entity -> entity?.let { OwnedItem(it, it.cost) } }
      val displayedEnemyHp = if (live.isActive || outcome != BattleOutcome.NONE) {
        live.enemyHp.toInt().coerceAtLeast(0)
      } else {
        shop.enemyMaxTowerHp
      }
      val displayedEnemyMaxHp = if (live.isActive || outcome != BattleOutcome.NONE) {
        live.enemyMaxHp.toInt().coerceAtLeast(1)
      } else {
        shop.enemyMaxTowerHp
      }
      SharedTowerColumn(
        towerSlots = enemyOwnedSlots,
        selectedTowerIndex = if (live.isActive) live.activeEnemySlot else null,
        triggerPulseId = if (live.isActive) live.enemyPulseId else 0,
        towerHp = displayedEnemyHp,
        maxTowerHp = displayedEnemyMaxHp,
        towerLevel = shop.level,
        day = shop.day,
        compact = compact,
        isEnemy = true,
        isBossTheme = isYagooBoss,
        showDayBanner = false,
        headerTitleOverride = if (isYagooBoss) "YAGOO BOSS" else "ENEMY LV. ${shop.level}",
        hpTextOverride = if (isYagooBoss) {
          val liveBossDmg = if (live.isActive) {
            (live.enemyMaxHp - live.enemyHp).toInt().coerceAtLeast(0)
          } else {
            uiState.playerDamageDealtToBoss
          }
          "DMG: $liveBossDmg"
        } else {
          null
        },
        gridTestTag = "battle_enemy_tower_3x3",
        perkTestTag = "enemy_tower_perk_badge",
        slotTestTagPrefix = "enemy_tower_slot",
        onTapTowerSlot = { idx ->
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
        onTapPerkBadge = {
          viewModel.openPlaceholder(
            title = "Enemy Perk",
            category = "Placeholder",
            description = "Enemy tower perk slot effect is a placeholder in this build.",
          )
        },
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(top = towerTopOffset)
          .width(towerPaneWidth)
          .height(towerHeight),
      )

      if (shop.showPerkModal) {
        Box(modifier = Modifier.fillMaxSize().zIndex(100f)) {
          com.example.ui.components.TowerPerkModal(
            activePerk = shop.activePerk,
            onPerkRolled = { perk -> viewModel.claimRandomPerk(perk) },
            onDismiss = { viewModel.closePerkModal() },
          )
        }
      }

      if (
        uiState.selectedItemDetail != null ||
        uiState.activePlaceholder != null ||
        uiState.showQuitConfirm ||
        uiState.showBattleOutcomeSelector
      ) {
        Box(modifier = Modifier.fillMaxSize().zIndex(100f)) {
          HoloOverlayHost(
            uiState = uiState,
            viewModel = viewModel,
            onQuitConfirmed = {},
          )
        }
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
private fun ExpoImageButton(
  @DrawableRes resId: Int,
  contentDescription: String,
  aspectRatio: Float,
  height: androidx.compose.ui.unit.Dp,
  testTag: String,
  onClick: () -> Unit,
  enabled: Boolean = true,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .height(height)
      .aspectRatio(aspectRatio)
      .clickable(enabled = enabled, onClick = onClick)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(id = resId),
      contentDescription = contentDescription,
      contentScale = ContentScale.Fit,
      modifier = Modifier.fillMaxSize(),
    )
  }
}

@Composable
private fun LiveBattleOverlay(
  live: LiveBattleState,
  compact: Boolean,
  onCycleSpeed: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
  ) {
    // Battle Timer + Speed Toggle
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier = Modifier
          .shadow(3.dp, RoundedCornerShape(50))
          .clip(RoundedCornerShape(50))
          .background(
            Brush.verticalGradient(
              listOf(
                if (live.isOvertime) Color(0xFFF39696) else Color(0xFF8FC4EE),
                if (live.isOvertime) Color(0xFFE05353) else Color(0xFF4C8CD6),
              ),
            ),
          )
          .border(
            1.5.dp,
            if (live.isOvertime) Color(0xFFDC2626) else Color(0xFF1E4D8B),
            RoundedCornerShape(50),
          )
          .padding(horizontal = 12.dp, vertical = 5.dp),
      ) {
        Text(
          text = if (live.isOvertime) {
            "OVERTIME +${live.overtimeSeconds}s (${live.overtimeRatePercent}%/s)"
          } else {
            "TIME ${live.timerSeconds}s"
          },
          style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = CinzelFontFamily,
            color = Color.White,
            fontSize = if (compact) 11.5.sp else 13.5.sp,
            fontWeight = FontWeight.ExtraBold,
            shadow = Shadow(Color.Black, Offset(0f, 1f), 2f),
          ),
          maxLines = 1,
        )
      }

      Box(
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .shadow(2.dp, RoundedCornerShape(50))
          .clip(RoundedCornerShape(50))
          .background(Color(0xD90F172A))
          .border(1.2.dp, IdolGold, RoundedCornerShape(50))
          .clickable(onClick = onCycleSpeed)
          .padding(horizontal = 9.dp, vertical = 5.dp)
          .testTag("battle_speed_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "${live.speedMultiplier}x",
          style = MaterialTheme.typography.labelLarge.copy(
            color = IdolGoldHighlight,
            fontSize = if (compact) 11.sp else 12.sp,
            fontWeight = FontWeight.ExtraBold,
          ),
          maxLines = 1,
        )
      }
    }

    // Active action callout pill
    if (live.lastActionLabel.isNotBlank()) {
      val actorIsPlayer = live.activePlayerSlot != null
      val actorIsEnemy = live.activeEnemySlot != null
      val borderColor = when {
        actorIsPlayer -> HoloCyanBright
        actorIsEnemy -> Color(0xFFFBBF24)
        else -> Color(0xFF64748B)
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .shadow(3.dp, RoundedCornerShape(10.dp))
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xC90F172A))
          .border(1.2.dp, borderColor, RoundedCornerShape(10.dp))
          .padding(horizontal = 10.dp, vertical = if (compact) 4.dp else 6.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = live.lastActionLabel,
          style = MaterialTheme.typography.labelMedium.copy(
            color = Color.White,
            fontSize = if (compact) 10.sp else 11.sp,
            fontWeight = FontWeight.Bold,
          ),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    // Compact rolling Battle Log (kept above bottom status stacks)
    if (live.battleLog.isNotEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .shadow(4.dp, RoundedCornerShape(12.dp))
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xB8050A17))
          .padding(horizontal = 10.dp, vertical = if (compact) 6.dp else 8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text(
          text = "BATTLE LOG",
          style = MaterialTheme.typography.labelSmall.copy(
            color = HoloCyanBright,
            fontWeight = FontWeight.ExtraBold,
          ),
        )
        live.battleLog.takeLast(if (compact) 3 else 4).forEach { entry ->
          Text(
            text = entry,
            style = MaterialTheme.typography.bodySmall.copy(
              color = Color.White,
              fontSize = if (compact) 9.sp else 10.sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun StatusStackItem(
  @DrawableRes iconRes: Int,
  value: String,
  alignedEnd: Boolean,
  compact: Boolean,
) {
  val iconSize = if (compact) 18.dp else 21.dp
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .background(Color(0x8A1E293B))
      .padding(horizontal = 6.dp, vertical = 2.dp),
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
      Image(
        painter = painterResource(id = iconRes),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier.size(iconSize),
      )
    } else {
      Image(
        painter = painterResource(id = iconRes),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier.size(iconSize),
      )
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
  @DrawableRes iconRes: Int,
  text: String,
) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
    Image(
      painter = painterResource(id = iconRes),
      contentDescription = null,
      contentScale = ContentScale.Fit,
      modifier = Modifier.size(20.dp),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.titleMedium.copy(
        fontFamily = CinzelFontFamily,
        color = Color(0xFF1E293B),
        fontSize = 14.sp,
        fontWeight = FontWeight.ExtraBold,
      ),
    )
  }
}
