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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.data.TraitCatalog
import com.example.ui.MainMenuUiState
import com.example.ui.MainMenuViewModel
import com.example.ui.theme.HoloMidnight

@Composable
fun TraitSelectionScreen(
  uiState: MainMenuUiState,
  viewModel: MainMenuViewModel,
) {
  BackHandler {
    viewModel.openUnitTagSelection()
  }

  val selectedTraits = uiState.selectedPerkPlaceholders
  val canSpin = selectedTraits.size == 15
  val displayTraits = TraitCatalog.ALL_TRAITS.take(20)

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
      val chipHeight = if (compactHeight) 40.dp else 48.dp

      Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = if (compactHeight) 8.dp else 16.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(12.dp))
              .clickable { viewModel.openUnitTagSelection() }
              .testTag("trait_back_button"),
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
            text = "TRAIT SELECTION",
            style = MaterialTheme.typography.titleLarge.copy(
              color = Color.White,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 20.sp,
            ),
          )

          Spacer(modifier = Modifier.width(24.dp))

          Text(
            text = "${selectedTraits.size}/15",
            style = MaterialTheme.typography.labelLarge.copy(
              color = if (canSpin) Color(0xFF36D399) else Color(0xFF94A3B8),
              fontWeight = FontWeight.ExtraBold,
            ),
          )
        }

        // Instruction
        Text(
          text = "Select 15 trait candidates. The machine will spin 3 winning slots (with replacement).",
          style = MaterialTheme.typography.bodyMedium.copy(
            color = Color(0xFFB7C7E6),
          ),
          maxLines = 2,
        )

        Spacer(modifier = Modifier.height(if (compactHeight) 8.dp else 16.dp))

        // Trait candidates grid (5 columns)
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(if (compactHeight) 6.dp else 8.dp),
        ) {
          displayTraits.indices.toList().chunked(5).forEach { row ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              row.forEach { idx ->
                val trait = displayTraits[idx]
                val isSelected = idx in selectedTraits
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(chipHeight)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                      viewModel.togglePerkPlaceholder(idx)
                    }
                    .testTag("trait_candidate_$idx")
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
                      text = trait.category.name,
                      style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isSelected) Color(0xFF93C5FD) else Color(0xFF94A3B8),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                      ),
                      maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                      text = trait.name,
                      style = MaterialTheme.typography.titleMedium.copy(
                        color = if (isSelected) Color.White else Color(0xFFE2E8F0),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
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
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Spin button (only enabled when 15 selected)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = canSpin, onClick = {
              viewModel.spinTraitSlots()
            })
            .testTag("trait_spin_button")
            .background(
              if (canSpin) {
                Brush.verticalGradient(listOf(Color(0xFFFBBF24), Color(0xFFD97706)))
              } else {
                Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF475569)))
              }
            )
            .border(
              width = 1.dp,
              color = if (canSpin) Color(0xFFD97706) else Color(0xFF64748B),
              shape = RoundedCornerShape(12.dp),
            )
            .padding(vertical = 16.dp),
          contentAlignment = Alignment.Center,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = "Spin",
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = if (canSpin) "SPIN TRAIT SLOTS" else "Select ${15 - selectedTraits.size} more traits",
              style = MaterialTheme.typography.titleMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
              ),
            )
          }
        }

        // Show winning slots if any
        if (selectedTraits.size >= 15) {
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "3 slots will be spun with replacement. Same trait can win multiple times and stacks.",
            style = MaterialTheme.typography.labelSmall.copy(
              color = Color(0xFF94A3B8),
            ),
            maxLines = 2,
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
