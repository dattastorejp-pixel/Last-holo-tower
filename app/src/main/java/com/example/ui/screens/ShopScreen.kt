package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.DoubleArrow
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.ItemRarityTier
import com.example.data.TraitModifierCalculator
import com.example.data.db.GameItemEntity
import kotlin.math.ceil
import com.example.data.db.OwnedItem
import com.example.data.db.ItemDrawableRegistry
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
import com.example.ui.ShopUiState
import com.example.ui.components.AngelWingGraphic
import com.example.ui.components.DicePairGraphic
import com.example.ui.components.EmptySlotStarOutline
import com.example.ui.components.GoldCoinGraphic
import com.example.ui.components.GoldPouchBadge
import com.example.ui.components.GoldSparkleStar
import com.example.ui.components.GoldTwistedRope
import com.example.ui.components.SharedTowerColumn
import com.example.ui.components.TowerSceneLayout
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.HoloCyanBright
import com.example.ui.theme.IdolGold
import com.example.ui.theme.StarlightWhite

private val ExpoGoldMid = Color(0xFFE7BD68)
private val ExpoGoldOutline = Color(0xFF7A4D12)
private val ExpoSkyRim = Color(0xFF6DA8DF)
private val ExpoPanelTint = Color(0xFFDFEEFC)

// Source dimensions and normalized shelf landmarks inside img_shop_stage_backdrop.jpg (1344×756, 16:9)
private const val SHOP_BG_ASPECT = 1344f / 756f
private const val SHELF_LEFT_NORM = 0.415f
private const val SHELF_RIGHT_NORM = 0.825f
private const val TOP_SHELF_DECK_Y_NORM = 0.454f
private const val TOP_SHELF_FASCIA_Y_NORM = 0.488f
private const val BOT_SHELF_DECK_Y_NORM = 0.744f
private const val BOT_SHELF_FASCIA_Y_NORM = 0.780f

@Composable
fun ShopScreen(
  uiState: MainMenuUiState,
  viewModel: MainMenuViewModel,
) {
  BackHandler {
    viewModel.exitShopToLobby()
  }

  var isBackpackOpen by rememberSaveable { mutableStateOf(false) }
  BackHandler(enabled = isBackpackOpen) {
    isBackpackOpen = false
  }

  val shop = uiState.shopState

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFFA9D2F0)),
  ) {
    val rootW = maxWidth
    val rootH = maxHeight

    // Compute exact rendered rect of ContentScale.Crop backdrop so offer cards & price pills
    // stay locked onto the painted shelves across 16:9, 19.5:9, 20:9, and tablet aspect ratios
    val screenAspect = if (rootH.value > 0f) rootW / rootH else SHOP_BG_ASPECT
    val renderW: Dp
    val renderH: Dp
    val cropOffsetX: Dp
    val cropOffsetY: Dp
    if (screenAspect > SHOP_BG_ASPECT) {
      renderW = rootW
      renderH = rootW / SHOP_BG_ASPECT
      cropOffsetX = 0.dp
      cropOffsetY = (rootH - renderH) / 2f
    } else {
      renderH = rootH
      renderW = rootH * SHOP_BG_ASPECT
      cropOffsetX = (rootW - renderW) / 2f
      cropOffsetY = 0.dp
    }

    fun mapBgX(nx: Float): Dp = cropOffsetX + renderW * nx
    fun mapBgY(ny: Float): Dp = cropOffsetY + renderH * ny

    // Dedicated Super Expo shop stage artwork shown cleanly (no scrim, no gold divider, no duplicate bunting)
    Image(
      painter = painterResource(id = R.drawable.img_shop_stage_backdrop),
      contentDescription = stringResource(R.string.cd_shop_backdrop),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    val rawShelfLeftX = mapBgX(SHELF_LEFT_NORM)
    val rawShelfRightX = mapBgX(SHELF_RIGHT_NORM)
    val compactRoot = TowerSceneLayout.isCompact(rootH)
    val shelfLeftX = maxOf(rawShelfLeftX, rootW * TowerSceneLayout.LeftTowerWidthFraction + 16.dp)
    val shelfRightX = minOf(rawShelfRightX, rootW - (if (compactRoot) 128.dp else 148.dp))
    val shelfWidth = (shelfRightX - shelfLeftX).coerceAtLeast(180.dp)

    // 4-3-3 three-row Shop Offer layout framed cleanly between Top HUD and Bottom Dock Tray
    val offers = shop.shopOffers
    val row1Offers = offers.take(4)
    val row2Offers = offers.drop(4).take(3)
    val row3Offers = offers.drop(7)
    val offerRows = listOf(
      0 to row1Offers,
      4 to row2Offers,
      7 to row3Offers,
    ).filter { it.second.isNotEmpty() }

    val maxCols = maxOf(row1Offers.size, row2Offers.size, row3Offers.size, 4)
    val cardSpacing = if (maxCols > 4) 6.dp else if (compactRoot) 8.dp else 10.dp
    val cardWidth = ((shelfWidth - cardSpacing * (maxCols - 1) - 8.dp) / maxCols.toFloat()).coerceIn(38.dp, 82.dp)
    val coinPillHeight = if (compactRoot) 17.dp else 19.dp

    val topHudClearance = if (compactRoot) 54.dp else 64.dp
    val dockClearanceFromBottom = if (compactRoot) 58.dp else 66.dp
    val shelfTopY = maxOf(topHudClearance, mapBgY(0.18f))
    val shelfBottomY = (rootH - dockClearanceFromBottom).coerceAtLeast(shelfTopY + 180.dp)
    val rowCount = offerRows.size.coerceAtLeast(1)
    val rowGap = if (compactRoot) 6.dp else 8.dp
    val availablePerRow = ((shelfBottomY - shelfTopY - rowGap * (rowCount - 1)) / rowCount.toFloat())
    val cardHeight = (availablePerRow - coinPillHeight * 0.85f).coerceIn(44.dp, 84.dp)
    val rowSpan = cardHeight + coinPillHeight * 0.85f + rowGap

    offerRows.forEachIndexed { rowIdx, (startIdx, rowOffers) ->
      val deckY = shelfTopY + cardHeight + rowSpan * rowIdx
      val fasciaY = deckY + coinPillHeight * 0.45f
      PaintedShelfOffersRow(
        offers = rowOffers,
        startIndex = startIdx,
        isFrozen = shop.isFrozen,
        compact = compactRoot,
        cardWidth = cardWidth,
        cardHeight = cardHeight,
        cardSpacing = cardSpacing,
        coinPillHeight = coinPillHeight,
        shelfLeftX = shelfLeftX,
        shelfWidth = shelfWidth,
        deckY = deckY,
        fasciaY = fasciaY,
        day = shop.day,
        viewModel = viewModel,
        onInspectOffer = { item -> viewModel.openItemDetail(item) },
        onBuyOffer = { idx -> viewModel.buyShopOffer(idx) },
      )
    }

    // Safe-area foreground chrome (Header + Shared Tower + Top HUD + Right Controls + Bottom Dock Tray)
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        // Keep the entire foreground layer above the independently positioned shop offer cards.
        // A child zIndex on the backpack alone cannot escape this parent's sibling draw order.
        .zIndex(90f)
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
      val rightControlsWidth = if (compact) 114.dp else 132.dp

      // LEFT HEADER: Glossy Back Button & Mode Title
      Row(
        modifier = Modifier
          .align(Alignment.TopStart)
          .width(towerPaneWidth)
          .height(headerHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(if (compact) 36.dp else 42.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { viewModel.exitShopToLobby() }
            .testTag("shop_back_button"),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_btn_ui_back),
            contentDescription = "Back to Pack Selection",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
          )
        }

        Text(
          text = "${shop.mode.title.uppercase()} • ${stringResource(R.string.version_label)}",
          style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = CinzelFontFamily,
            color = StarlightWhite,
            fontSize = if (compact) 12.sp else 14.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp,
            shadow = Shadow(Color(0xD91E3A5F), Offset(0f, 1.5f), 4f),
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      // SHARED TOWER LAYER: exact same size & (x, y) anchor as BattleScreen, framed inside left painted alcove
      SharedTowerColumn(
        towerSlots = shop.towerSlots,
        selectedTowerIndex = shop.selectedTowerIndex,
        towerHp = shop.towerHp,
        maxTowerHp = shop.maxTowerHp,
        towerLevel = shop.level,
        day = shop.day,
        compact = compact,
        onTapTowerSlot = { idx -> viewModel.tapTowerSlot(idx) },
        onTapPerkBadge = { viewModel.openPerkModal() },
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(top = towerTopOffset)
          .width(towerPaneWidth)
          .height(towerHeight),
      )

      // TOP-CENTER HUD PILL (Day/Wins/Hearts) + Tier Odds strip sitting over upper wall panel
      ShopTopHudCluster(
        shop = shop,
        compact = compact,
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(start = rightAreaStart + 6.dp, end = rightControlsWidth + 10.dp),
      )

      // RIGHT CURTAIN RAIL: Hanging Leave Shop sign + Lucky Roll + Reroll/Freeze/Buy XP pills
      Column(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .width(rightControlsWidth)
          .padding(bottom = if (compact) 52.dp else 62.dp)
          .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 8.dp),
      ) {
        LeaveShopHangingSign(
          compact = compact,
          onClick = { viewModel.openBattleFromShop() },
        )

        val luckyText = "${shop.luckyCalloutItem} boosted!"
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (compact) 12.dp else 16.dp),
          contentAlignment = Alignment.TopCenter,
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .shadow(4.dp, RoundedCornerShape(12.dp))
              .clip(RoundedCornerShape(12.dp))
              .background(Brush.verticalGradient(listOf(Color(0xFFFFFBEA), Color(0xFFFDF1B8))))
              .border(1.8.dp, ExpoGoldMid, RoundedCornerShape(12.dp))
              .padding(
                start = 6.dp,
                end = 6.dp,
                top = if (compact) 14.dp else 17.dp,
                bottom = if (compact) 5.dp else 7.dp,
              ),
            contentAlignment = Alignment.Center,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "LUCKY ROLL!",
                style = MaterialTheme.typography.labelLarge.copy(
                  fontFamily = CinzelFontFamily,
                  color = Color(0xFF78350F),
                  fontSize = if (compact) 9.5.sp else 11.sp,
                  fontWeight = FontWeight.ExtraBold,
                ),
                maxLines = 1,
              )
              Spacer(modifier = Modifier.height(1.dp))
              Text(
                text = luckyText,
                style = MaterialTheme.typography.labelSmall.copy(
                  color = Color(0xFF92400E),
                  fontSize = if (compact) 7.5.sp else 8.5.sp,
                  fontWeight = FontWeight.Bold,
                ),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          DicePairGraphic(
            modifier = Modifier
              .offset(y = if (compact) (-14).dp else (-17).dp)
              .size(width = if (compact) 36.dp else 42.dp, height = if (compact) 26.dp else 30.dp)
              .zIndex(2f),
          )
        }

        if (shop.statusBanner != null) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .background(Color(0xE61E3A5F))
              .border(1.dp, ExpoGoldMid.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
              .padding(horizontal = 6.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = shop.statusBanner,
              style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFFFFF8D6),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
              ),
              textAlign = TextAlign.Center,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
        ) {
          ExpoActionPill(
            text = if (shop.isFrozen) "LOCKED" else "REROLL (${shop.rerollCost}G)",
            iconRes = R.drawable.ic_expo_reroll,
            frameRes = R.drawable.img_btn_shop_reroll_frame,
            frameAspectRatio = 386f / 152f,
            contentColor = Color(0xFF5A3407),
            dimmed = shop.isFrozen,
            compact = compact,
            testTag = "shop_reroll_button",
            onClick = { viewModel.rerollShop() },
          )
          ExpoActionPill(
            text = if (shop.isFrozen) "FROZEN" else "FREEZE",
            iconRes = R.drawable.ic_expo_freeze,
            frameRes = R.drawable.img_btn_shop_freeze_frame,
            frameAspectRatio = 379f / 135f,
            contentColor = if (shop.isFrozen) Color(0xFF0C4A6E) else Color(0xFF1E3A5F),
            isActiveFrost = shop.isFrozen,
            compact = compact,
            testTag = "shop_freeze_button",
            onClick = { viewModel.toggleFreezeShop() },
          )
          ExpoActionPill(
            text = "LVL UP (${shop.xpCost}G)",
            iconRes = R.drawable.ic_expo_xp_arrows,
            frameRes = R.drawable.img_btn_shop_xp_frame,
            frameAspectRatio = 386f / 153f,
            contentColor = Color.White,
            useLightTextShadow = true,
            rotateIconUp = true,
            compact = compact,
            testTag = "shop_xp_button",
            onClick = { viewModel.buyShopXp() },
          )
        }
      }

      // Compact dock keeps progression and selling controls visible; inventory lives in the backpack overlay.
      ShopBottomDockTray(
        shop = shop,
        compact = compact,
        onOpenBackpack = { isBackpackOpen = true },
        onSellSelected = { viewModel.sellSelectedItem() },
        modifier = Modifier
          .align(Alignment.BottomStart)
          .fillMaxWidth()
          .padding(start = rightAreaStart, bottom = 2.dp),
      )

      // The floating backpack occupies only the right-hand shop area. The left Siege remains interactive.
      if (isBackpackOpen) {
        ShopBackpackOverlay(
          shop = shop,
          compact = compact,
          onTapBenchSlot = { idx -> viewModel.tapBenchSlot(idx) },
          onApplyConsumable = { idx -> viewModel.applyConsumable(idx, shop.selectedTowerIndex ?: 0, true) },
          onClose = { isBackpackOpen = false },
          modifier = Modifier
            .align(Alignment.CenterStart)
            .padding(
              start = rightAreaStart + 4.dp,
              end = rightControlsWidth + 4.dp,
              top = headerHeight + 8.dp,
              bottom = 56.dp,
            )
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .heightIn(max = 440.dp)
            .zIndex(90f),
        )
      }
    }

    if (shop.showPerkModal) {
      Box(modifier = Modifier.fillMaxSize().zIndex(100f)) {
        com.example.ui.components.TowerPerkModal(
          activePerk = shop.activePerk,
          onPerkRolled = { perk -> viewModel.claimRandomPerk(perk) },
          onDismiss = { viewModel.closePerkModal() },
        )
      }
    }

    // Modal overlay mounted at root BoxWithConstraints with highest zIndex so it always draws over shelf cards
    if (uiState.selectedItemDetail != null || uiState.activePlaceholder != null || uiState.showQuitConfirm) {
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

@Composable
private fun PaintedShelfOffersRow(
  offers: List<GameItemEntity?>,
  startIndex: Int,
  isFrozen: Boolean,
  compact: Boolean,
  cardWidth: Dp,
  cardHeight: Dp,
  cardSpacing: Dp,
  coinPillHeight: Dp,
  shelfLeftX: Dp,
  shelfWidth: Dp,
  deckY: Dp,
  fasciaY: Dp,
  day: Int,
  viewModel: MainMenuViewModel,
  onInspectOffer: (GameItemEntity) -> Unit,
  onBuyOffer: (Int) -> Unit,
) {
  // Cards standing directly on top of the painted white shelf deck (tap to inspect item detail)
  Row(
    modifier = Modifier
      .offset(x = shelfLeftX, y = (deckY - cardHeight).coerceAtLeast(0.dp))
      .width(shelfWidth)
      .height(cardHeight)
      .zIndex(1f),
    horizontalArrangement = Arrangement.spacedBy(cardSpacing, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.Bottom,
  ) {
    offers.forEachIndexed { localIdx, item ->
      val offerIdx = startIndex + localIdx
      Box(
        modifier = Modifier.width(cardWidth),
        contentAlignment = Alignment.BottomCenter,
      ) {
        if (item != null) {
          // Soft contact shadow directly under card to seat it on the painted shelf deck
          Box(
            modifier = Modifier
              .fillMaxWidth(0.88f)
              .height(4.dp)
              .align(Alignment.BottomCenter)
              .offset(y = 2.dp)
              .background(
                Brush.radialGradient(
                  listOf(Color(0x661E3A5F), Color.Transparent),
                ),
              ),
          )
          ExpoShopOfferCard(
            item = item,
            isFrozen = isFrozen,
            compact = compact,
            testTag = "shop_offer_$offerIdx",
            onClick = { onInspectOffer(item) },
            modifier = Modifier
              .fillMaxWidth()
              .height(cardHeight),
          )
        } else {
          Spacer(modifier = Modifier.height(cardHeight))
        }
      }
    }
  }

  // Clickable gold coin price pills centered over the painted shelf fascia (tap to buy)
  Row(
    modifier = Modifier
      .offset(x = shelfLeftX, y = fasciaY - coinPillHeight / 2f)
      .width(shelfWidth)
      .height(coinPillHeight)
      .zIndex(2f),
    horizontalArrangement = Arrangement.spacedBy(cardSpacing, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    offers.forEachIndexed { localIdx, item ->
      val offerIdx = startIndex + localIdx
      Box(
        modifier = Modifier.width(cardWidth),
        contentAlignment = Alignment.Center,
      ) {
        if (item != null) {
          Row(
            modifier = Modifier
              .height(coinPillHeight)
              .shadow(3.dp, RoundedCornerShape(50))
              .clip(RoundedCornerShape(50))
              .background(Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color(0xFFF6D98B))))
              .border(1.2.dp, ExpoGoldOutline, RoundedCornerShape(50))
              .clickable { onBuyOffer(offerIdx) }
              .padding(horizontal = 6.dp)
              .testTag("shop_offer_buy_$offerIdx"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            GoldCoinGraphic(modifier = Modifier.size(if (compact) 11.dp else 13.dp))
            val price = viewModel.getCurrentItemPrice(item, day)
            Text(
              text = "${price}G",
              color = Color(0xFF5A370B),
              fontSize = if (compact) 9.sp else 10.sp,
              fontWeight = FontWeight.ExtraBold,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ShopTopHudCluster(
  shop: ShopUiState,
  compact: Boolean,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 4.dp),
    horizontalAlignment = Alignment.Start,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Image(
        painter = painterResource(id = R.drawable.img_hud_pill_frame),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = Modifier.matchParentSize(),
      )
      Row(
        modifier = Modifier.padding(
          horizontal = if (compact) 22.dp else 28.dp,
          vertical = if (compact) 4.dp else 6.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFED9BB5), RoundedCornerShape(6.dp)),
        ) {
          Box(
            modifier = Modifier
              .background(Brush.horizontalGradient(listOf(Color(0xFFF9A8C4), Color(0xFFF4729A))))
              .padding(horizontal = 6.dp, vertical = 1.dp),
          ) {
            Text(
              text = "Day",
              color = Color.White,
              fontSize = if (compact) 7.sp else 8.sp,
              fontWeight = FontWeight.ExtraBold,
              lineHeight = 9.sp,
            )
          }
          Text(
            text = "${shop.day}",
            color = Color(0xFF1E293B),
            fontSize = if (compact) 11.sp else 12.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
            lineHeight = 13.sp,
          )
        }

        HudStatItem(
          iconRes = R.drawable.ic_expo_trophy,
          label = "Wins:",
          value = if (shop.isEndlessMode) "${shop.wins}★" else "${shop.wins}/${shop.maxWins}",
          compact = compact,
        )
        HudStatItem(
          iconRes = R.drawable.ic_expo_heart,
          label = "Hearts:",
          value = "${shop.hearts}/${shop.maxHearts}",
          compact = compact,
        )
      }
    }

    val legendPct = shop.luckPercent.coerceIn(0, 100)
    val remainingPct = 100 - legendPct
    val epicPct = (remainingPct * 10 / 99).coerceAtMost(remainingPct)
    val rarePct = (remainingPct * 35 / 99).coerceAtMost(remainingPct - epicPct)
    val commonPct = (remainingPct - epicPct - rarePct).coerceAtLeast(0)
    Row(
      modifier = Modifier
        .shadow(2.dp, RoundedCornerShape(50))
        .clip(RoundedCornerShape(50))
        .background(Brush.verticalGradient(listOf(Color(0xF5FFFFFF), Color(0xE8EAF3FF))))
        .border(1.2.dp, ExpoGoldMid, RoundedCornerShape(50))
        .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = if (compact) 2.dp else 3.dp),
      horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("${commonPct}% Common", color = Color(0xFF475569), fontSize = if (compact) 8.sp else 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
      Text("•", color = Color(0xFF94A3B8), fontSize = 8.sp)
      Text("${rarePct}% Rare", color = Color(0xFF0284C7), fontSize = if (compact) 8.sp else 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
      Text("•", color = Color(0xFF94A3B8), fontSize = 8.sp)
      Text("${epicPct}% Epic", color = Color(0xFF9333EA), fontSize = if (compact) 8.sp else 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
      Text("•", color = Color(0xFF94A3B8), fontSize = 8.sp)
      Text("${legendPct}% Legend", color = Color(0xFFC26A0A), fontSize = if (compact) 8.sp else 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
  }
}

@Composable
private fun LeaveShopHangingSign(
  compact: Boolean,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .width(if (compact) 108.dp else 124.dp)
      .aspectRatio(361f / 199f)
      .clickable(onClick = onClick)
      .testTag("leave_shop_button"),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_btn_shop_leave),
      contentDescription = "Leave Shop — Next Day",
      contentScale = ContentScale.Fit,
      modifier = Modifier.fillMaxSize(),
    )
  }
}

@Composable
private fun ShopBottomDockTray(
  shop: ShopUiState,
  compact: Boolean,
  onOpenBackpack: () -> Unit,
  onSellSelected: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedOwned = shop.selectedTowerIndex?.let { shop.towerSlots.getOrNull(it) }
    ?: shop.selectedBenchIndex?.let { shop.benchSlots.getOrNull(it) }
  val selectedItem = selectedOwned?.entity
  val sellModifiers = TraitModifierCalculator.calculate(shop.activeTraits)
  val sellRefund = selectedOwned?.let { ceil(it.purchasePrice * 0.60 * sellModifiers.sellMult).toInt().coerceAtLeast(0) }

  Box(modifier = modifier) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .shadow(5.dp, RoundedCornerShape(13.dp))
        .clip(RoundedCornerShape(13.dp))
        .background(Brush.verticalGradient(listOf(Color(0xF8FFFFFF), Color(0xF0E2EEFC))))
        .border(1.6.dp, ExpoSkyRim, RoundedCornerShape(13.dp))
        .padding(
          start = if (compact) 46.dp else 52.dp,
          end = if (compact) 6.dp else 8.dp,
          top = 3.dp,
          bottom = 3.dp,
        ),
      horizontalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 7.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Level + Luck badge + Glossy purple XP bar
      Column(
        modifier = Modifier.width(if (compact) 94.dp else 108.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "LEVEL ${shop.level}",
            style = MaterialTheme.typography.labelMedium.copy(
              fontFamily = CinzelFontFamily,
              color = Color(0xFF1E293B),
              fontSize = if (compact) 8.5.sp else 9.5.sp,
              fontWeight = FontWeight.ExtraBold,
            ),
            maxLines = 1,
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

        val xpFraction = (shop.xp.toFloat() / shop.maxXp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 13.dp else 15.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF475569))
            .border(1.dp, Color(0xFF94A3B8), RoundedCornerShape(50)),
          contentAlignment = Alignment.CenterStart,
        ) {
          if (xpFraction > 0f) {
            Box(
              modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(xpFraction)
                .clip(RoundedCornerShape(50))
                .background(
                  Brush.verticalGradient(
                    listOf(Color(0xFFD8B4FE), Color(0xFF9333EA), Color(0xFF6B21A8)),
                  ),
                ),
            )
          }
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
              text = "${shop.xp}/${shop.maxXp} XP",
              color = Color.White,
              fontSize = if (compact) 7.5.sp else 8.5.sp,
              fontWeight = FontWeight.ExtraBold,
              style = MaterialTheme.typography.labelSmall.copy(
                shadow = Shadow(Color(0xAA000000), Offset(0f, 1f), 2f),
              ),
              maxLines = 1,
            )
          }
        }
      }

      // Backpack launcher replaces the permanent bench / consumables strip.
      Box(
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .height(if (compact) 38.dp else 44.dp)
          .shadow(3.dp, RoundedCornerShape(11.dp))
          .clip(RoundedCornerShape(11.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFFFFFCF1), Color(0xFFE2EFFB))))
          .border(1.5.dp, ExpoSkyRim, RoundedCornerShape(11.dp))
          .clickable(onClick = onOpenBackpack)
          .testTag("backpack_open_button"),
        contentAlignment = Alignment.Center,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.padding(horizontal = 8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Backpack,
            contentDescription = null,
            tint = Color(0xFF24527A),
            modifier = Modifier.size(if (compact) 22.dp else 26.dp),
          )
          Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
              text = "BACKPACK",
              color = Color(0xFF1E3A5F),
              fontSize = if (compact) 9.sp else 10.sp,
              fontWeight = FontWeight.ExtraBold,
              maxLines = 1,
            )
            Text(
              text = "${shop.benchSlots.count { it != null } + shop.consumableInventory.size} items stored",
              color = Color(0xFF526B82),
              fontSize = if (compact) 7.sp else 8.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }
        }
      }

      // Winged Dynamic Pink SELL button using ornate winged Expo frame (crisp & layered cleanly above dock frame)
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .zIndex(2f)
          .minimumInteractiveComponentSize()
          .height(if (compact) 36.dp else 42.dp)
          .aspectRatio(467f / 184f)
          .graphicsLayer { alpha = if (selectedItem != null) 1f else 0.85f }
          .clickable(enabled = selectedItem != null, onClick = onSellSelected)
          .testTag("shop_sell_button"),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_btn_shop_sell_frame),
          contentDescription = if (sellRefund != null) "Sell for ${sellRefund}G" else "Sell item",
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize(),
        )
        Text(
          text = if (sellRefund != null) "SELL (+${sellRefund}G)" else "SELL",
          style = MaterialTheme.typography.labelLarge.copy(
            fontFamily = CinzelFontFamily,
            color = if (selectedItem != null) Color.White else Color(0xFF7D2445),
            fontSize = if (compact) 8.5.sp else 9.5.sp,
            fontWeight = FontWeight.ExtraBold,
            shadow = if (selectedItem != null) {
              Shadow(Color(0xEE881337), Offset(0f, 1.4f), 3f)
            } else {
              Shadow(Color(0xDDFFFFFF), Offset(0f, 0.8f), 1.5f)
            },
          ),
          maxLines = 1,
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }
    }

    // Overlapping Gold Pouch badge image + "+X Income" pill on the left edge of the tray
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .align(Alignment.CenterStart)
        .offset(x = 2.dp, y = (-6).dp)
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
          .border(1.dp, ExpoGoldMid, RoundedCornerShape(50))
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

@Composable
private fun ShopBackpackOverlay(
  shop: ShopUiState,
  compact: Boolean,
  onTapBenchSlot: (Int) -> Unit,
  onApplyConsumable: (Int) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .shadow(14.dp, RoundedCornerShape(16.dp))
      .clip(RoundedCornerShape(16.dp))
      .background(Brush.verticalGradient(listOf(Color(0xF7FFFFFF), Color(0xF0DCEBFA))))
      .border(2.dp, ExpoSkyRim, RoundedCornerShape(16.dp))
      .padding(if (compact) 9.dp else 12.dp)
      .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(if (compact) 7.dp else 9.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
          text = "BACKPACK",
          color = Color(0xFF1E3A5F),
          fontSize = if (compact) 13.sp else 15.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 0.8.sp,
        )
        Text(
          text = "Select a stored item, then tap a Siege slot to move it.",
          color = Color(0xFF526B82),
          fontSize = if (compact) 7.sp else 8.sp,
          fontWeight = FontWeight.SemiBold,
          maxLines = 2,
        )
      }
      Box(
        modifier = Modifier
          .size(if (compact) 30.dp else 34.dp)
          .clip(RoundedCornerShape(9.dp))
          .background(Color(0xFFE3EEF8))
          .border(1.dp, ExpoSkyRim, RoundedCornerShape(9.dp))
          .clickable(onClick = onClose)
          .testTag("backpack_close_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text("×", color = Color(0xFF1E3A5F), fontSize = 22.sp, fontWeight = FontWeight.Bold)
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = "STORAGE • ${shop.benchSlots.count { it != null }}/${shop.benchSlots.size}",
        color = Color(0xFF315B80),
        fontSize = if (compact) 8.sp else 9.sp,
        fontWeight = FontWeight.ExtraBold,
      )
      if (shop.selectedTowerIndex != null) {
        Text(
          text = "Choose a slot to store / swap",
          color = Color(0xFF087E8B),
          fontSize = if (compact) 7.sp else 8.sp,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    shop.benchSlots.chunked(3).forEachIndexed { rowIndex, rowSlots ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        rowSlots.forEachIndexed { columnIndex, owned ->
          val slotIndex = rowIndex * 3 + columnIndex
          val selected = shop.selectedBenchIndex == slotIndex
          Box(
            modifier = Modifier
              .weight(1f)
              .height(if (compact) 66.dp else 78.dp)
              .clip(RoundedCornerShape(9.dp))
              .background(if (selected) Color(0xFFDFF4FF) else Color(0xFFEAF2FA))
              .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) HoloCyanBright else Color(0xFF9DBBD5),
                shape = RoundedCornerShape(9.dp),
              )
              .clickable { onTapBenchSlot(slotIndex) }
              .testTag("backpack_slot_$slotIndex"),
            contentAlignment = Alignment.Center,
          ) {
            if (owned != null) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(3.dp),
              ) {
                Image(
                  painter = painterResource(id = ItemDrawableRegistry.resIdFor(owned.entity.drawableKey)),
                  contentDescription = owned.entity.name,
                  contentScale = ContentScale.Fit,
                  modifier = Modifier.size(if (compact) 34.dp else 42.dp),
                )
                Text(
                  text = owned.entity.name,
                  color = Color(0xFF1E293B),
                  fontSize = if (compact) 6.5.sp else 7.5.sp,
                  fontWeight = FontWeight.Bold,
                  textAlign = TextAlign.Center,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            } else {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("+", color = Color(0xFF7C9AB4), fontSize = 21.sp, fontWeight = FontWeight.Light)
                Text("EMPTY", color = Color(0xFF7891A8), fontSize = 7.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "CONSUMABLES",
        color = Color(0xFF315B80),
        fontSize = if (compact) 8.sp else 9.sp,
        fontWeight = FontWeight.ExtraBold,
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = "${shop.consumableInventory.size}",
        color = Color(0xFF526B82),
        fontSize = if (compact) 7.sp else 8.sp,
      )
    }

    if (shop.consumableInventory.isEmpty()) {
      Text(
        text = "No consumables stored.",
        color = Color(0xFF7891A8),
        fontSize = if (compact) 8.sp else 9.sp,
      )
    } else {
      shop.consumableInventory.forEachIndexed { index, owned ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color(0xFFF6D98B))))
            .border(1.dp, ExpoGoldMid, RoundedCornerShape(8.dp))
            .clickable { onApplyConsumable(index) }
            .padding(horizontal = 7.dp, vertical = if (compact) 4.dp else 6.dp)
            .testTag("backpack_consumable_$index"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
          Image(
            painter = painterResource(id = ItemDrawableRegistry.resIdFor(owned.entity.drawableKey)),
            contentDescription = owned.entity.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(if (compact) 24.dp else 28.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = owned.entity.name,
              color = Color(0xFF4B2804),
              fontSize = if (compact) 7.5.sp else 8.5.sp,
              fontWeight = FontWeight.ExtraBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Tap to apply to a Siege item",
              color = Color(0xFF78350F),
              fontSize = if (compact) 6.5.sp else 7.5.sp,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HudStatItem(
  @androidx.annotation.DrawableRes iconRes: Int,
  label: String,
  value: String,
  compact: Boolean,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Image(
      painter = painterResource(id = iconRes),
      contentDescription = null,
      contentScale = ContentScale.Fit,
      modifier = Modifier.size(if (compact) 19.dp else 22.dp),
    )
    Column {
      Text(
        text = label,
        color = Color(0xFF64748B),
        fontSize = if (compact) 7.5.sp else 8.5.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 9.sp,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = CinzelFontFamily,
          color = Color(0xFF1E293B),
          fontSize = if (compact) 11.sp else 12.sp,
          fontWeight = FontWeight.ExtraBold,
        ),
        lineHeight = 13.sp,
      )
    }
  }
}

@Composable
private fun ExpoShopOfferCard(
  item: GameItemEntity,
  isFrozen: Boolean,
  compact: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val (topBg, botBg, rimColor, ribbonColor, showStar) = when (item.rarityTier) {
    ItemRarityTier.THREE_CRIMSON, ItemRarityTier.LEGENDARY -> OfferStyle(
      Color(0xFFFFF0F4), Color(0xFFF9A8BC), Color(0xFFCF5673), Color(0xFFE11D48), true,
    )
    ItemRarityTier.TWO_PURPLE, ItemRarityTier.EPIC -> OfferStyle(
      Color(0xFFF7F1FF), Color(0xFFD2AEF8), Color(0xFF9355D4), Color(0xFF7E22CE), true,
    )
    ItemRarityTier.ONE_GOLD, ItemRarityTier.UNCOMMON -> OfferStyle(
      Color(0xFFFFFBE6), Color(0xFFFCE08D), Color(0xFFD29A2A), Color(0xFFD97706), true,
    )
    ItemRarityTier.RARE -> OfferStyle(
      Color(0xFFEAF5FF), Color(0xFF9CCCF1), Color(0xFF438EC8), Color(0xFF2563EB), true,
    )
    ItemRarityTier.ONE_SILVER, ItemRarityTier.COMMON -> OfferStyle(
      Color(0xFFFAFDFF), Color(0xFFD8E6F4), Color(0xFF7F9EB9), Color(0xFFEA580C), false,
    )
  }

  Box(modifier = modifier) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .minimumInteractiveComponentSize()
        .shadow(4.dp, RoundedCornerShape(9.dp))
        .clip(RoundedCornerShape(9.dp))
        .background(Brush.verticalGradient(listOf(topBg, botBg)))
        .border(
          width = if (isFrozen) 2.2.dp else 1.6.dp,
          color = if (isFrozen) HoloCyanBright else rimColor,
          shape = RoundedCornerShape(9.dp),
        )
        .clickable(onClick = onClick)
        .testTag(testTag),
    ) {
      Canvas(modifier = Modifier.size(if (compact) 18.dp else 22.dp).align(Alignment.TopStart)) {
        val ribbon = Path().apply {
          moveTo(0f, 0f)
          lineTo(size.width, 0f)
          lineTo(0f, size.height)
          close()
        }
        drawPath(ribbon, ribbonColor)
        drawPath(ribbon, Color.White.copy(alpha = 0.65f), style = Stroke(width = 0.8.dp.toPx()))
      }

      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(2.dp)
          .border(0.8.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(7.dp)),
      )

      if (isFrozen) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.linearGradient(
                listOf(Color(0x45CFFAFE), Color.Transparent, Color(0x35BAE6FD)),
              ),
            ),
        )
      }

      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 3.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Spacer(modifier = Modifier.height(2.dp))

        Image(
          painter = painterResource(id = ItemDrawableRegistry.resIdFor(item.drawableKey)),
          contentDescription = item.name,
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .weight(1f)
            .aspectRatio(1f)
            .padding(2.dp),
        )

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = 0.84f))
            .padding(horizontal = 2.dp, vertical = 1.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = item.name,
            color = Color(0xFF1E293B),
            fontSize = if (compact) 7.sp else 8.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    if (showStar) {
      GoldSparkleStar(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .offset(y = (-6).dp)
          .size(if (compact) 11.dp else 13.dp)
          .zIndex(3f),
      )
    }

    if (isFrozen) {
      Image(
        painter = painterResource(id = R.drawable.ic_expo_freeze),
        contentDescription = "Frozen",
        contentScale = ContentScale.Fit,
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(top = 2.dp, end = 2.dp)
          .size(14.dp)
          .zIndex(3f),
      )
    }
  }
}

@Composable
private fun ExpoActionPill(
  text: String,
  @androidx.annotation.DrawableRes iconRes: Int,
  @androidx.annotation.DrawableRes frameRes: Int,
  frameAspectRatio: Float,
  contentColor: Color,
  compact: Boolean,
  testTag: String,
  onClick: () -> Unit,
  rotateIconUp: Boolean = false,
  isActiveFrost: Boolean = false,
  dimmed: Boolean = false,
  useLightTextShadow: Boolean = false,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .minimumInteractiveComponentSize()
      .aspectRatio(frameAspectRatio)
      .graphicsLayer {
        alpha = if (dimmed) 0.52f else 1f
        if (isActiveFrost) {
          scaleX = 1.03f
          scaleY = 1.03f
        }
      }
      .clickable(onClick = onClick)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(id = frameRes),
      contentDescription = null,
      contentScale = ContentScale.Fit,
      modifier = Modifier.fillMaxSize(),
    )

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      modifier = Modifier.padding(horizontal = 14.dp),
    ) {
      Image(
        painter = painterResource(id = iconRes),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier
          .size(if (compact) 15.dp else 17.dp)
          .graphicsLayer {
            if (rotateIconUp) rotationZ = -90f
          },
      )
      Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = CinzelFontFamily,
          color = contentColor,
          fontSize = if (compact) 8.6.sp else 9.6.sp,
          fontWeight = FontWeight.ExtraBold,
          shadow = if (useLightTextShadow) {
            Shadow(Color(0xEE881337), Offset(0f, 1.4f), 3f)
          } else {
            Shadow(Color(0xDDFFFFFF), Offset(0f, 0.9f), 1.5f)
          },
        ),
        maxLines = 1,
      )
    }
  }
}

private data class OfferStyle(
  val topBg: Color,
  val botBg: Color,
  val rimColor: Color,
  val ribbonColor: Color,
  val showStar: Boolean,
)
