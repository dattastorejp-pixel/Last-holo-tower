package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
import com.example.ui.components.HoloTitleShield
import com.example.ui.components.ModeHangingBanner
import com.example.ui.components.QuickActionBadgesRow
import com.example.ui.components.ServerVersionBadge
import com.example.ui.components.StageMenuDock
import com.example.ui.components.StagePlankButton
import com.example.ui.components.StarlightAtmosphereLayer
import com.example.ui.theme.HoloMidnight
import com.example.ui.theme.IdolGold
import com.example.ui.theme.StarlightWhite

@Composable
fun MainMenuScreen(
  uiState: MainMenuUiState,
  viewModel: MainMenuViewModel,
  onQuitConfirmed: () -> Unit,
) {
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

    // Subtle atmospheric vignette for crisp UI legibility
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color(0x33070E22),
              Color(0x11070E22),
              Color(0x66060C1C),
            ),
          ),
        ),
    )

    // Animated starlight & sakura particle layer
    StarlightAtmosphereLayer(enabled = uiState.particlesEnabled)

    // Dedicated landscape main menu layout matching the Oaken Tower composition
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
      val compactHeight = maxHeight < 420.dp
      val bannerWidth = if (compactHeight) 114.dp else 132.dp
      val bannerHeight = if (compactHeight) 144.dp else 172.dp
      val dockWidth = if (maxWidth < 760.dp) 204.dp else 224.dp

      // Top-left: Server/Version
      ServerVersionBadge(
        serverCode = uiState.serverRegion.code,
        versionLabel = stringResource(R.string.version_label),
        onClick = { viewModel.cycleServerRegion() },
        modifier = Modifier.align(Alignment.TopStart),
      )

      // Top-center: Ornate HOLO TOWER shield emblem
      HoloTitleShield(
        compact = compactHeight,
        modifier = Modifier.align(Alignment.TopCenter),
      )

      // Bottom-left: Crenellated stage-timber menu dock
      StageMenuDock(
        includeLeaderboard = false,
        onCollection = { viewModel.openCollection() },
        onHistory = {
          viewModel.openPlaceholder(
            title = "History",
            category = "Match Log",
            description = "Past tower climbs, win streaks, and rating changes will appear here.",
          )
        },
        onSettings = {
          viewModel.openPlaceholder(
            title = "Settings",
            category = "Preferences",
            description = "Audio, graphics, server region, and control options will appear here.",
          )
        },
        onLeaderboard = {},
        onQuit = { viewModel.openQuitConfirm() },
        modifier = Modifier
          .align(Alignment.BottomStart)
          .width(dockWidth),
      )

      // Center-bottom: Casual & Ranked hanging banners + credit footer
      Column(
        modifier = Modifier.align(Alignment.BottomCenter),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(24.dp),
          verticalAlignment = Alignment.Bottom,
        ) {
          ModeHangingBanner(
            title = stringResource(R.string.mode_casual),
            subtitle = stringResource(R.string.mode_casual_sub),
            isRanked = false,
            bannerWidth = bannerWidth,
            bannerHeight = bannerHeight,
            testTag = "banner_casual",
            onClick = { viewModel.openModeLobby(com.example.data.MatchMode.CASUAL) },
          )
          ModeHangingBanner(
            title = stringResource(R.string.mode_ranked),
            subtitle = stringResource(R.string.mode_ranked_sub),
            isRanked = true,
            bannerWidth = bannerWidth,
            bannerHeight = bannerHeight,
            testTag = "banner_ranked",
            onClick = { viewModel.openModeLobby(com.example.data.MatchMode.RANKED) },
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        FooterCredits()
      }

      // Bottom-right: 4 quick-action icon badges + Leaderboard plaque
      Column(
        modifier = Modifier.align(Alignment.BottomEnd),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        QuickActionBadgesRow(
          onPatchNotes = {
            viewModel.openPlaceholder(
              title = "Patch Notes",
              category = "Stage Updates",
              description = "Balance notes and seasonal tower updates will appear here.",
            )
          },
          onCommunity = {
            viewModel.openPlaceholder(
              title = "Community",
              category = "Fan Hub",
              description = "Community links, events, and fan tournaments will appear here.",
            )
          },
          onSquadBuilder = {
            viewModel.openPlaceholder(
              title = "Unit Builder",
              category = "Formation",
              description = "Custom 4-idol squad building and synergy previews will appear here.",
            )
          },
          onTrophies = {
            viewModel.openPlaceholder(
              title = "Trophies",
              category = "Achievements",
              description = "Unlocked stage medals and milestone rewards will appear here.",
            )
          },
        )
        StagePlankButton(
          label = stringResource(R.string.menu_leaderboard),
          icon = null,
          iconTint = IdolGold,
          testTag = "menu_leaderboard_button",
          onClick = {
            viewModel.openPlaceholder(
              title = "Leaderboard",
              category = "Global Ladder",
              description = "Top Grandmaster and Idol Legend rankings will appear here.",
            )
          },
          modifier = Modifier.width(176.dp),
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
private fun FooterCredits() {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = stringResource(R.string.footer_line_1),
      style = MaterialTheme.typography.labelSmall.copy(
        color = StarlightWhite.copy(alpha = 0.9f),
        fontSize = 9.sp,
        letterSpacing = 1.sp,
        shadow = Shadow(Color.Black, Offset(0f, 1f), 3f),
      ),
      textAlign = TextAlign.Center,
    )
    Text(
      text = stringResource(R.string.footer_line_2),
      style = MaterialTheme.typography.labelSmall.copy(
        color = IdolGold.copy(alpha = 0.85f),
        fontSize = 9.sp,
        letterSpacing = 1.sp,
        shadow = Shadow(Color.Black, Offset(0f, 1f), 3f),
      ),
      textAlign = TextAlign.Center,
    )
  }
}
