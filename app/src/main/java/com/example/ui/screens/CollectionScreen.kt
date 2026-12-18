package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.CollectionTab
import com.example.data.HoloPack
import com.example.data.HoloPackCatalog
import com.example.data.ItemRarityTier
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
import com.example.ui.components.StagePlankButton
import com.example.ui.components.StarlightAtmosphereLayer
import com.example.ui.components.TimberRivetFrame
import com.example.ui.components.TimberScrollbarDivider
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloCyanBright
import com.example.ui.theme.HoloMidnight
import com.example.ui.theme.IdolGold
import com.example.ui.theme.IdolGoldHighlight
import com.example.ui.theme.StageWoodDark
import com.example.ui.theme.StageWoodLight
import com.example.ui.theme.StageWoodMid
import com.example.ui.theme.StageWoodPlank
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightWhite

@Composable
fun CollectionScreen(
  uiState: MainMenuUiState,
  viewModel: MainMenuViewModel,
) {
  BackHandler {
    viewModel.closeCollection()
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

    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xC8141926)),
    )

    StarlightAtmosphereLayer(enabled = uiState.particlesEnabled)

    Row(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Left Sidebar: Star Rarity Filter + Items/Perks/Towers/Titles tabs + BACK
      Column(
        modifier = Modifier
          .width(106.dp)
          .fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        StarRarityFilterPanel(
          selectedTier = uiState.selectedStarFilter,
          onToggleTier = { viewModel.toggleStarFilter(it) },
        )

        Column(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          CollectionTab.entries.forEach { tab ->
            CollectionTabButton(
              tab = tab,
              selected = uiState.collectionTab == tab,
              onClick = { viewModel.selectCollectionTab(tab) },
            )
          }
        }

        StagePlankButton(
          label = "BACK",
          icon = null,
          iconTint = StarlightWhite,
          testTag = "collection_back_button",
          onClick = { viewModel.closeCollection() },
          modifier = Modifier.fillMaxWidth(),
        )
      }

      // Main Right Framed Panel
      TimberRivetFrame(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      ) {
        when (uiState.collectionTab) {
          CollectionTab.ITEMS -> ItemsCollectionContent(
            selectedStarFilter = uiState.selectedStarFilter,
            onTapItemSlot = { pack, slotIdx, tier ->
              viewModel.openPlaceholder(
                title = "${pack.name} Item #${slotIdx + 1}",
                category = "${tier.stars}-Star Placeholder",
                description = "Collectible ${pack.name} item details and stats are placeholders in this build.",
              )
            },
          )

          CollectionTab.PERKS,
          CollectionTab.TOWERS,
          CollectionTab.TITLES,
          -> PlaceholderCollectionTabContent(tab = uiState.collectionTab)
        }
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

@Composable
private fun StarRarityFilterPanel(
  selectedTier: ItemRarityTier?,
  onToggleTier: (ItemRarityTier) -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(6.dp))
      .background(Color(0xD91A1F2B))
      .border(1.5.dp, Color(0xFF475569), RoundedCornerShape(6.dp))
      .padding(vertical = 4.dp, horizontal = 4.dp),
    verticalArrangement = Arrangement.spacedBy(2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    ItemRarityTier.entries.forEach { tier ->
      val isSelected = selectedTier == tier
      val hasFilter = selectedTier != null
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(4.dp))
          .background(
            if (isSelected) tier.color.copy(alpha = 0.22f) else Color.Transparent,
          )
          .border(
            width = if (isSelected) 1.dp else 0.dp,
            color = if (isSelected) tier.color else Color.Transparent,
            shape = RoundedCornerShape(4.dp),
          )
          .clickable { onToggleTier(tier) }
          .padding(vertical = 4.dp)
          .testTag("star_filter_${tier.name.lowercase()}"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = tier.label,
          color = if (!hasFilter || isSelected) tier.color else tier.color.copy(alpha = 0.35f),
          fontSize = 13.sp,
          letterSpacing = 1.sp,
        )
      }
    }
  }
}

@Composable
private fun CollectionTabButton(
  tab: CollectionTab,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .minimumInteractiveComponentSize()
      .height(48.dp)
      .clip(RoundedCornerShape(6.dp))
      .background(
        brush = Brush.verticalGradient(
          if (selected) {
            listOf(StageWoodPlank, StageWoodLight, StageWoodMid)
          } else {
            listOf(StageWoodMid.copy(alpha = 0.85f), StageWoodDark)
          },
        ),
      )
      .border(
        width = if (selected) 2.dp else 1.2.dp,
        color = if (selected) IdolGoldHighlight else StageWoodDark,
        shape = RoundedCornerShape(6.dp),
      )
      .clickable(onClick = onClick)
      .testTag("collection_tab_${tab.name.lowercase()}"),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = tab.title,
      style = MaterialTheme.typography.titleMedium.copy(
        fontFamily = CinzelFontFamily,
        fontSize = 14.sp,
        color = if (selected) StarlightWhite else StarlightMuted,
        shadow = Shadow(Color.Black, Offset(0f, 1.5f), 3f),
      ),
      maxLines = 1,
    )
  }
}

@Composable
private fun ItemsCollectionContent(
  selectedStarFilter: ItemRarityTier?,
  onTapItemSlot: (HoloPack, Int, ItemRarityTier) -> Unit,
) {
  val scrollState = rememberScrollState()
  val slotTiers = listOf(
    ItemRarityTier.ONE_SILVER,
    ItemRarityTier.ONE_SILVER,
    ItemRarityTier.ONE_GOLD,
    ItemRarityTier.ONE_GOLD,
    ItemRarityTier.TWO_PURPLE,
    ItemRarityTier.TWO_PURPLE,
    ItemRarityTier.TWO_PURPLE,
    ItemRarityTier.THREE_CRIMSON,
    ItemRarityTier.THREE_CRIMSON,
  )

  Row(modifier = Modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .verticalScroll(scrollState)
        .padding(horizontal = 8.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      HoloPackCatalog.packs.forEachIndexed { packIdx, pack ->
        PackCollectionRow(
          pack = pack,
          packIndex = packIdx,
          slotTiers = slotTiers,
          selectedStarFilter = selectedStarFilter,
          onTapItemSlot = onTapItemSlot,
        )
      }
    }

    TimberScrollbarDivider(scrollState = scrollState)
  }
}

@Composable
private fun PackCollectionRow(
  pack: HoloPack,
  packIndex: Int,
  slotTiers: List<ItemRarityTier>,
  selectedStarFilter: ItemRarityTier?,
  onTapItemSlot: (HoloPack, Int, ItemRarityTier) -> Unit,
) {
  val visibleIndices = slotTiers.indices.filter { idx ->
    selectedStarFilter == null || slotTiers[idx] == selectedStarFilter
  }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(6.dp))
      .background(Color(0x8810141F))
      .border(1.dp, Color(0xFF2D364A), RoundedCornerShape(6.dp))
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Left Pack Plaque Badge matching Pack Selection screen style
    Box(
      modifier = Modifier
        .width(114.dp)
        .height(44.dp)
        .clip(RoundedCornerShape(5.dp))
        .background(
          Brush.verticalGradient(
            listOf(pack.accentColor.copy(alpha = 0.28f), Color(0xFF161B29)),
          ),
        )
        .border(1.5.dp, pack.accentColor, RoundedCornerShape(5.dp))
        .padding(3.dp),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .border(0.8.dp, IdolGoldHighlight.copy(alpha = 0.45f), RoundedCornerShape(3.dp))
          .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = pack.name,
          style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = CinzelFontFamily,
            fontSize = if (pack.name.length > 10) 10.sp else 12.sp,
            color = StarlightWhite,
            shadow = Shadow(Color.Black, Offset(0f, 1.5f), 3f),
          ),
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    // Horizontal row of 9 rarity-tiered placeholder item slots
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      visibleIndices.forEach { slotIdx ->
        val tier = slotTiers[slotIdx]
        PlaceholderItemSlot(
          pack = pack,
          slotIndex = slotIdx,
          packIndex = packIndex,
          tier = tier,
          onClick = { onTapItemSlot(pack, slotIdx, tier) },
          modifier = Modifier.weight(1f, fill = false),
        )
      }
    }
  }
}

@Composable
private fun PlaceholderItemSlot(
  pack: HoloPack,
  slotIndex: Int,
  packIndex: Int,
  tier: ItemRarityTier,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val icons = listOf(
    Icons.Filled.AutoAwesome,
    Icons.Filled.MenuBook,
    Icons.Filled.MusicNote,
    Icons.Filled.Shield,
    Icons.Filled.Diamond,
    Icons.Filled.Bolt,
    Icons.Filled.Star,
    Icons.Filled.Favorite,
    Icons.Filled.EmojiEvents,
  )
  val icon = icons[(packIndex + slotIndex) % icons.size]

  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .size(48.dp)
      .clip(RoundedCornerShape(8.dp))
      .background(
        Brush.verticalGradient(
          listOf(tier.color.copy(alpha = 0.16f), Color(0xFF141824)),
        ),
      )
      .border(1.2.dp, tier.color.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
      .clickable(onClick = onClick)
      .testTag("collection_item_${pack.id}_$slotIndex"),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = "${pack.name} placeholder item",
      tint = tier.color,
      modifier = Modifier.size(22.dp),
    )
    Text(
      text = tier.label,
      color = tier.color,
      fontSize = 7.sp,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 2.dp),
    )
  }
}

@Composable
private fun PlaceholderCollectionTabContent(tab: CollectionTab) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Icon(
      imageVector = Icons.Filled.AutoAwesome,
      contentDescription = null,
      tint = HoloCyanBright,
      modifier = Modifier.size(40.dp),
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = "${tab.title} Collection",
      style = MaterialTheme.typography.headlineMedium.copy(color = IdolGold),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = "Placeholder view — ${tab.title.lowercase()} catalog will appear here.",
      style = MaterialTheme.typography.bodyLarge.copy(color = StarlightMuted),
      textAlign = TextAlign.Center,
    )
  }
}
