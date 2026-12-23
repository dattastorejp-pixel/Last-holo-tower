package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.MatchMode
import com.example.data.db.ItemDrawableRegistry
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
import com.example.ui.RunEndReason
import com.example.ui.components.EmptySlotStarOutline
import com.example.ui.components.SharedTowerColumn
import com.example.ui.components.TowerSceneLayout
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.HoloMidnight

private val SummaryGoldMid = Color(0xFFE7BD68)
private val SummarySkyRim = Color(0xFF6DA8DF)
private val SummaryPanelTint = Color(0xFFDFEEFC)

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
    // Backdrop matching the run-summary stage
    Image(
      painter = painterResource(id = R.drawable.img_holo_tower_backdrop_1797588608949),
      contentDescription = stringResource(R.string.cd_backdrop),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    // Soft twilight concert tint so pastel Expo buttons & callout pop cleanly
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color(0x661D2240),
              Color(0x4D322548),
              Color(0x70151A2E),
            ),
          ),
        ),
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
      val towerTopOffset = TowerSceneLayout.topOffsetFromContent(compact)
      val towerPaneWidth = maxWidth * TowerSceneLayout.LeftTowerWidthFraction
      val towerHeight = (maxHeight - towerTopOffset).coerceAtLeast(0.dp)
      val rightAreaStart = towerPaneWidth + TowerSceneLayout.DividerGap

      // SHARED TOWER LAYER: exact same size & (x, y) anchor as Shop & Battle
      SharedTowerColumn(
        towerSlots = shop.towerSlots,
        selectedTowerIndex = null,
        towerHp = shop.towerHp,
        maxTowerHp = shop.maxTowerHp,
        towerLevel = shop.level,
        day = shop.day,
        compact = compact,
        onTapTowerSlot = { idx ->
          shop.towerSlots.getOrNull(idx)?.entity?.let { viewModel.openItemDetail(it) }
        },
        onTapPerkBadge = {
          viewModel.openPlaceholder(
            title = "Run Perk",
            category = "Placeholder",
            description = "Perk summary details are a placeholder in this build.",
          )
        },
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(top = towerTopOffset)
          .width(towerPaneWidth)
          .height(towerHeight),
      )

      // RIGHT AREA: Top HUD + Copy/Paste buttons, Center Summary + Right Action Buttons, Bottom Expo Dock
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(start = rightAreaStart, bottom = 4.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        // Top Row: Glossy HUD Pill + Copy / Paste Code buttons
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier.height(if (compact) 36.dp else 42.dp),
            contentAlignment = Alignment.Center,
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_hud_pill_frame),
              contentDescription = null,
              contentScale = ContentScale.FillBounds,
              modifier = Modifier.matchParentSize(),
            )
            Row(
              modifier = Modifier.padding(horizontal = if (compact) 22.dp else 28.dp),
              horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RunHudStat(iconRes = R.drawable.ic_expo_sun, text = "${shop.day}")
              RunHudStat(iconRes = R.drawable.ic_expo_trophy, text = "${shop.wins}/${shop.maxWins}")
              RunHudStat(
                iconRes = R.drawable.ic_expo_defeat,
                text = "${shop.maxHearts - shop.hearts}/${shop.maxHearts}",
              )
            }
          }

          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            SummaryImageButton(
              resId = R.drawable.img_btn_summary_copy,
              contentDescription = "Copy Build Code",
              aspectRatio = 335f / 125f,
              height = if (compact) 32.dp else 36.dp,
              testTag = "run_summary_copy_code_button",
              onClick = {
                viewModel.openPlaceholder(
                  title = "Copy Build Code",
                  category = "Placeholder",
                  description = "Build code export will be implemented once save/share format is defined.",
                )
              },
            )
            SummaryImageButton(
              resId = R.drawable.img_btn_summary_paste,
              contentDescription = "Paste Build Code",
              aspectRatio = 334f / 125f,
              height = if (compact) 32.dp else 36.dp,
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

        // Middle Area: Center Summary Callout + Right Vertical Action Buttons
        Row(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            SummaryOutlinedTitle(
              text = if (reason == RunEndReason.TEN_WINS) "${shop.maxWins} Battles Won!" else "${shop.maxHearts} Lives Lost",
              fillColor = if (reason == RunEndReason.TEN_WINS) Color(0xFF86EFAC) else Color(0xFFFDA4AF),
              outlineColor = if (reason == RunEndReason.TEN_WINS) Color(0xFF064E3B) else Color(0xFF881337),
              fontSize = if (compact) 22 else 28,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
              modifier = Modifier
                .shadow(4.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(Color(0xF0FFFFFF), Color(0xE8EAF3FF))))
                .border(1.5.dp, SummaryGoldMid, RoundedCornerShape(14.dp))
                .padding(horizontal = if (compact) 14.dp else 18.dp, vertical = if (compact) 6.dp else 8.dp),
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = "Rating Change",
                  style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = CinzelFontFamily,
                    color = Color(0xFF92400E),
                    fontSize = if (compact) 11.sp else 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                  ),
                )
                Text(
                  text = if (shop.mode == MatchMode.CASUAL) "None (Casual)" else "Ranked Placeholder",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = CinzelFontFamily,
                    color = Color(0xFF1E293B),
                    fontSize = if (compact) 15.sp else 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                  ),
                  textAlign = TextAlign.Center,
                )
              }
            }
          }

          Column(
            modifier = Modifier.padding(start = 8.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            if (reason == RunEndReason.TEN_WINS) {
              SummaryImageButton(
                resId = R.drawable.img_btn_summary_endless,
                contentDescription = "Endless Mode",
                aspectRatio = 386f / 154f,
                height = if (compact) 46.dp else 54.dp,
                testTag = "run_summary_endless_button",
                onClick = { viewModel.enterEndlessModeFromRunEnd() },
              )
            }

            SummaryImageButton(
              resId = R.drawable.img_btn_summary_yagoo,
              contentDescription = "Fight Yagoo Best Girl",
              aspectRatio = 439f / 176f,
              height = if (compact) 52.dp else 62.dp,
              testTag = "run_summary_fight_yagoo_button",
              onClick = { viewModel.openYagooBossBattle() },
            )

            SummaryImageButton(
              resId = R.drawable.img_btn_summary_menu,
              contentDescription = "To Menu",
              aspectRatio = 379f / 135f,
              height = if (compact) 42.dp else 48.dp,
              testTag = "run_summary_to_menu_button",
              onClick = { viewModel.returnToMainMenuFromRunEnd() },
            )
          }
        }

        // Bottom Expo Dock: Gold Pouch + Level/XP/Luck + 6-Slot Inventory + Types/Stats icon buttons
        Box(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = if (compact) 26.dp else 30.dp)
              .shadow(4.dp, RoundedCornerShape(14.dp))
              .clip(RoundedCornerShape(14.dp))
              .background(Brush.verticalGradient(listOf(Color(0xF5FFFFFF), SummaryPanelTint)))
              .border(1.5.dp, SummarySkyRim, RoundedCornerShape(14.dp))
              .padding(
                start = if (compact) 26.dp else 32.dp,
                end = 8.dp,
                top = 6.dp,
                bottom = 6.dp,
              ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            // Level & XP Progress
            Column(
              modifier = Modifier.width(if (compact) 92.dp else 106.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = "LV. ${shop.level}",
                  style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = CinzelFontFamily,
                    color = Color(0xFF1E293B),
                    fontSize = if (compact) 10.sp else 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                  ),
                )
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFDCFCE7))
                    .border(0.8.dp, Color(0xFF86EFAC), RoundedCornerShape(50))
                    .padding(horizontal = 4.dp, vertical = 1.dp),
                ) {
                  Text(
                    text = "+${shop.luckPercent}% Luck",
                    color = Color(0xFF166534),
                    fontSize = 6.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                  )
                }
              }
              LinearProgressIndicator(
                progress = { (shop.xp.toFloat() / shop.maxXp.toFloat()).coerceIn(0f, 1f) },
                color = Color(0xFFA855F7),
                trackColor = Color(0xFFE2E8F0),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(6.dp)
                  .clip(RoundedCornerShape(50)),
              )
              Text(
                text = "${shop.xp}/${shop.maxXp} XP",
                color = Color(0xFF475569),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
              )
            }

            // 6-slot pastel bench inventory tray
            Row(
              modifier = Modifier.weight(1f),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              shop.benchSlots.forEachIndexed { idx, owned ->
                val item = owned?.entity
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(if (compact) 36.dp else 40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFE2EEF9))))
                    .border(
                      width = 1.3.dp,
                      color = item?.rarityTier?.color?.copy(alpha = 0.8f) ?: Color(0xFFAECAE4),
                      shape = RoundedCornerShape(8.dp),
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
                      contentScale = ContentScale.Fit,
                      modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp),
                    )
                  } else {
                    EmptySlotStarOutline(modifier = Modifier.size(if (compact) 15.dp else 17.dp))
                  }
                }
              }
            }

            // Bottom-right glossy icon buttons: Item Types & Run Stats
            Row(
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              SummaryImageButton(
                resId = R.drawable.img_btn_summary_types,
                contentDescription = "Item types",
                aspectRatio = 1f,
                height = if (compact) 36.dp else 40.dp,
                testTag = "run_summary_types_button",
                onClick = {
                  viewModel.openPlaceholder(
                    title = "Item Types",
                    category = "Placeholder",
                    description = "Build synergy breakdown is a placeholder in this build.",
                  )
                },
              )
              SummaryImageButton(
                resId = R.drawable.img_btn_summary_stats,
                contentDescription = "Run stats",
                aspectRatio = 1f,
                height = if (compact) 36.dp else 40.dp,
                testTag = "run_summary_stats_button",
                onClick = {
                  viewModel.openPlaceholder(
                    title = "Run Stats",
                    category = "Placeholder",
                    description = "Detailed run statistics are a placeholder in this build.",
                  )
                },
              )
            }
          }

          // Overlapping Gold Pouch badge + "+X Income" pill on the left edge of the tray
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .align(Alignment.CenterStart)
              .offset(x = 2.dp, y = (-4).dp)
              .zIndex(3f),
          ) {
            Box(
              modifier = Modifier
                .height(if (compact) 42.dp else 48.dp)
                .aspectRatio(195f / 224f),
              contentAlignment = Alignment.Center,
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_badge_gold_pouch),
                contentDescription = "Gold: ${shop.gold}",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
              )
              Text(
                text = "${shop.gold}G",
                style = MaterialTheme.typography.labelLarge.copy(
                  fontFamily = CinzelFontFamily,
                  color = Color(0xFF4B2804),
                  fontSize = if (compact) 9.sp else 10.sp,
                  fontWeight = FontWeight.ExtraBold,
                  shadow = Shadow(Color(0xBBFFFBEB), Offset(0f, 0.8f), 1.5f),
                ),
                maxLines = 1,
                modifier = Modifier.offset(y = if (compact) 7.dp else 8.dp),
              )
            }
            Box(
              modifier = Modifier
                .offset(y = (-4).dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFDE68A))))
                .border(1.dp, SummaryGoldMid, RoundedCornerShape(50))
                .padding(horizontal = 4.dp, vertical = 1.dp),
            ) {
              Text(
                text = "+${shop.income} Income",
                color = Color(0xFF78350F),
                fontSize = 6.2.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
              )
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
private fun SummaryOutlinedTitle(
  text: String,
  fillColor: Color,
  outlineColor: Color,
  fontSize: Int,
) {
  val textStyle = MaterialTheme.typography.headlineSmall.copy(
    fontFamily = CinzelFontFamily,
    fontWeight = FontWeight.ExtraBold,
    fontSize = fontSize.sp,
    letterSpacing = 1.sp,
  )
  Box(contentAlignment = Alignment.Center) {
    Text(
      text = text,
      style = textStyle.copy(
        color = outlineColor,
        drawStyle = Stroke(width = 6f, join = StrokeJoin.Round),
      ),
      textAlign = TextAlign.Center,
    )
    Text(
      text = text,
      style = textStyle.copy(
        color = fillColor,
        shadow = Shadow(Color(0xAA000000), Offset(0f, 2f), 4f),
      ),
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun SummaryImageButton(
  @DrawableRes resId: Int,
  contentDescription: String,
  aspectRatio: Float,
  height: Dp,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .height(height)
      .aspectRatio(aspectRatio)
      .clickable(onClick = onClick)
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
private fun RunHudStat(
  @DrawableRes iconRes: Int,
  text: String,
) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
    Image(
      painter = painterResource(id = iconRes),
      contentDescription = null,
      contentScale = ContentScale.Fit,
      modifier = Modifier.size(19.dp),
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
