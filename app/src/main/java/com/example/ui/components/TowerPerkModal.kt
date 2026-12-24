package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TowerPerk
import com.example.data.TowerPerkCatalog
import kotlinx.coroutines.delay

@Composable
fun TowerPerkModal(
  activePerk: TowerPerk?,
  onPerkRolled: (TowerPerk) -> Unit,
  onDismiss: () -> Unit,
) {
  val perks = TowerPerkCatalog.allPerks
  var isSpinning by remember(activePerk == null) { mutableStateOf(activePerk == null) }
  var reelIndex by remember { mutableIntStateOf(0) }
  var landedPerk by remember(activePerk) { mutableStateOf(activePerk) }

  LaunchedEffect(activePerk == null) {
    if (activePerk == null) {
      val target = TowerPerkCatalog.randomPerk()
      val targetIdx = perks.indexOf(target).coerceAtLeast(0)
      val totalSteps = 18 + targetIdx
      for (step in 0 until totalSteps) {
        reelIndex = step % perks.size
        val delayMs = when {
          step < 8 -> 55L
          step < 13 -> 95L
          step < 16 -> 150L
          else -> 230L
        }
        delay(delayMs)
      }
      reelIndex = targetIdx
      landedPerk = target
      isSpinning = false
      onPerkRolled(target)
    }
  }

  val displayedPerk = if (isSpinning) perks[reelIndex] else (landedPerk ?: perks[reelIndex])
  val rarityColor = Color(displayedPerk.rarity.colorHex)

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xB8050B18))
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = { if (!isSpinning) onDismiss() },
      ),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 460.dp)
        .fillMaxWidth(0.86f)
        .clip(RoundedCornerShape(20.dp))
        .background(
          Brush.verticalGradient(
            listOf(Color(0xFF0E2242), Color(0xFF08142B)),
          ),
        )
        .border(2.dp, Color(0xFF38BDF8).copy(alpha = 0.7f), RoundedCornerShape(20.dp))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = {},
        )
        .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "TOWER PERK",
            color = Color(0xFFFDE047),
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
          )
          Text(
            text = if (isSpinning) "Rolling random perk..." else "${displayedPerk.rarity.label} • Active",
            color = if (isSpinning) Color(0xFF94A3B8) else rarityColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }

        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF991B1B))
            .border(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .clickable(enabled = !isSpinning, onClick = onDismiss),
          contentAlignment = Alignment.Center,
        ) {
          Text("✕", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Slot machine reel window
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFF071124))
          .border(
            width = 2.dp,
            color = if (isSpinning) Color(0xFFFACC15) else rarityColor,
            shape = RoundedCornerShape(14.dp),
          )
          .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center,
      ) {
        AnimatedContent(
          targetState = displayedPerk,
          transitionSpec = {
            (slideInVertically { -it } + fadeIn()) togetherWith (slideOutVertically { it } + fadeOut())
          },
          label = "perk_slot_reel",
        ) { perk ->
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = perk.icon,
              fontSize = 42.sp,
            )
            Text(
              text = perk.name,
              color = Color.White,
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
            Text(
              text = perk.description,
              color = Color(0xFFCBD5E1),
              fontSize = 13.sp,
              textAlign = TextAlign.Center,
              lineHeight = 18.sp,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      Button(
        onClick = onDismiss,
        enabled = !isSpinning,
        colors = ButtonDefaults.buttonColors(
          containerColor = Color(0xFF38BDF8),
          disabledContainerColor = Color(0xFF1E293B),
        ),
        shape = RoundedCornerShape(50),
      ) {
        Text(
          text = if (isSpinning) "Spinning..." else "Confirm",
          color = if (isSpinning) Color(0xFF94A3B8) else Color(0xFF082F49),
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
        )
      }
    }
  }
}
