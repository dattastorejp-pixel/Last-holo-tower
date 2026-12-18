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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DoubleArrow
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.GameItemEntity
import com.example.data.db.ItemDrawableRegistry
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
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
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.StageWoodDark
import com.example.ui.theme.StageWoodLight
import com.example.ui.theme.StageWoodMid
import com.example.ui.theme.StageWoodPlank
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightWhite

@Composable
fun ShopScreen(
  uiState: MainMenuUiState,
  viewModel: MainMenuViewModel,
) {
  BackHandler {
    viewModel.exitShopToLobby()
  }

  val shop = uiState.shopState

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF1A1412)),
  ) {
    // Cozy shop atmosphere backdrop
    Image(
      painter = painterResource(id = R.drawable.img_holo_tower_backdrop_1797588608949),
      contentDescription = stringResource(R.string.cd_backdrop),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    // Warm dark timber shop interior overlay
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color(0xD91A161A),
              Color(0xCC241C19),
              Color(0xE6141115),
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
        // LEFT COLUMN: Mode/Level header + Perk/Day strip + 3x3 Tower + Parapet & HP Bar
        LeftThreeByThreeTowerColumn(
          shop = shop,
          compact = compact,
          onBackToLobby = { viewModel.exitShopToLobby() },
          onTapTowerSlot = { idx -> viewModel.tapTowerSlot(idx) },
          onTapPerkBadge = {
            viewModel.openPlaceholder(
              title = "Tower Perk",
              category = "Placeholder",
              description = "Selected Perk slot effect is a placeholder in this build.",
            )
          },
          modifier = Modifier
            .weight(0.35f)
            .fillMaxHeight(),
        )

        // RIGHT COLUMN: Top HUD Bar + Leave Shop + 2 Shop Shelves + Lucky Roll & Controls + Bottom Tray
        RightShopAreaColumn(
          shop = shop,
          compact = compact,
          onBuyOffer = { idx -> viewModel.buyShopOffer(idx) },
          onReroll = { viewModel.rerollShop() },
          onToggleFreeze = { viewModel.toggleFreezeShop() },
          onBuyXp = { viewModel.buyShopXp() },
          onLeaveShopNextDay = { viewModel.openBattleFromShop() },
          onTapBenchSlot = { idx -> viewModel.tapBenchSlot(idx) },
          onSellSelected = { viewModel.sellSelectedItem() },
          modifier = Modifier
            .weight(0.65f)
            .fillMaxHeight(),
        )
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
private fun LeftThreeByThreeTowerColumn(
  shop: ShopUiState,
  compact: Boolean,
  onBackToLobby: () -> Unit,
  onTapTowerSlot: (Int) -> Unit,
  onTapPerkBadge: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    // Top-left Mode / Version / Back + Level
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(36.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(StageWoodDark)
            .border(1.dp, IdolGold.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
            .clickable(onClick = onBackToLobby)
            .testTag("shop_back_button"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back to Pack Selection",
            tint = StarlightWhite,
            modifier = Modifier.size(18.dp),
          )
        }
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

    // Middle: Side Perk/Day badges + 3x3 Wooden Tower Grid
    Row(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Side Perk & Day column
      Column(
        modifier = Modifier.width(38.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onTapPerkBadge),
        ) {
          Text("Perk", style = MaterialTheme.typography.labelSmall.copy(color = StarlightWhite, fontSize = 9.sp))
          Spacer(modifier = Modifier.height(2.dp))
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(Color(0xFF1F273B))
              .border(1.2.dp, HoloCyan, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = "Perk", tint = HoloCyanBright, modifier = Modifier.size(16.dp))
          }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("Day ${shop.day}", style = MaterialTheme.typography.labelSmall.copy(color = IdolGold, fontSize = 9.sp))
          Spacer(modifier = Modifier.height(2.dp))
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
      }

      // 3x3 Tower Frame + Base Parapet + HP Bar
      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      ) {
        TimberRivetFrame(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .testTag("tower_3x3_grid"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .background(Color(0xCC221B17))
              .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            for (row in 0 until 3) {
              Row(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                for (col in 0 until 3) {
                  val slotIdx = row * 3 + col
                  val item = shop.towerSlots.getOrNull(slotIdx)
                  val isSelected = shop.selectedTowerIndex == slotIdx
                  TowerGridSlot(
                    item = item,
                    selected = isSelected,
                    compact = compact,
                    testTag = "tower_slot_${row}_$col",
                    onClick = { onTapTowerSlot(slotIdx) },
                    modifier = Modifier
                      .weight(1f)
                      .fillMaxHeight(),
                  )
                }
              }
            }
          }
        }

        // Wooden tower base planks
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .background(
              Brush.verticalGradient(listOf(StageWoodPlank, StageWoodMid, StageWoodDark)),
              shape = RoundedCornerShape(bottomStart = 2.dp, bottomEnd = 2.dp),
            )
            .border(1.dp, StageWoodDark),
        )

        Spacer(modifier = Modifier.height(3.dp))

        // Tower HP bar inside timber-and-rivet frame
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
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
                Brush.horizontalGradient(listOf(Color(0xFF4ADE80), Color(0xFF5EEAD4))),
              ),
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
private fun TowerGridSlot(
  item: GameItemEntity?,
  selected: Boolean,
  compact: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderColor = when {
    selected -> HoloCyanBright
    item != null -> item.rarityTier.color.copy(alpha = 0.85f)
    else -> Color(0xFF4D3E35)
  }

  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(5.dp))
      .background(if (selected) Color(0xFF28354D) else Color(0xFF1A1615))
      .border(width = if (selected) 2.dp else 1.2.dp, color = borderColor, shape = RoundedCornerShape(5.dp))
      .clickable(onClick = onClick)
      .padding(3.dp)
      .testTag(testTag),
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
            .padding(horizontal = 5.dp, vertical = 1.dp),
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

@Composable
private fun RightShopAreaColumn(
  shop: ShopUiState,
  compact: Boolean,
  onBuyOffer: (Int) -> Unit,
  onReroll: () -> Unit,
  onToggleFreeze: () -> Unit,
  onBuyXp: () -> Unit,
  onLeaveShopNextDay: () -> Unit,
  onTapBenchSlot: (Int) -> Unit,
  onSellSelected: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Top Row: Stats Strip + Shop Tier Odds + Leave Shop hanging sign
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Day / Wins / Hearts wooden box
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xE6261E1B))
            .border(1.5.dp, StageWoodLight, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          HudStatItem(icon = Icons.Filled.WbSunny, tint = IdolGold, text = "${shop.day}")
          HudStatItem(icon = Icons.Filled.EmojiEvents, tint = IdolGoldHighlight, text = "${shop.wins}/${shop.maxWins}")
          HudStatItem(icon = Icons.Filled.Favorite, tint = IdolCrimson, text = "${shop.hearts}/${shop.maxHearts}")
        }

        // Tier Odds pill
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xD91A1619))
            .border(1.dp, Color(0xFF475569), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text("54%", color = StarlightMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
          Text("35%", color = HoloCyanBright, fontSize = 10.sp, fontWeight = FontWeight.Bold)
          Text("10%", color = Color(0xFFC084FC), fontSize = 10.sp, fontWeight = FontWeight.Bold)
          Text("1%", color = IdolGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
      }

      // Hanging "Leave Shop" Wooden Sign
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clickable(onClick = onLeaveShopNextDay)
          .testTag("leave_shop_button"),
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Brush.verticalGradient(listOf(StageWoodPlank, StageWoodMid, StageWoodDark)))
            .border(2.dp, IdolGold.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Leave\nShop",
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = CinzelFontFamily,
              color = IdolGoldHighlight,
              fontSize = 13.sp,
              lineHeight = 14.sp,
              shadow = Shadow(Color.Black, Offset(0f, 1.5f), 3f),
            ),
            textAlign = TextAlign.Center,
          )
        }
      }
    }

    // Center: Two Wooden Shelves (4 items top, 3 items bottom) + Right Lucky Roll & Shop Controls
    Row(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Shelves Column
      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceEvenly,
      ) {
        ShopShelfRow(
          offers = shop.shopOffers.take(4),
          startIndex = 0,
          isFrozen = shop.isFrozen,
          compact = compact,
          onBuyOffer = onBuyOffer,
        )
        ShopShelfRow(
          offers = shop.shopOffers.drop(4).take(3),
          startIndex = 4,
          isFrozen = shop.isFrozen,
          compact = compact,
          onBuyOffer = onBuyOffer,
        )
      }

      // Right Notice + Reroll / Freeze / XP column
      Column(
        modifier = Modifier
          .width(if (compact) 118.dp else 138.dp)
          .fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xB3141824))
            .border(1.dp, HoloCyan.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .padding(8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "Lucky Roll!",
            style = MaterialTheme.typography.labelLarge.copy(color = HoloCyanBright, fontSize = 12.sp),
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Shop contains\n${shop.luckyCalloutItem}",
            style = MaterialTheme.typography.labelSmall.copy(color = StarlightWhite, fontSize = 10.sp),
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
          )
        }

        if (shop.statusBanner != null) {
          Text(
            text = shop.statusBanner,
            style = MaterialTheme.typography.labelSmall.copy(color = IdolGoldHighlight, fontSize = 9.sp),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.Top,
        ) {
          ShopActionSquare(
            icon = Icons.Filled.Refresh,
            tint = StarlightWhite,
            cost = shop.rerollCost,
            highlighted = false,
            testTag = "shop_reroll_button",
            onClick = onReroll,
          )
          ShopActionSquare(
            icon = Icons.Filled.AcUnit,
            tint = if (shop.isFrozen) HoloCyanBright else StarlightMuted,
            cost = null,
            highlighted = shop.isFrozen,
            testTag = "shop_freeze_button",
            onClick = onToggleFreeze,
          )
          ShopActionSquare(
            icon = Icons.Filled.DoubleArrow,
            tint = SakuraPink,
            cost = shop.xpCost,
            highlighted = false,
            testTag = "shop_xp_button",
            onClick = onBuyXp,
          )
        }
      }
    }

    // Bottom Bar: Gold/Income + Level/XP + 6-slot Bench Tray + Sell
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
          modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text("${shop.xp}/${shop.maxXp} • Luck ${shop.luckPercent}%", style = MaterialTheme.typography.labelSmall.copy(color = StarlightMuted, fontSize = 9.sp))
      }

      // 6-slot Bench Tray + Sell button
      Row(
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(6.dp))
          .background(Color(0xE62A201B))
          .border(2.dp, StageWoodLight, RoundedCornerShape(6.dp))
          .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        shop.benchSlots.forEachIndexed { idx, item ->
          val isSelected = shop.selectedBenchIndex == idx
          Box(
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .height(42.dp)
              .clip(RoundedCornerShape(5.dp))
              .background(if (isSelected) Color(0xFF28354D) else Color(0xFF1A1615))
              .border(
                width = if (isSelected) 1.8.dp else 1.dp,
                color = if (isSelected) HoloCyanBright else Color(0xFF4D3E35),
                shape = RoundedCornerShape(5.dp),
              )
              .clickable { onTapBenchSlot(idx) }
              .testTag("bench_slot_$idx"),
            contentAlignment = Alignment.Center,
          ) {
            if (item != null) {
              Image(
                painter = painterResource(id = ItemDrawableRegistry.resIdFor(item.drawableKey)),
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().padding(2.dp).clip(RoundedCornerShape(4.dp)),
              )
            }
          }
        }

        val hasSelection = shop.selectedTowerIndex != null || shop.selectedBenchIndex != null
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(6.dp))
            .background(if (hasSelection) IdolCrimson else Color(0xFF2A2422))
            .border(1.dp, if (hasSelection) IdolGold else StageWoodDark, RoundedCornerShape(6.dp))
            .clickable(enabled = hasSelection, onClick = onSellSelected)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag("shop_sell_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Sell",
            style = MaterialTheme.typography.labelLarge.copy(
              color = if (hasSelection) StarlightWhite else StarlightMuted,
              fontSize = 11.sp,
            ),
          )
        }
      }
    }
  }
}

@Composable
private fun HudStatItem(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
  text: String,
) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.titleMedium.copy(
        fontFamily = CinzelFontFamily,
        color = StarlightWhite,
        fontSize = 14.sp,
      ),
    )
  }
}

@Composable
private fun ShopShelfRow(
  offers: List<GameItemEntity?>,
  startIndex: Int,
  isFrozen: Boolean,
  compact: Boolean,
  onBuyOffer: (Int) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
      verticalAlignment = Alignment.Bottom,
    ) {
      offers.forEachIndexed { localIdx, item ->
        val offerIdx = startIndex + localIdx
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.width(if (compact) 68.dp else 78.dp),
        ) {
          if (item != null) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xD91A1619))
                .border(0.8.dp, item.rarityTier.color.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp),
            ) {
              Text(
                text = item.tags,
                color = StarlightWhite,
                fontSize = 8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Box(
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(if (compact) 52.dp else 60.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(
                  width = if (isFrozen) 2.dp else 1.5.dp,
                  color = if (isFrozen) HoloCyanBright else item.rarityTier.color,
                  shape = RoundedCornerShape(8.dp),
                )
                .clickable { onBuyOffer(offerIdx) }
                .testTag("shop_offer_$offerIdx"),
            ) {
              Image(
                painter = painterResource(id = ItemDrawableRegistry.resIdFor(item.drawableKey)),
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            }
          } else {
            Spacer(modifier = Modifier.height(if (compact) 68.dp else 76.dp))
          }
        }
      }
    }

    // Wooden Shelf Plank
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(7.dp)
        .shadow(4.dp)
        .background(Brush.verticalGradient(listOf(StageWoodPlank, StageWoodMid, StageWoodDark))),
    )

    // Price Row below Shelf
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 2.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
    ) {
      offers.forEach { item ->
        Box(
          modifier = Modifier.width(if (compact) 68.dp else 78.dp),
          contentAlignment = Alignment.Center,
        ) {
          if (item != null) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(12.dp)
                  .clip(CircleShape)
                  .background(IdolGold),
              )
              Text(
                text = "${item.cost}",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = CinzelFontFamily,
                  color = StarlightWhite,
                  fontSize = 13.sp,
                ),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ShopActionSquare(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
  cost: Int?,
  highlighted: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Box(
      modifier = Modifier
        .size(36.dp)
        .clip(RoundedCornerShape(6.dp))
        .background(if (highlighted) Color(0xFF1A3A5C) else Color(0xFF2B2220))
        .border(
          width = if (highlighted) 1.8.dp else 1.2.dp,
          color = if (highlighted) HoloCyanBright else StageWoodLight,
          shape = RoundedCornerShape(6.dp),
        ),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier
          .size(18.dp)
          .graphicsLayer {
            if (icon == Icons.Filled.DoubleArrow) rotationZ = -90f
          },
      )
    }
    if (cost != null) {
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = "${cost}G",
        style = MaterialTheme.typography.labelSmall.copy(color = IdolGold, fontSize = 10.sp),
      )
    }
  }
}
