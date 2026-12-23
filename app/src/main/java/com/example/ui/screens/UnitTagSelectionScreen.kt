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
import androidx.compose.foundation.layout.displayCutout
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.UnitTag
import com.example.data.UnitTagCatalog
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
import com.example.ui.theme.HoloMidnight

@Composable
fun UnitTagSelectionScreen(
  uiState: MainMenuUiState,
  viewModel: MainMenuViewModel,
) {
  BackHandler {
    viewModel.closeModeLobby()
  }

  val selectedTags = uiState.shopState.selectedUnitTags
  val canProceed = selectedTags.size >= UnitTagCatalog.minTags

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

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing.union(WindowInsets.displayCutout))
        .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
      val compactHeight = maxHeight < 420.dp
      val tagChipHeight = if (compactHeight) 40.dp else 48.dp

      Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(12.dp))
              .clickable { viewModel.closeModeLobby() }
              .testTag("unit_tag_back_button"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = Color.White,
              modifier = Modifier.size(24.dp),
            )
          }

          Text(
            text = "SELECT UNIT TAGS",
            style = MaterialTheme.typography.titleLarge.copy(
              color = Color.White,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 20.sp,
            ),
          )

          Spacer(modifier = Modifier.width(24.dp))

          Text(
            text = "${selectedTags.size}/${UnitTagCatalog.maxTags}",
            style = MaterialTheme.typography.labelLarge.copy(
              color = if (canProceed) Color(0xFF36D399) else Color(0xFF94A3B8),
              fontWeight = FontWeight.ExtraBold,
            ),
          )

          Spacer(modifier = Modifier.weight(1f))

          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(Color(0xFF1E4D8B))
              .border(1.dp, Color(0xFF60A5FA), RoundedCornerShape(10.dp))
              .clickable { viewModel.randomizeUnitTags() }
              .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "Random",
              color = Color.White,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        // Selection instruction
        Text(
          text = "Choose ${UnitTagCatalog.minTags}-${UnitTagCatalog.maxTags} Unit Tags for your item shop pool.",
          style = MaterialTheme.typography.bodyMedium.copy(
            color = Color(0xFFB7C7E6),
          ),
          maxLines = 2,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tag selection grid (4 columns)
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(if (compactHeight) 6.dp else 8.dp),
        ) {
          UnitTagCatalog.allTags.chunked(4).forEach { row ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              row.forEach { tag ->
                val isSelected = tag in selectedTags
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(tagChipHeight)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                      viewModel.toggleUnitTag(tag)
                    }
                    .testTag("unit_tag_${tag.code}")
                    .background(
                      if (isSelected) {
                        Brush.verticalGradient(listOf(Color(0xFF1E4D8B), Color(0xFF3B82F6)))
                      } else {
                        Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF1E293B)))
                      }
                    )
                    .border(
                      width = if (isSelected) 2.dp else 1.dp,
                      color = if (isSelected) Color(0xFF36D399) else Color(0xFF475569),
                      shape = RoundedCornerShape(10.dp),
                    )
                    .padding(horizontal = 4.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Text(
                      text = tag.group,
                      style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isSelected) Color(0xFF93C5FD) else Color(0xFF94A3B8),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                      ),
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                      text = tag.displayName,
                      style = MaterialTheme.typography.titleMedium.copy(
                        color = if (isSelected) Color.White else Color(0xFFE2E8F0),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (tag.displayName.length > 10) 10.sp else 12.sp,
                      ),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  if (isSelected) {
                    Icon(
                      imageVector = Icons.Default.Check,
                      contentDescription = "Selected",
                      tint = Color(0xFF36D399),
                      modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .size(12.dp),
                    )
                  }
                }
              }
              repeat(4 - row.size) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Proceed button
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = canProceed, onClick = {
              viewModel.openTraitSelection()
            })
            .testTag("unit_tag_proceed_button")
            .background(
              if (canProceed) {
                Brush.verticalGradient(listOf(Color(0xFF36D399), Color(0xFF10B981)))
              } else {
                Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF475569)))
              }
            )
            .border(
              width = 1.dp,
              color = if (canProceed) Color(0xFF10B981) else Color(0xFF64748B),
              shape = RoundedCornerShape(12.dp),
            )
            .padding(vertical = 16.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (canProceed) "CONTINUE TO TRAITS" else "Select ${UnitTagCatalog.minTags - selectedTags.size} more tags",
            style = MaterialTheme.typography.titleMedium.copy(
              color = Color.White,
              fontWeight = FontWeight.ExtraBold,
            ),
          )
        }
      }
    }

    if (uiState.activePlaceholder != null || uiState.showQuitConfirm) {
      Box(modifier = Modifier.fillMaxSize().zIndex(100f)) {
        com.example.ui.screens.HoloOverlayHost(
          uiState = uiState,
          viewModel = viewModel,
          onQuitConfirmed = {},
        )
      }
    }
  }
}
