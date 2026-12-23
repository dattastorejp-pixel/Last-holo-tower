package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import com.example.data.ItemRarityTier
import com.example.data.db.GameItemEntity
import com.example.data.db.OwnedItem
import com.example.data.db.ItemDrawableRegistry
import com.example.ui.theme.HoloCyanBright

// Rich sculpted antique gold shared by both player and rival Super Expo towers
private val CorniceGoldTop = Color(0xFFFFF0B8)
private val CorniceGoldMid = Color(0xFFE0AE4F)
private val CorniceGoldBot = Color(0xFFB37A23)
private val CorniceOutline = Color(0xFF6B4212)

private data class TowerPalette(
  val pillarLight: Color,
  val pillarMid: Color,
  val pillarDeep: Color,
  val rim: Color,
  val cavityTop: Color,
  val cavityBot: Color,
  val cavityBorder: Color,
  val shelfTop: Color,
  val shelfMid: Color,
  val shelfBot: Color,
  val shelfBorder: Color,
  val emptyTop: Color,
  val emptyBot: Color,
  val emptyOuterBorder: Color,
  val emptyInnerBorder: Color,
  val emptyStarStroke: Color,
  val pillTop: Color,
  val pillBot: Color,
  val pillShadow: Color,
  val perkTop: Color,
  val perkBot: Color,
  val perkText: Color,
  val hpTop: Color,
  val hpMid: Color,
  val hpBot: Color,
  val hpOutline: Color,
)

private val PlayerTowerPalette = TowerPalette(
  pillarLight = Color(0xFFC9ECFF),
  pillarMid = Color(0xFF84C5F1),
  pillarDeep = Color(0xFF569CD3),
  rim = Color(0xFF3F6996),
  cavityTop = Color(0xFFB9CDE2),
  cavityBot = Color(0xFF9CB6D1),
  cavityBorder = Color(0xFF6F8FAC),
  shelfTop = Color(0xFFF0F7FF),
  shelfMid = Color(0xFFA6C2DD),
  shelfBot = Color(0xFF6B8DAD),
  shelfBorder = Color(0xFF56799C),
  emptyTop = Color(0xFFDEE8F3),
  emptyBot = Color(0xFFC5D5E6),
  emptyOuterBorder = Color(0xFF8AA3BE),
  emptyInnerBorder = Color(0xFFA9C0D6),
  emptyStarStroke = Color(0xFF7B95B2),
  pillTop = Color(0xFFFFB6CE),
  pillBot = Color(0xFFEA5E8B),
  pillShadow = Color(0xCC701134),
  perkTop = Color(0xFFB5EAFF),
  perkBot = Color(0xFF66C0EC),
  perkText = Color(0xFF143656),
  hpTop = Color(0xFF7AE87E),
  hpMid = Color(0xFF2EC474),
  hpBot = Color(0xFF17925E),
  hpOutline = Color(0xFF0A3624),
)

private val EnemyTowerPalette = TowerPalette(
  pillarLight = Color(0xFFEBDCFF),
  pillarMid = Color(0xFFBA91ED),
  pillarDeep = Color(0xFF8B5AC4),
  rim = Color(0xFF4F2F7B),
  cavityTop = Color(0xFFCBB9DF),
  cavityBot = Color(0xFFAA93C6),
  cavityBorder = Color(0xFF785F96),
  shelfTop = Color(0xFFF6EEFF),
  shelfMid = Color(0xFFBBA3D6),
  shelfBot = Color(0xFF7D629C),
  shelfBorder = Color(0xFF614780),
  emptyTop = Color(0xFFE7DDF2),
  emptyBot = Color(0xFFCFC0E2),
  emptyOuterBorder = Color(0xFF8E77AA),
  emptyInnerBorder = Color(0xFFB39EC9),
  emptyStarStroke = Color(0xFF7C6399),
  pillTop = Color(0xFFFFB0C4),
  pillBot = Color(0xFFD94A70),
  pillShadow = Color(0xCC5E0E24),
  perkTop = Color(0xFFE5CCFF),
  perkBot = Color(0xFFAE77EC),
  perkText = Color(0xFF331854),
  hpTop = Color(0xFFFF98A6),
  hpMid = Color(0xFFE34D67),
  hpBot = Color(0xFFB02B46),
  hpOutline = Color(0xFF4A0E1B),
)

private val BossTowerPalette = TowerPalette(
  pillarLight = Color(0xFFD4CEFF),
  pillarMid = Color(0xFF7A6EC7),
  pillarDeep = Color(0xFF453B8E),
  rim = Color(0xFF231B57),
  cavityTop = Color(0xFF9F96CC),
  cavityBot = Color(0xFF7A70AD),
  cavityBorder = Color(0xFF4F4680),
  shelfTop = Color(0xFFE5E1FF),
  shelfMid = Color(0xFF9288C2),
  shelfBot = Color(0xFF564D87),
  shelfBorder = Color(0xFF3A3268),
  emptyTop = Color(0xFFD5D0EE),
  emptyBot = Color(0xFFB9B2DA),
  emptyOuterBorder = Color(0xFF6D649E),
  emptyInnerBorder = Color(0xFF9990C2),
  emptyStarStroke = Color(0xFF5C528D),
  pillTop = Color(0xFFFFE596),
  pillBot = Color(0xFFD98E1A),
  pillShadow = Color(0xCC5C3304),
  perkTop = Color(0xFFD7D1FF),
  perkBot = Color(0xFF8378D1),
  perkText = Color(0xFF1F1850),
  hpTop = Color(0xFFFFB46E),
  hpMid = Color(0xFFE86A2E),
  hpBot = Color(0xFFB02626),
  hpOutline = Color(0xFF4A0E0E),
)

private const val CARD_PORTRAIT_ASPECT_RATIO = 0.72f

/**
 * Single source of truth for screen margins, header height, and left/right tower bounds
 * so the player tower renders at the exact same pixel size and position in both
 * ShopScreen and BattleScreen during the "Leave Shop" transition, grounded flush
 * to the bottom edge with zero empty gap below the HP pedestal.
 */
object TowerSceneLayout {
  val ScreenHorizontalPadding: Dp = 10.dp
  val ScreenTopPadding: Dp = 4.dp
  val ScreenBottomPadding: Dp = 0.dp
  val HeaderToTowerGap: Dp = 2.dp
  const val LeftTowerWidthFraction: Float = 0.34f
  val DividerGap: Dp = 8.dp
  val DividerWidth: Dp = 3.dp

  fun isCompact(availableHeight: Dp): Boolean = availableHeight < 420.dp
  fun headerHeight(compact: Boolean): Dp = if (compact) 36.dp else 42.dp
  fun topOffsetFromContent(compact: Boolean): Dp = headerHeight(compact) + HeaderToTowerGap
}

private val BannerPennantShape = GenericShape { size, _ ->
  moveTo(0f, 0f)
  lineTo(size.width, 0f)
  lineTo(size.width, size.height * 0.80f)
  lineTo(size.width * 0.50f, size.height)
  lineTo(0f, size.height * 0.80f)
  close()
}

@Composable
fun SharedTowerColumn(
  towerSlots: List<OwnedItem?>,
  selectedTowerIndex: Int?,
  towerHp: Int,
  maxTowerHp: Int,
  towerLevel: Int,
  day: Int,
  compact: Boolean,
  onTapTowerSlot: (Int) -> Unit,
  onTapPerkBadge: () -> Unit,
  modifier: Modifier = Modifier,
  isEnemy: Boolean = false,
  isBossTheme: Boolean = false,
  showDayBanner: Boolean = !isEnemy,
  headerTitleOverride: String? = null,
  hpTextOverride: String? = null,
  gridTestTag: String = "tower_3x3_grid",
  perkTestTag: String = "tower_perk_badge",
  slotTestTagPrefix: String = "tower_slot",
  triggerPulseId: Int = 0,
  runtimeTemporaryBonusStats: Map<Int, Map<String, Double>> = emptyMap(),
) {
  val palette = when {
    isBossTheme -> BossTowerPalette
    isEnemy -> EnemyTowerPalette
    else -> PlayerTowerPalette
  }

  val sideBannerWidth = if (compact) 46.dp else 54.dp
  val pedimentHeight = if (compact) 48.dp else 56.dp
  val corniceHeight = if (compact) 6.dp else 7.dp
  val pedestalHeight = if (compact) 40.dp else 46.dp

  val frameHorizInset = 3.dp
  val pillarHorizPad = if (compact) 6.dp else 8.dp
  val cavityHorizPad = if (compact) 4.dp else 5.dp
  val cardHorizGap = if (compact) 4.dp else 5.dp
  val totalFrameHorizPad = (frameHorizInset + pillarHorizPad + cavityHorizPad) * 2 + cardHorizGap * 2

  val frameVertPad = if (compact) 3.dp else 4.dp
  val cavityVertPad = if (compact) 4.dp else 5.dp
  val shelfDividerHeight = if (compact) 5.dp else 6.dp
  val rowVertGap = if (compact) 2.dp else 3.dp

  BoxWithConstraints(
    modifier = modifier,
    contentAlignment = Alignment.BottomCenter,
  ) {
    // Derive exact tower body width from available height so every slot is a tall portrait card (~3:4)
    val gridFrameHeight = (maxHeight - pedimentHeight - corniceHeight * 2 - pedestalHeight)
      .coerceAtLeast(150.dp)
    val availableCardsHeight = (gridFrameHeight - (frameVertPad + cavityVertPad) * 2 - (shelfDividerHeight + rowVertGap * 2) * 2)
      .coerceAtLeast(120.dp)
    val singleCardHeight = availableCardsHeight / 3f
    val targetCardWidth = singleCardHeight * CARD_PORTRAIT_ASPECT_RATIO
    val idealTowerBodyWidth = targetCardWidth * 3f + totalFrameHorizPad
    val maxAllowedTowerBodyWidth = (maxWidth - sideBannerWidth).coerceAtLeast(124.dp)
    val towerBodyWidth = idealTowerBodyWidth.coerceAtMost(maxAllowedTowerBodyWidth)

    val sideBannerBlock: @Composable () -> Unit = {
      TowerSideBanners(
        palette = palette,
        day = day,
        showDayBanner = showDayBanner,
        attachRightEdge = isEnemy,
        compact = compact,
        sideBannerWidth = sideBannerWidth,
        pedimentHeight = pedimentHeight,
        perkTestTag = perkTestTag,
        onTapPerkBadge = onTapPerkBadge,
      )
    }

    val towerBodyBlock: @Composable () -> Unit = {
      Column(
        modifier = Modifier
          .width(towerBodyWidth)
          .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        TowerPedimentHeader(
          palette = palette,
          titleText = headerTitleOverride ?: "TOWER LV. $towerLevel",
          compact = compact,
          modifier = Modifier
            .fillMaxWidth()
            .height(pedimentHeight)
            .zIndex(2f),
        )

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(corniceHeight)
            .zIndex(2f)
            .shadow(4.dp, RoundedCornerShape(3.dp))
            .clip(RoundedCornerShape(3.dp))
            .background(Brush.verticalGradient(listOf(CorniceGoldTop, CorniceGoldMid, CorniceGoldBot)))
            .border(1.2.dp, CorniceOutline, RoundedCornerShape(3.dp)),
        )

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = frameHorizInset)
            .shadow(8.dp, RoundedCornerShape(2.dp))
            .background(
              Brush.horizontalGradient(
                listOf(palette.pillarDeep, palette.pillarLight, palette.pillarMid, palette.pillarDeep),
              ),
            )
            .border(1.6.dp, palette.rim)
            .testTag(gridTestTag),
        ) {
          SidePillarRivet(Modifier.align(Alignment.CenterStart).padding(start = 1.dp))
          SidePillarRivet(Modifier.align(Alignment.CenterEnd).padding(end = 1.dp))

          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = pillarHorizPad, vertical = frameVertPad)
              .background(Brush.verticalGradient(listOf(palette.cavityTop, palette.cavityBot)))
              .border(1.2.dp, palette.cavityBorder),
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = cavityHorizPad, vertical = cavityVertPad),
              verticalArrangement = Arrangement.spacedBy(rowVertGap),
            ) {
              for (row in 0 until 3) {
                val rowHasPulse = triggerPulseId > 0 && selectedTowerIndex != null && (selectedTowerIndex / 3) == row
                Row(
                  modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .zIndex(if (rowHasPulse) 3f else 0f),
                  horizontalArrangement = Arrangement.spacedBy(cardHorizGap),
                ) {
                  for (col in 0 until 3) {
                    val slotIdx = row * 3 + col
                    val item = towerSlots.getOrNull(slotIdx)
                    val isSelected = selectedTowerIndex == slotIdx
                    ExpoTowerSlotCard(
                      item = item,
                      palette = palette,
                      selected = isSelected,
                      triggerPulseKey = if (isSelected) triggerPulseId else 0,
                      isEnemy = isEnemy,
                      temporaryBonusStats = runtimeTemporaryBonusStats[slotIdx] ?: item?.temporaryBonusStats.orEmpty(),
                      compact = compact,
                      testTag = "${slotTestTagPrefix}_${row}_$col",
                      onClick = { onTapTowerSlot(slotIdx) },
                      modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    )
                  }
                }

                if (row < 2) {
                  Box(
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(shelfDividerHeight)
                      .shadow(2.dp, RoundedCornerShape(1.dp))
                      .background(
                        Brush.verticalGradient(
                          listOf(palette.shelfTop, palette.shelfMid, palette.shelfBot),
                        ),
                      )
                      .border(0.7.dp, palette.shelfBorder),
                  )
                }
              }
            }
          }

          val bracketSize = if (compact) 18.dp else 22.dp
          CornerBracketOrnament(
            corner = BracketCorner.TOP_LEFT,
            modifier = Modifier.align(Alignment.TopStart).size(bracketSize),
          )
          CornerBracketOrnament(
            corner = BracketCorner.TOP_RIGHT,
            modifier = Modifier.align(Alignment.TopEnd).size(bracketSize),
          )
          CornerBracketOrnament(
            corner = BracketCorner.BOTTOM_LEFT,
            modifier = Modifier.align(Alignment.BottomStart).size(bracketSize),
          )
          CornerBracketOrnament(
            corner = BracketCorner.BOTTOM_RIGHT,
            modifier = Modifier.align(Alignment.BottomEnd).size(bracketSize),
          )
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(corniceHeight)
            .zIndex(2f)
            .shadow(4.dp, RoundedCornerShape(3.dp))
            .clip(RoundedCornerShape(3.dp))
            .background(Brush.verticalGradient(listOf(CorniceGoldTop, CorniceGoldMid, CorniceGoldBot)))
            .border(1.2.dp, CorniceOutline, RoundedCornerShape(3.dp)),
        )

        TowerHpPedestalBase(
          palette = palette,
          towerHp = towerHp,
          maxTowerHp = maxTowerHp,
          hpTextOverride = hpTextOverride,
          isFullBarOverride = hpTextOverride != null && isBossTheme,
          compact = compact,
          modifier = Modifier
            .fillMaxWidth()
            .height(pedestalHeight),
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxHeight(),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (!isEnemy) {
        sideBannerBlock()
        towerBodyBlock()
      } else {
        towerBodyBlock()
        sideBannerBlock()
      }
    }
  }
}

@Composable
private fun TowerSideBanners(
  palette: TowerPalette,
  day: Int,
  showDayBanner: Boolean,
  attachRightEdge: Boolean,
  compact: Boolean,
  sideBannerWidth: Dp,
  pedimentHeight: Dp,
  perkTestTag: String,
  onTapPerkBadge: () -> Unit,
) {
  val rodShape = if (attachRightEdge) {
    RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp)
  } else {
    RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp)
  }

  Column(
    modifier = Modifier
      .width(sideBannerWidth)
      .padding(top = pedimentHeight - 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Horizontal gold rod extending flush from tower cornice
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp),
      contentAlignment = if (attachRightEdge) Alignment.CenterStart else Alignment.CenterEnd,
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(5.dp)
          .clip(rodShape)
          .background(Brush.verticalGradient(listOf(CorniceGoldTop, CorniceGoldMid, CorniceGoldBot)))
          .border(1.dp, CorniceOutline, rodShape),
      )
    }

    Row(
      modifier = Modifier.width(if (compact) 25.dp else 30.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      GoldTwistedRope(modifier = Modifier.size(width = 3.dp, height = if (compact) 11.dp else 14.dp))
      GoldTwistedRope(modifier = Modifier.size(width = 3.dp, height = if (compact) 11.dp else 14.dp))
    }

    Box(
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .width(if (compact) 42.dp else 48.dp)
        .height(if (compact) 68.dp else 78.dp)
        .shadow(5.dp, BannerPennantShape)
        .clip(BannerPennantShape)
        .background(Brush.verticalGradient(listOf(palette.perkTop, palette.perkBot)))
        .border(2.dp, CorniceGoldMid, BannerPennantShape)
        .border(0.9.dp, CorniceOutline, BannerPennantShape)
        .clickable(onClick = onTapPerkBadge)
        .padding(bottom = 9.dp, top = 4.dp)
        .testTag(perkTestTag),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          AngelWingGraphic(
            flipHorizontal = false,
            outlineColor = palette.rim,
            modifier = Modifier.size(width = 11.dp, height = 10.dp),
          )
          GoldSparkleStar(modifier = Modifier.size(if (compact) 14.dp else 17.dp))
          AngelWingGraphic(
            flipHorizontal = true,
            outlineColor = palette.rim,
            modifier = Modifier.size(width = 11.dp, height = 10.dp),
          )
        }
        Text(
          text = "PERK",
          color = palette.perkText,
          fontSize = if (compact) 8.sp else 9.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 0.4.sp,
          maxLines = 1,
        )
        Box(
          modifier = Modifier
            .size(if (compact) 17.dp else 20.dp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF5B8), Color(0xFFEFB234))))
            .border(1.2.dp, CorniceOutline, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "?",
            color = Color(0xFF4B2D06),
            fontSize = if (compact) 10.sp else 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
          )
        }
      }
    }

    if (showDayBanner) {
      Row(
        modifier = Modifier
          .width(if (compact) 25.dp else 30.dp)
          .offset(y = (-6).dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        GoldTwistedRope(modifier = Modifier.size(width = 3.dp, height = if (compact) 16.dp else 20.dp))
        GoldTwistedRope(modifier = Modifier.size(width = 3.dp, height = if (compact) 16.dp else 20.dp))
      }

      Box(
        modifier = Modifier
          .offset(y = (-8).dp)
          .width(if (compact) 42.dp else 48.dp)
          .height(if (compact) 68.dp else 78.dp)
          .shadow(5.dp, BannerPennantShape)
          .clip(BannerPennantShape)
          .background(Brush.verticalGradient(listOf(Color(0xFFFFF6BF), Color(0xFFF3CB5E))))
          .border(2.dp, CorniceGoldMid, BannerPennantShape)
          .border(0.9.dp, CorniceOutline, BannerPennantShape)
          .padding(bottom = 10.dp, top = 5.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          RadiantSunGraphic(modifier = Modifier.size(if (compact) 26.dp else 30.dp))
          Text(
            text = "DAY $day",
            color = Color(0xFF4E310B),
            fontSize = if (compact) 8.sp else 9.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.2.sp,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun TowerPedimentHeader(
  palette: TowerPalette,
  titleText: String,
  compact: Boolean,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 5.dp)
        .align(Alignment.BottomCenter)
        .height(if (compact) 37.dp else 44.dp)
        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
        .background(
          Brush.verticalGradient(listOf(palette.pillarLight, palette.pillarMid, palette.pillarDeep)),
        )
        .border(1.6.dp, palette.rim, RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)),
    ) {
      SparkleGlint(modifier = Modifier.align(Alignment.BottomStart).padding(start = 10.dp, bottom = 6.dp).size(8.dp))
      SparkleGlint(modifier = Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 7.dp).size(9.dp))
      SparkleGlint(modifier = Modifier.align(Alignment.TopEnd).padding(end = 28.dp, top = 5.dp).size(7.dp), color = Color(0xFFFFF7CC))
    }

    AngelWingGraphic(
      flipHorizontal = false,
      outlineColor = palette.rim,
      modifier = Modifier
        .align(Alignment.TopStart)
        .offset(x = (-10).dp, y = if (compact) 1.dp else 0.dp)
        .size(width = if (compact) 38.dp else 44.dp, height = if (compact) 28.dp else 32.dp)
        .zIndex(2f),
    )
    AngelWingGraphic(
      flipHorizontal = true,
      outlineColor = palette.rim,
      modifier = Modifier
        .align(Alignment.TopEnd)
        .offset(x = 10.dp, y = if (compact) 1.dp else 0.dp)
        .size(width = if (compact) 38.dp else 44.dp, height = if (compact) 28.dp else 32.dp)
        .zIndex(2f),
    )

    Box(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .offset(y = 0.dp)
        .zIndex(3f),
      contentAlignment = Alignment.CenterStart,
    ) {
      Box(
        modifier = Modifier
          .padding(start = if (compact) 15.dp else 17.dp)
          .shadow(4.dp, RoundedCornerShape(14.dp))
          .clip(RoundedCornerShape(14.dp))
          .background(Brush.verticalGradient(listOf(palette.pillTop, palette.pillBot)))
          .border(1.5.dp, CorniceOutline, RoundedCornerShape(14.dp))
          .padding(
            start = if (compact) 15.dp else 18.dp,
            end = if (compact) 11.dp else 15.dp,
            top = 2.dp,
            bottom = 2.dp,
          ),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = titleText,
          color = Color.White,
          fontSize = if (compact) 9.sp else 10.5.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 0.3.sp,
          maxLines = 1,
          style = MaterialTheme.typography.labelLarge.copy(
            shadow = Shadow(palette.pillShadow, Offset(0f, 1.3f), 2.5f),
          ),
        )
      }

      CrownMedallionBadge(
        modifier = Modifier
          .offset(x = 0.dp, y = 2.dp)
          .size(width = if (compact) 25.dp else 29.dp, height = if (compact) 27.dp else 31.dp),
      )
    }

    Row(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = if (compact) 5.dp else 6.dp)
        .zIndex(2f),
      horizontalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GoldSparkleStar(modifier = Modifier.size(if (compact) 8.dp else 9.5.dp))
      GoldSparkleStar(modifier = Modifier.size(if (compact) 10.5.dp else 12.5.dp))
      GoldSparkleStar(modifier = Modifier.size(if (compact) 13.5.dp else 16.5.dp))
      GoldSparkleStar(modifier = Modifier.size(if (compact) 10.5.dp else 12.5.dp))
      GoldSparkleStar(modifier = Modifier.size(if (compact) 8.dp else 9.5.dp))
    }
  }
}

@Composable
private fun SidePillarRivet(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier
      .size(5.5.dp)
      .clip(CircleShape)
      .background(Brush.radialGradient(listOf(CorniceGoldTop, CorniceGoldMid)))
      .border(0.9.dp, CorniceOutline, CircleShape),
  )
}

@Composable
private fun TowerHpPedestalBase(
  palette: TowerPalette,
  towerHp: Int,
  maxTowerHp: Int,
  hpTextOverride: String?,
  isFullBarOverride: Boolean,
  compact: Boolean,
  modifier: Modifier = Modifier,
) {
  val isOvercapped = !isFullBarOverride && towerHp > maxTowerHp
  val ratio = if (isFullBarOverride) {
    1f
  } else {
    (towerHp.toFloat() / maxTowerHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
  }
  val hpLabel = hpTextOverride ?: "HP: $towerHp / $maxTowerHp"

  Box(
    modifier = modifier,
    contentAlignment = Alignment.TopCenter,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val inset = w * 0.03f
      val trapezoid = Path().apply {
        moveTo(inset, 0f)
        lineTo(w - inset, 0f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
      }
      drawPath(trapezoid, Brush.verticalGradient(listOf(palette.pillarLight, palette.pillarMid, palette.pillarDeep)))
      drawPath(trapezoid, palette.rim, style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round))
    }

    SparkleGlint(modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 5.dp).size(7.dp))
    SparkleGlint(modifier = Modifier.align(Alignment.BottomEnd).padding(end = 9.dp, bottom = 6.dp).size(8.dp))

    Box(
      modifier = Modifier
        .padding(top = if (compact) 6.dp else 7.dp)
        .fillMaxWidth(0.88f)
        .height(if (compact) 23.dp else 27.dp)
        .shadow(3.dp, RoundedCornerShape(50))
        .clip(RoundedCornerShape(50))
        .background(Brush.verticalGradient(listOf(CorniceGoldTop, CorniceGoldMid)))
        .border(1.3.dp, CorniceOutline, RoundedCornerShape(50))
        .padding(2.dp),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .clip(RoundedCornerShape(50))
          .background(Brush.verticalGradient(listOf(Color(0xFF33435C), Color(0xFF4F6482)))),
        contentAlignment = Alignment.CenterStart,
      ) {
        if (ratio > 0f) {
          Box(
            modifier = Modifier
              .fillMaxHeight()
              .fillMaxWidth(ratio)
              .clip(RoundedCornerShape(50))
              .background(
                Brush.verticalGradient(
                  if (isOvercapped) {
                    listOf(Color(0xFFFDE68A), palette.hpTop, palette.hpMid)
                  } else {
                    listOf(palette.hpTop, palette.hpMid, palette.hpBot)
                  },
                ),
              ),
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(3.5.dp)
                .align(Alignment.TopCenter)
                .padding(top = 1.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.42f)),
            )
          }
        }

        val labelStyle = MaterialTheme.typography.titleMedium.copy(
          fontSize = if (compact) 10.5.sp else 12.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 0.3.sp,
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text(
            text = hpLabel,
            maxLines = 1,
            style = labelStyle.copy(
              color = palette.hpOutline,
              drawStyle = Stroke(width = 4.5f, join = StrokeJoin.Round),
            ),
          )
          Text(
            text = hpLabel,
            maxLines = 1,
            style = labelStyle.copy(color = Color.White),
          )
        }
      }
    }
  }
}

@Composable
private fun ExpoTowerSlotCard(
  item: OwnedItem?,
  palette: TowerPalette,
  selected: Boolean,
  compact: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  triggerPulseKey: Int = 0,
  isEnemy: Boolean = false,
  temporaryBonusStats: Map<String, Double> = emptyMap(),
) {
  val pulseScale = remember { Animatable(1f) }
  val pulseGlow = remember { Animatable(0f) }

  LaunchedEffect(triggerPulseKey) {
    if (triggerPulseKey > 0) {
      coroutineScope {
        launch {
          pulseScale.snapTo(1f)
          pulseScale.animateTo(
            targetValue = 1.14f,
            animationSpec = tween(durationMillis = 75, easing = FastOutSlowInEasing),
          )
          pulseScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
              dampingRatio = Spring.DampingRatioMediumBouncy,
              stiffness = Spring.StiffnessMedium,
            ),
          )
        }
        launch {
          pulseGlow.snapTo(0.95f)
          pulseGlow.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
          )
        }
      }
    }
  }

  val pulseTransformModifier = Modifier
    .zIndex(if (pulseScale.value > 1.01f) 5f else 0f)
    .graphicsLayer {
      scaleX = pulseScale.value
      scaleY = pulseScale.value
    }

  if (item == null) {
    Box(
      modifier = modifier
        .then(pulseTransformModifier)
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(6.dp))
        .background(Brush.verticalGradient(listOf(palette.emptyTop, palette.emptyBot)))
        .border(
          width = if (selected) 2.dp else 1.2.dp,
          color = if (selected) HoloCyanBright else palette.emptyOuterBorder,
          shape = RoundedCornerShape(6.dp),
        )
        .clickable(onClick = onClick)
        .padding(2.5.dp)
        .testTag(testTag),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .border(0.9.dp, palette.emptyInnerBorder, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center,
      ) {
        EmptySlotStarOutline(
          strokeColor = palette.emptyStarStroke,
          modifier = Modifier.size(if (compact) 19.dp else 23.dp),
        )
      }
    }
    return
  }

  val entity = item.entity

  val style = when (entity.rarityTier) {
    ItemRarityTier.THREE_CRIMSON, ItemRarityTier.LEGENDARY -> TowerCardStyle(
      outerBorder = Color(0xFFB83B58),
      glowCenter = Color(0xFFFFEEF2),
      glowEdge = Color(0xFFF0718D),
      footerBg = Color(0xFFFFFAFB),
      footerLine = Color(0xFFEA9FB0),
      flagColor = Color(0xFFD13457),
    )
    ItemRarityTier.TWO_PURPLE, ItemRarityTier.EPIC -> TowerCardStyle(
      outerBorder = Color(0xFF773DB6),
      glowCenter = Color(0xFFF5EEFF),
      glowEdge = Color(0xFFB47CEE),
      footerBg = Color(0xFFFCFAFF),
      footerLine = Color(0xFFCEAAEE),
      flagColor = Color(0xFF662CB0),
    )
    ItemRarityTier.ONE_GOLD, ItemRarityTier.UNCOMMON -> TowerCardStyle(
      outerBorder = Color(0xFFB8801B),
      glowCenter = Color(0xFFFFFBE2),
      glowEdge = Color(0xFFF4C550),
      footerBg = Color(0xFFFFFDF4),
      footerLine = Color(0xFFEAC977),
      flagColor = Color(0xFFD5931D),
    )
    ItemRarityTier.RARE -> TowerCardStyle(
      outerBorder = Color(0xFF2878B8),
      glowCenter = Color(0xFFEAF5FF),
      glowEdge = Color(0xFF78B8E8),
      footerBg = Color(0xFFF7FBFF),
      footerLine = Color(0xFFB7D9F2),
      flagColor = Color(0xFF2563EB),
    )
    ItemRarityTier.ONE_SILVER, ItemRarityTier.COMMON -> TowerCardStyle(
      outerBorder = Color(0xFF6B89A8),
      glowCenter = Color(0xFFFFFFFF),
      glowEdge = Color(0xFFBED3E8),
      footerBg = Color(0xFFFAFDFF),
      footerLine = Color(0xFFBBD0E3),
      flagColor = Color(0xFF6585A6),
    )
  }

  val bonusDmg = item.permanentBonusStats["damage"]?.toInt() ?: 0
  val bonusHeal = item.permanentBonusStats["heal"]?.toInt() ?: 0
  val bonusShield = item.permanentBonusStats["shield"]?.toInt() ?: 0
  val effectiveDmg = (entity.damage ?: 0) + bonusDmg
  val effectiveHeal = (entity.heal ?: 0) + bonusHeal
  val effectiveShield = (entity.shield ?: 0) + bonusShield
  val statInfo: Pair<String, Color>? = when {
    entity.id < 0 -> "BOSS" to Color(0xFF9F1239)
    entity.damage != null -> "+$effectiveDmg DMG" to Color(0xFF9F1239)
    entity.heal != null -> "+$effectiveHeal HEAL" to Color(0xFF15803D)
    entity.shield != null -> "+$effectiveShield SHD" to Color(0xFF0369A1)
    bonusDmg > 0 -> "+$bonusDmg DMG" to Color(0xFF9F1239)
    bonusHeal > 0 -> "+$bonusHeal HEAL" to Color(0xFF15803D)
    bonusShield > 0 -> "+$bonusShield SHD" to Color(0xFF0369A1)
    (entity.multicast ?: 0) > 0 -> "+${entity.multicast} MULTI" to Color(0xFF7C3AED)
    else -> null
  }
  val temporaryStatLabel = temporaryBonusStats.entries
    .filter { it.value != 0.0 }
    .sortedBy { it.key }
    .joinToString(" · ") { (stat, value) ->
      val shortName = when (stat) {
        "damage" -> "DMG"
        "poison" -> "POI"
        "burn" -> "BURN"
        "bleed" -> "BLEED"
        "shock" -> "SHOCK"
        "shield" -> "SHD"
        "heal" -> "HEAL"
        "lifesteal" -> "LIFE"
        "crit" -> "CRIT"
        "multicast" -> "MULTI"
        "charge" -> "CHG"
        "cooldown" -> "CD"
        else -> stat.uppercase()
      }
      val amountText = if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
      "${if (value > 0) "+" else ""}$amountText $shortName"
    }

  val activeGlowTint = if (isEnemy) Color(0xFFFBBF24) else HoloCyanBright
  val activeFrameColor = when {
    pulseGlow.value > 0.05f -> activeGlowTint
    selected -> Color(0xFF0EA5E9)
    else -> style.outerBorder
  }

  Box(
    modifier = modifier
      .then(pulseTransformModifier)
      .minimumInteractiveComponentSize()
      .shadow(if (selected || pulseGlow.value > 0.05f) 6.dp else 2.5.dp, RoundedCornerShape(6.dp))
      .clip(RoundedCornerShape(6.dp))
      .background(activeFrameColor)
      .clickable(onClick = onClick)
      .padding(if (selected || pulseGlow.value > 0.05f) 2.2.dp else 1.5.dp)
      .testTag(testTag),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .clip(RoundedCornerShape(4.5.dp))
        .background(style.footerBg)
        .border(0.7.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(4.5.dp)),
    ) {
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(style.glowCenter, style.glowEdge),
            ),
          ),
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.70f), Color.Transparent),
              ),
            ),
        )

        SparkleGlint(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(top = 3.dp, end = 3.dp)
            .size(6.dp),
          color = Color.White.copy(alpha = 0.92f),
        )

        SmallBookmarkFlag(
          color = style.flagColor,
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(start = 3.dp)
            .size(width = if (compact) 8.dp else 10.dp, height = if (compact) 12.dp else 14.dp)
            .zIndex(2f),
        )

        Image(
          painter = painterResource(id = ItemDrawableRegistry.resIdFor(entity.drawableKey)),
          contentDescription = entity.name,
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .fillMaxSize()
            .padding(start = 3.dp, end = 3.dp, top = 4.dp, bottom = 2.dp),
        )

        if (pulseGlow.value > 0.01f) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.radialGradient(
                  colors = listOf(
                    Color.White.copy(alpha = pulseGlow.value * 0.55f),
                    activeGlowTint.copy(alpha = pulseGlow.value * 0.28f),
                    Color.Transparent,
                  ),
                ),
              ),
          )
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(0.8.dp)
          .background(style.footerLine),
      )

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(style.footerBg)
          .padding(horizontal = 2.dp, vertical = if (compact) 2.dp else 2.5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = entity.name,
          color = Color(0xFF1E293B),
          fontSize = if (compact) 6.5.sp else 7.2.sp,
          fontWeight = FontWeight.ExtraBold,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          lineHeight = if (compact) 7.2.sp else 8.sp,
        )
        if (statInfo != null) {
          Text(
            text = statInfo.first,
            color = statInfo.second,
            fontSize = if (compact) 5.8.sp else 6.4.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            lineHeight = if (compact) 6.5.sp else 7.sp,
          )
        }
        if (temporaryStatLabel.isNotBlank()) {
          Text(
            text = "TEMP $temporaryStatLabel",
            color = Color(0xFF087E8B),
            fontSize = if (compact) 5.0.sp else 5.6.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            lineHeight = if (compact) 5.6.sp else 6.2.sp,
          )
        }
      }
    }
  }
}

private data class TowerCardStyle(
  val outerBorder: Color,
  val glowCenter: Color,
  val glowEdge: Color,
  val footerBg: Color,
  val footerLine: Color,
  val flagColor: Color,
)
