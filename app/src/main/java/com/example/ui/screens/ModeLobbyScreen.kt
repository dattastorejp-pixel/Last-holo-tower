package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QuestionMark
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.HoloPack
import com.example.data.HoloPackCatalog
import com.example.data.MatchMode
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
import com.example.ui.components.StarlightAtmosphereLayer
import com.example.ui.theme.HoloMidnight

private val ExpoCardTop = Color(0xFFF8FBFF)
private val ExpoCardBottom = Color(0xFFE7F2FF)
private val ExpoBorderBlue = Color(0xFF7CBDF9)
private val ExpoGoldRim = Color(0xFFE4BE73)
private val ExpoGoldDark = Color(0xFFB8862D)
private val ExpoInkNavy = Color(0xFF1E293B)
private val ExpoInkSlate = Color(0xFF475569)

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

    // Soft Super Expo atmospheric veil so icy-white panels pop cleanly
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color(0x6E0B152C),
              Color(0x52122347),
              Color(0x78091224),
            ),
          ),
        ),
    )

    StarlightAtmosphereLayer(enabled = uiState.particlesEnabled)

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing.union(WindowInsets.displayCutout))
        .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
      val compactHeight = maxHeight < 420.dp
      val sidebarWidth = if (compactHeight) 104.dp else 122.dp
      val rightColumnWidth = if (compactHeight) 168.dp else 198.dp

      Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(if (compactHeight) 8.dp else 12.dp),
      ) {
        // Left Sidebar: PACKS badge + ?, PERKS badge + ?, < BACK button
        Column(
          modifier = Modifier
            .width(sidebarWidth)
            .fillMaxHeight()
            .padding(vertical = 4.dp),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(top = 8.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_badge_packs),
              contentDescription = "Packs",
              contentScale = ContentScale.Fit,
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(181f / 62f),
            )
            ExpoHelpCoinButton(
              testTag = "packs_help_button",
              compact = compactHeight,
              onClick = {
                viewModel.openPlaceholder(
                  title = "Packs Info",
                  category = "Pack Selection",
                  description = "Select up to 8 Hololive generation packs to include in your tower item pool.",
                )
              },
            )
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_badge_perks),
              contentDescription = "Perks",
              contentScale = ContentScale.Fit,
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(181f / 63f),
            )
            ExpoHelpCoinButton(
              testTag = "perks_help_button",
              compact = compactHeight,
              onClick = {
                viewModel.openPlaceholder(
                  title = "Perks Placeholder",
                  category = "Stage Perks",
                  description = "Perk selection slots and effects are placeholders in this build.",
                )
              },
            )
          }

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(24.dp))
              .clickable { viewModel.closeModeLobby() }
              .testTag("lobby_back_button"),
            contentAlignment = Alignment.Center,
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_btn_expo_back),
              contentDescription = "Back",
              contentScale = ContentScale.Fit,
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(173f / 74f),
            )
          }
        }

        // Center Column: SELECT PACKS (MAX 8) + PERKS SELECTION
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(if (compactHeight) 6.dp else 10.dp),
        ) {
          ExpoPacksFramePanel(
            selectedPackIds = uiState.selectedPackIds,
            randomPackCount = uiState.randomPackCount,
            compactHeight = compactHeight,
            onTogglePack = { viewModel.togglePack(it) },
            onSelectAll = { viewModel.selectAllPacks() },
            onClearAll = { viewModel.clearAllPacks() },
            onRandomize = { viewModel.randomizePacks() },
            modifier = Modifier
              .weight(0.50f)
              .fillMaxWidth(),
          )

          ExpoPerksFramePanel(
            selectedSlots = uiState.selectedPerkPlaceholders,
            compactHeight = compactHeight,
            onTapPerkTile = { idx -> viewModel.togglePerkPlaceholder(idx) },
            modifier = Modifier
              .weight(0.50f)
              .fillMaxWidth(),
          )
        }

        // Right Column: CASUAL LIVE / RANKED STAGE ticket + START button
        Column(
          modifier = Modifier
            .width(rightColumnWidth)
            .fillMaxHeight()
            .padding(bottom = 2.dp),
          verticalArrangement = Arrangement.spacedBy(if (compactHeight) 10.dp else 14.dp, Alignment.Bottom),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Image(
            painter = painterResource(
              id = if (mode == MatchMode.RANKED) {
                R.drawable.img_btn_ranked_stage
              } else {
                R.drawable.img_btn_casual_live
              },
            ),
            contentDescription = mode.title,
            contentScale = ContentScale.Fit,
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(297f / 182f)
              .shadow(10.dp, RoundedCornerShape(14.dp)),
          )

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(16.dp))
              .clickable { viewModel.openUnitTagSelection() }
              .testTag("lobby_start_button"),
            contentAlignment = Alignment.Center,
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_btn_expo_start),
              contentDescription = "Start",
              contentScale = ContentScale.Fit,
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(293f / 135f)
                .shadow(10.dp, RoundedCornerShape(16.dp)),
            )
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
}

@Composable
private fun ExpoHelpCoinButton(
  testTag: String,
  compact: Boolean,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .clip(CircleShape)
      .clickable(onClick = onClick)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_btn_help_coin),
      contentDescription = "Info",
      contentScale = ContentScale.Fit,
      modifier = Modifier.size(if (compact) 40.dp else 44.dp),
    )
  }
}

@Composable
private fun ExpoGlassFrame(
  title: String,
  compactHeight: Boolean,
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val ribbonHeight = if (compactHeight) 24.dp else 28.dp
  val topOffset = ribbonHeight / 2

  Box(modifier = modifier) {
    // Icy-white glass card with blue/gold frame and corner rivets
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(top = topOffset)
        .shadow(8.dp, RoundedCornerShape(14.dp))
        .clip(RoundedCornerShape(14.dp))
        .background(Brush.verticalGradient(listOf(ExpoCardTop, ExpoCardBottom)))
        .border(2.dp, ExpoBorderBlue, RoundedCornerShape(14.dp)),
    ) {
      // Subtle inner glossy highlight border
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(3.dp)
          .border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(11.dp)),
      )

      // 4 gold corner rivet accents
      CornerRivetDot(Modifier.align(Alignment.TopStart).padding(6.dp))
      CornerRivetDot(Modifier.align(Alignment.TopEnd).padding(6.dp))
      CornerRivetDot(Modifier.align(Alignment.BottomStart).padding(6.dp))
      CornerRivetDot(Modifier.align(Alignment.BottomEnd).padding(6.dp))

      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(
            top = topOffset + 4.dp,
            start = 10.dp,
            end = 10.dp,
            bottom = if (compactHeight) 6.dp else 8.dp,
          ),
        content = content,
      )
    }

    // Overlapping top ribbon header
    Row(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .zIndex(1f)
        .height(ribbonHeight)
        .shadow(4.dp, RoundedCornerShape(14.dp))
        .clip(RoundedCornerShape(14.dp))
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0xFF7DD3FC), Color(0xFF3B82F6), Color(0xFF60A5FA)),
          ),
        )
        .border(1.6.dp, ExpoGoldRim, RoundedCornerShape(14.dp))
        .padding(horizontal = 18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = "✦",
        color = Color(0xFFE0F2FE),
        fontSize = if (compactHeight) 9.sp else 11.sp,
      )
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(
          color = Color.White,
          fontSize = if (compactHeight) 11.sp else 13.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 0.6.sp,
          shadow = Shadow(Color(0x991E3A8A), Offset(0f, 1.5f), 3f),
        ),
        maxLines = 1,
      )
      Text(
        text = "✦",
        color = Color(0xFFE0F2FE),
        fontSize = if (compactHeight) 9.sp else 11.sp,
      )
    }
  }
}

@Composable
private fun CornerRivetDot(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier
      .size(8.dp)
      .clip(CircleShape)
      .background(
        Brush.radialGradient(listOf(Color(0xFFFFF3C4), ExpoGoldRim)),
      )
      .border(1.dp, ExpoGoldDark.copy(alpha = 0.7f), CircleShape),
  )
}

@Composable
private fun ExpoPacksFramePanel(
  selectedPackIds: Set<String>,
  randomPackCount: Int,
  compactHeight: Boolean,
  onTogglePack: (String) -> Unit,
  onSelectAll: () -> Unit,
  onClearAll: () -> Unit,
  onRandomize: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val packRows = HoloPackCatalog.packs.chunked(5)

  ExpoGlassFrame(
    title = "SELECT PACKS (MAX ${HoloPackCatalog.MAX_SELECTED_PACKS})",
    compactHeight = compactHeight,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.fillMaxSize(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // 5x4 Hololive generation pack pills grid
      Column(
        modifier = Modifier
          .weight(0.75f)
          .fillMaxHeight()
          .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
      ) {
        packRows.forEach { rowPacks ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            rowPacks.forEach { pack ->
              ExpoPackTileButton(
                pack = pack,
                selected = pack.id in selectedPackIds,
                compactHeight = compactHeight,
                onClick = { onTogglePack(pack.id) },
                modifier = Modifier.weight(1f),
              )
            }
            repeat(5 - rowPacks.size) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }

      // Soft vertical divider
      Box(
        modifier = Modifier
          .width(1.dp)
          .fillMaxHeight(0.88f)
          .background(Color(0x6693C5FD)),
      )

      // Right controls card: Packs X/8, ALL, CLEAR, RANDOM + counter
      Column(
        modifier = Modifier
          .weight(0.25f)
          .fillMaxHeight()
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xCCFFFFFF))
          .border(1.2.dp, Color(0xFF93C5FD), RoundedCornerShape(10.dp))
          .padding(horizontal = 6.dp, vertical = if (compactHeight) 4.dp else 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
      ) {
        Text(
          text = "Packs: ${selectedPackIds.size}/${HoloPackCatalog.MAX_SELECTED_PACKS}",
          style = MaterialTheme.typography.titleMedium.copy(
            color = if (selectedPackIds.size >= HoloPackCatalog.MAX_SELECTED_PACKS) {
              Color(0xFF0369A1)
            } else {
              ExpoInkNavy
            },
            fontSize = if (compactHeight) 11.sp else 13.sp,
            fontWeight = FontWeight.ExtraBold,
          ),
          maxLines = 1,
        )

        Box(
          modifier = Modifier
            .fillMaxWidth(0.88f)
            .height(1.dp)
            .background(Color(0xFFCBD5E1)),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          ExpoUtilityPill(
            text = "ALL",
            testTag = "packs_all_button",
            compactHeight = compactHeight,
            onClick = onSelectAll,
            modifier = Modifier.weight(1f),
          )
          ExpoUtilityPill(
            text = "CLEAR",
            testTag = "packs_clear_button",
            compactHeight = compactHeight,
            onClick = onClearAll,
            modifier = Modifier.weight(1f),
          )
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onRandomize)
            .testTag("packs_random_button"),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(if (compactHeight) 28.dp else 32.dp)
                .shadow(3.dp, RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
                .background(
                  Brush.verticalGradient(
                    colors = listOf(Color(0xFF7DD3FC), Color(0xFF3B82F6)),
                  ),
                )
                .border(1.5.dp, ExpoGoldRim, RoundedCornerShape(10.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "RANDOM",
                color = Color.White,
                fontSize = if (compactHeight) 10.sp else 12.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp,
                maxLines = 1,
              )
            }
            Box(
              modifier = Modifier
                .padding(top = 2.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
                .border(1.dp, Color(0xFF94A3B8), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 1.dp),
            ) {
              Text(
                text = "$randomPackCount/${HoloPackCatalog.MAX_SELECTED_PACKS}",
                color = ExpoInkNavy,
                fontSize = if (compactHeight) 9.sp else 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ExpoPackTileButton(
  pack: HoloPack,
  selected: Boolean,
  compactHeight: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val softTint = lerp(Color.White, pack.accentColor, if (selected) 0.28f else 0.14f)
  val pillTop = lerp(Color.White, pack.accentColor, if (selected) 0.12f else 0.05f)
  val borderColor = if (selected) ExpoGoldDark else pack.accentColor.copy(alpha = 0.78f)
  val pillHeight = if (compactHeight) 30.dp else 34.dp

  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clickable(onClick = onClick)
      .testTag("pack_tile_${pack.id}"),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier.fillMaxWidth(),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(pillHeight)
          .shadow(if (selected) 3.dp else 1.dp, RoundedCornerShape(8.dp))
          .clip(RoundedCornerShape(8.dp))
          .background(Brush.verticalGradient(listOf(pillTop, softTint)))
          .border(
            width = if (selected) 1.8.dp else 1.2.dp,
            color = borderColor,
            shape = RoundedCornerShape(8.dp),
          )
          .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = pack.name,
          color = ExpoInkNavy,
          fontSize = when {
            pack.name.length > 12 -> if (compactHeight) 8.sp else 9.sp
            pack.name.length > 8 -> if (compactHeight) 9.sp else 10.sp
            else -> if (compactHeight) 10.sp else 11.sp
          },
          fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (selected) {
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .size(13.dp)
            .clip(CircleShape)
            .background(Color(0xFFFACC15))
            .border(1.dp, Color(0xFFB45309), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(9.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun ExpoUtilityPill(
  text: String,
  testTag: String,
  compactHeight: Boolean,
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
        .height(if (compactHeight) 24.dp else 28.dp)
        .shadow(1.dp, RoundedCornerShape(12.dp))
        .clip(RoundedCornerShape(12.dp))
        .background(
          Brush.verticalGradient(listOf(Color.White, Color(0xFFE2E8F0))),
        )
        .border(1.dp, Color(0xFF94A3B8), RoundedCornerShape(12.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = text,
        color = ExpoInkNavy,
        fontSize = if (compactHeight) 9.sp else 10.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun ExpoPerksFramePanel(
  selectedSlots: List<Int>,
  compactHeight: Boolean,
  onTapPerkTile: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val placeholderCount = 16
  val rows = (0 until placeholderCount).toList().chunked(8)

  ExpoGlassFrame(
    title = "PERKS SELECTION",
    compactHeight = compactHeight,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(if (compactHeight) 5.dp else 7.dp),
    ) {
      // Top row: 4 featured Slot pills
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        repeat(4) { slotIndex ->
          val assignedTile = selectedSlots.getOrNull(slotIndex)
          val hasAssigned = assignedTile != null
          val slotIcon = when (slotIndex) {
            0, 1 -> Icons.Filled.Star
            2 -> Icons.Filled.QuestionMark
            else -> Icons.Filled.Shield
          }
          val slotTint = when (slotIndex) {
            0, 1 -> Color(0xFFF59E0B)
            2 -> Color(0xFF38BDF8)
            else -> Color(0xFFD97706)
          }
          Row(
            modifier = Modifier
              .weight(1f)
              .height(if (compactHeight) 32.dp else 38.dp)
              .shadow(2.dp, RoundedCornerShape(9.dp))
              .clip(RoundedCornerShape(9.dp))
              .background(
                Brush.verticalGradient(
                  colors = if (hasAssigned) {
                    listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7))
                  } else {
                    listOf(Color.White, Color(0xFFEAF3FF))
                  },
                ),
              )
              .border(
                width = if (hasAssigned) 1.8.dp else 1.3.dp,
                color = if (hasAssigned) Color(0xFFF59E0B) else ExpoGoldRim,
                shape = RoundedCornerShape(9.dp),
              )
              .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = slotIcon,
              contentDescription = "Perk slot ${slotIndex + 1}",
              tint = slotTint,
              modifier = Modifier.size(if (compactHeight) 16.dp else 18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Slot ${slotIndex + 1}",
              color = ExpoInkSlate,
              fontSize = if (compactHeight) 11.sp else 13.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }
        }
      }

      // Gold divider line
      Box(
        modifier = Modifier
          .fillMaxWidth(0.55f)
          .height(3.dp)
          .align(Alignment.CenterHorizontally)
          .clip(RoundedCornerShape(2.dp))
          .background(
            Brush.horizontalGradient(
              listOf(ExpoGoldRim, Color(0xFFFDE68A), ExpoGoldRim),
            ),
          ),
      )

      // Bottom 8x2 interactive perk placeholder grid
      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(if (compactHeight) 3.dp else 5.dp, Alignment.CenterVertically),
      ) {
        rows.forEach { rowIndices ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (compactHeight) 6.dp else 8.dp),
          ) {
            rowIndices.forEach { tileIdx ->
              val isSelected = tileIdx in selectedSlots
              val isStarTile = tileIdx in setOf(1, 3, 10)
              val isWingTile = tileIdx in setOf(6, 12)
              val isLockTile = tileIdx in setOf(7, 13, 14, 15)

              val tileIcon = when {
                isStarTile -> Icons.Filled.Star
                isWingTile -> Icons.Filled.AutoAwesome
                isLockTile -> Icons.Filled.Lock
                else -> Icons.Filled.QuestionMark
              }
              val tileTint = when {
                isSelected -> Color(0xFFD97706)
                isStarTile -> Color(0xFFF59E0B)
                isWingTile -> Color(0xFF0EA5E9)
                isLockTile -> Color(0xFF64748B)
                else -> Color(0xFF3B82F6)
              }
              val tileBorder = when {
                isSelected -> Color(0xFFF59E0B)
                isLockTile -> ExpoGoldRim
                else -> Color(0xFF93C5FD)
              }

              Box(
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .clickable { onTapPerkTile(tileIdx) }
                  .testTag("perk_placeholder_$tileIdx"),
                contentAlignment = Alignment.Center,
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compactHeight) 36.dp else 44.dp)
                    .shadow(if (isSelected) 3.dp else 1.dp, RoundedCornerShape(9.dp))
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                      Brush.verticalGradient(
                        colors = if (isSelected) {
                          listOf(Color(0xFFFFFBEB), Color(0xFFFDE68A))
                        } else {
                          listOf(Color(0xFFF8FBFF), Color(0xFFD8EBFE))
                        },
                      ),
                    )
                    .border(
                      width = if (isSelected) 2.dp else 1.3.dp,
                      color = tileBorder,
                      shape = RoundedCornerShape(9.dp),
                    ),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = tileIcon,
                    contentDescription = "Perk placeholder tile",
                    tint = tileTint,
                    modifier = Modifier.size(if (compactHeight) 18.dp else 22.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
