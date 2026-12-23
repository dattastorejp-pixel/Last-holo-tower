package com.example.ui.screens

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
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MatchMode
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
import com.example.ui.components.ServerVersionBadge
import com.example.ui.components.StarlightAtmosphereLayer
import com.example.ui.theme.HoloMidnight

@Composable
fun MainMenuScreen(
  uiState: MainMenuUiState,
  viewModel: MainMenuViewModel,
  onQuitConfirmed: () -> Unit,
) {
  if (uiState.showHistoryScreen) {
    MatchHistoryScreen(
      uiState = uiState,
      viewModel = viewModel,
    )
    return
  }

  if (uiState.showCollectionScreen) {
    CollectionScreen(
      uiState = uiState,
      viewModel = viewModel,
    )
    return
  }

  val runEnd = uiState.runEndReason
  if (runEnd != null) {
    RunSummaryScreen(
      reason = runEnd,
      uiState = uiState,
      viewModel = viewModel,
    )
    return
  }

  if (uiState.showBattleScreen) {
    BattleScreen(
      uiState = uiState,
      viewModel = viewModel,
    )
    return
  }

  if (uiState.showShopScreen) {
    ShopScreen(
      uiState = uiState,
      viewModel = viewModel,
    )
    return
  }

  if (uiState.showUnitTagSelection) {
    UnitTagSelectionScreen(
      uiState = uiState,
      viewModel = viewModel,
    )
    return
  }

  if (uiState.showTraitSelection) {
    TraitSelectionScreen(
      uiState = uiState,
      viewModel = viewModel,
    )
    return
  }

  val activeMode = uiState.activeModeLobby
  if (activeMode != null) {
    ModeLobbyScreen(
      mode = activeMode,
      uiState = uiState,
      viewModel = viewModel,
    )
    return
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(HoloMidnight),
  ) {
    // Full-bleed pixel-art Hololive tower landscape backdrop
    Image(
      painter = painterResource(id = R.drawable.img_holo_tower_backdrop_1797588608949),
      contentDescription = stringResource(R.string.cd_backdrop),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    // Soft atmospheric vignette for crisp Super Expo UI pop
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color(0x28070E22),
              Color(0x0D070E22),
              Color(0x44060C1C),
            ),
          ),
        ),
    )

    // Animated starlight & sakura particle layer
    StarlightAtmosphereLayer(enabled = uiState.particlesEnabled)

    // Main Super Expo Landscape UI
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val compactHeight = maxHeight < 420.dp
      val ticketHeight = if (compactHeight) 96.dp else 118.dp
      val logoMaxHeight = if (compactHeight) 114.dp else 154.dp

      Column(modifier = Modifier.fillMaxSize()) {
        // Upper Stage Area: Top-left server pill, top-center LAST HOLO TOWER logo, bottom-right ticket cards
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.union(WindowInsets.displayCutout))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
          ServerVersionBadge(
            serverCode = uiState.serverRegion.code,
            versionLabel = stringResource(R.string.version_label),
            onClick = { viewModel.cycleServerRegion() },
            modifier = Modifier.align(Alignment.TopStart),
          )

          // Top-center LAST HOLO TOWER Super Expo logo
          Image(
            painter = painterResource(id = R.drawable.img_last_holo_tower_logo),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Fit,
            modifier = Modifier
              .align(Alignment.TopCenter)
              .padding(top = 2.dp)
              .heightIn(max = logoMaxHeight),
          )

          // Bottom-right Casual Live & Ranked Stage ticket cards
          Row(
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(bottom = 4.dp, end = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom,
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_btn_casual_live),
              contentDescription = "Casual Live",
              contentScale = ContentScale.Fit,
              modifier = Modifier
                .height(ticketHeight)
                .aspectRatio(297f / 182f)
                .shadow(10.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .clickable { viewModel.openModeLobby(MatchMode.CASUAL) }
                .testTag("banner_casual"),
            )
            Image(
              painter = painterResource(id = R.drawable.img_btn_ranked_stage),
              contentDescription = "Ranked Stage",
              contentScale = ContentScale.Fit,
              modifier = Modifier
                .height(ticketHeight)
                .aspectRatio(297f / 182f)
                .shadow(10.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .clickable { viewModel.openModeLobby(MatchMode.RANKED) }
                .testTag("banner_ranked"),
            )
          }
        }

        // Bottom Super Expo White Dock Bar
        ExpoBottomDockBar(
          compact = compactHeight,
          onCollection = { viewModel.openCollection() },
          onHistory = { viewModel.openHistory() },
          onSettings = {
            viewModel.openPlaceholder(
              title = "Settings",
              category = "Preferences",
              description = "Audio, graphics, server region, and control options will appear here.",
            )
          },
          onLeaderboard = {
            viewModel.openPlaceholder(
              title = "Leaderboard",
              category = "Global Ladder",
              description = "Top stage rankings will appear here.",
            )
          },
          onQuit = { viewModel.openQuitConfirm() },
          onChat = {
            viewModel.openPlaceholder(
              title = "Chat",
              category = "Expo Social",
              description = "Live stage chat will appear here.",
            )
          },
          onDiscord = {
            viewModel.openPlaceholder(
              title = "Community",
              category = "Fan Hub",
              description = "Community links, events, and fan tournaments will appear here.",
            )
          },
          onStats = {
            viewModel.openPlaceholder(
              title = "Stats",
              category = "Analytics",
              description = "Player statistics and build win rates will appear here.",
            )
          },
          onSuperchat = {
            viewModel.openPlaceholder(
              title = "Superchat",
              category = "Expo Perks",
              description = "Special Expo milestones and supporter perks will appear here.",
            )
          },
        )
      }

      if (uiState.activePlaceholder != null || uiState.showQuitConfirm) {
        HoloOverlayHost(
          uiState = uiState,
          viewModel = viewModel,
          onQuitConfirmed = onQuitConfirmed,
        )
      }
    }
  }
}

@Composable
private fun ExpoBottomDockBar(
  compact: Boolean,
  onCollection: () -> Unit,
  onHistory: () -> Unit,
  onSettings: () -> Unit,
  onLeaderboard: () -> Unit,
  onQuit: () -> Unit,
  onChat: () -> Unit,
  onDiscord: () -> Unit,
  onStats: () -> Unit,
  onSuperchat: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            Color(0xFFF6FAFF),
            Color(0xFFEAF2FF),
          ),
        ),
      )
      .border(1.5.dp, Color(0xFF93C5FD))
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(horizontal = 12.dp, vertical = if (compact) 4.dp else 7.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Spacer(modifier = Modifier.width(4.dp))

      // Primary 5 Expo Pill Buttons
      Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ExpoDockPillButton(
          label = "COLLECTION",
          icon = Icons.Filled.CollectionsBookmark,
          iconTint = Color(0xFF2563EB),
          compact = compact,
          testTag = "menu_collection_button",
          onClick = onCollection,
        )
        ExpoDockPillButton(
          label = "HISTORY",
          icon = Icons.Filled.History,
          iconTint = Color(0xFF0284C7),
          compact = compact,
          testTag = "menu_history_button",
          onClick = onHistory,
        )
        ExpoDockPillButton(
          label = "SETTINGS",
          icon = Icons.Filled.Settings,
          iconTint = Color(0xFF475569),
          compact = compact,
          testTag = "menu_settings_button",
          onClick = onSettings,
        )
        ExpoDockPillButton(
          label = "LEADERBOARD",
          icon = Icons.Filled.EmojiEvents,
          iconTint = Color(0xFFD97706),
          compact = compact,
          testTag = "menu_leaderboard_button",
          onClick = onLeaderboard,
        )
        ExpoDockPillButton(
          label = "EXIT",
          icon = Icons.AutoMirrored.Filled.ExitToApp,
          iconTint = Color(0xFFDC2626),
          compact = compact,
          testTag = "menu_quit_button",
          onClick = onQuit,
        )
      }

      // Bottom-Right 4 Quick Action Icons
      Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ExpoMiniIconAction(
          label = "Chat",
          icon = Icons.Filled.ChatBubbleOutline,
          tint = Color(0xFF334155),
          onClick = onChat,
        )
        ExpoMiniIconAction(
          label = "Discord",
          icon = Icons.Filled.Forum,
          tint = Color(0xFF4F46E5),
          onClick = onDiscord,
        )
        ExpoMiniIconAction(
          label = "Stats",
          icon = Icons.Filled.BarChart,
          tint = Color(0xFFD97706),
          onClick = onStats,
        )
        ExpoMiniIconAction(
          label = "Superchat",
          icon = Icons.Filled.ConfirmationNumber,
          tint = Color(0xFFEF4444),
          onClick = onSuperchat,
        )
      }
    }
  }
}

@Composable
private fun ExpoDockPillButton(
  label: String,
  icon: ImageVector,
  iconTint: Color,
  compact: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .shadow(3.dp, RoundedCornerShape(10.dp))
      .clip(RoundedCornerShape(10.dp))
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2EEFF)),
        ),
      )
      .border(1.2.dp, Color(0xFF94A3B8), RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = if (compact) 8.dp else 12.dp, vertical = if (compact) 6.dp else 8.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = iconTint,
      modifier = Modifier.size(if (compact) 15.dp else 18.dp),
    )
    Text(
      text = label,
      color = Color(0xFF1E293B),
      fontSize = if (compact) 10.sp else 12.sp,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun ExpoMiniIconAction(
  label: String,
  icon: ImageVector,
  tint: Color,
  onClick: () -> Unit,
) {
  Column(
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(8.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 5.dp, vertical = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = tint,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = label,
      color = Color(0xFF334155),
      fontSize = 8.sp,
      fontWeight = FontWeight.Medium,
      maxLines = 1,
    )
  }
}
