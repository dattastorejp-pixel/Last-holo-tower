package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OshiCrestPreset
import com.example.ui.theme.CasualSapphire
import com.example.ui.theme.CasualSapphireDeep
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloCyanBright
import com.example.ui.theme.HoloIndigoBorder
import com.example.ui.theme.HoloMidnight
import com.example.ui.theme.HoloNavyElevated
import com.example.ui.theme.HoloNavySurface
import com.example.ui.theme.IdolCrimson
import com.example.ui.theme.IdolCrimsonDeep
import com.example.ui.theme.IdolGold
import com.example.ui.theme.IdolGoldDeep
import com.example.ui.theme.IdolGoldHighlight
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.StageWoodDark
import com.example.ui.theme.StageWoodLight
import com.example.ui.theme.StageWoodMid
import com.example.ui.theme.StageWoodPlank
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightWhite
import kotlin.math.PI
import kotlin.math.sin

private data class StarParticle(
  val xFraction: Float,
  val yStartFraction: Float,
  val radiusDp: Float,
  val speed: Float,
  val phase: Float,
  val isSakura: Boolean,
)

@Composable
fun StarlightAtmosphereLayer(
  enabled: Boolean,
  modifier: Modifier = Modifier,
) {
  if (!enabled) return

  val particles = remember {
    listOf(
      StarParticle(0.14f, 0.18f, 2.5f, 1.0f, 0.0f, false),
      StarParticle(0.28f, 0.35f, 3.0f, 0.8f, 1.1f, true),
      StarParticle(0.41f, 0.15f, 2.2f, 1.2f, 2.2f, false),
      StarParticle(0.57f, 0.24f, 3.2f, 0.9f, 0.7f, true),
      StarParticle(0.68f, 0.12f, 2.6f, 1.1f, 3.1f, false),
      StarParticle(0.79f, 0.42f, 3.4f, 0.7f, 1.9f, true),
      StarParticle(0.88f, 0.22f, 2.4f, 1.3f, 4.0f, false),
      StarParticle(0.22f, 0.58f, 2.8f, 0.85f, 2.7f, true),
      StarParticle(0.63f, 0.52f, 2.0f, 1.15f, 0.4f, false),
      StarParticle(0.92f, 0.55f, 2.6f, 0.95f, 5.1f, true),
    )
  }

  val infinite = rememberInfiniteTransition(label = "starlight_atmosphere")
  val progress by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 9000),
      repeatMode = RepeatMode.Restart,
    ),
    label = "particle_drift",
  )

  Canvas(modifier = modifier.fillMaxSize()) {
    particles.forEach { p ->
      val t = (progress * p.speed + p.phase / (2f * PI.toFloat())) % 1f
      val x = size.width * p.xFraction + sin(t * 2f * PI.toFloat() + p.phase) * 18.dp.toPx()
      val y = if (p.isSakura) {
        ((size.height * p.yStartFraction + t * size.height * 0.35f) % size.height)
      } else {
        size.height * p.yStartFraction - t * 24.dp.toPx()
      }
      val alpha = (0.35f + 0.55f * sin(t * PI.toFloat())).coerceIn(0.15f, 0.9f)

      if (p.isSakura) {
        drawCircle(
          color = SakuraPink.copy(alpha = alpha * 0.75f),
          radius = p.radiusDp.dp.toPx(),
          center = Offset(x, y),
        )
      } else {
        val r = p.radiusDp.dp.toPx()
        drawCircle(
          color = HoloCyanBright.copy(alpha = alpha),
          radius = r,
          center = Offset(x, y),
        )
        drawLine(
          color = StarlightWhite.copy(alpha = alpha * 0.8f),
          start = Offset(x - r * 2.1f, y),
          end = Offset(x + r * 2.1f, y),
          strokeWidth = 1.dp.toPx(),
        )
        drawLine(
          color = StarlightWhite.copy(alpha = alpha * 0.8f),
          start = Offset(x, y - r * 2.1f),
          end = Offset(x, y + r * 2.1f),
          strokeWidth = 1.dp.toPx(),
        )
      }
    }
  }
}

@Composable
fun HoloTitleShield(
  compact: Boolean,
  modifier: Modifier = Modifier,
) {
  val shieldWidth = if (compact) 216.dp else 238.dp
  val shieldHeight = if (compact) 128.dp else 142.dp

  val infinite = rememberInfiniteTransition(label = "title_pulse")
  val starGlow by infinite.animateFloat(
    initialValue = 0.75f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(2200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "star_glow",
  )

  Box(
    modifier = modifier.size(width = shieldWidth, height = shieldHeight),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      val shieldPath = Path().apply {
        moveTo(w * 0.50f, h * 0.03f)
        lineTo(w * 0.63f, h * 0.11f)
        lineTo(w * 0.94f, h * 0.08f)
        quadraticTo(w * 0.90f, h * 0.54f, w * 0.85f, h * 0.80f)
        quadraticTo(w * 0.66f, h * 0.88f, w * 0.50f, h * 0.97f)
        quadraticTo(w * 0.34f, h * 0.88f, w * 0.15f, h * 0.80f)
        quadraticTo(w * 0.10f, h * 0.54f, w * 0.06f, h * 0.08f)
        lineTo(w * 0.37f, h * 0.11f)
        close()
      }

      // Outer glow
      drawPath(
        path = shieldPath,
        color = HoloCyan.copy(alpha = 0.24f * starGlow),
        style = Stroke(width = 8.dp.toPx(), join = StrokeJoin.Round),
      )

      // Shield fill
      drawPath(
        path = shieldPath,
        brush = Brush.verticalGradient(
          colors = listOf(
            Color(0xFF17264D),
            Color(0xFF0D1733),
            Color(0xFF081024),
          ),
        ),
      )

      // Inner cyan trim
      drawPath(
        path = shieldPath,
        color = HoloCyan.copy(alpha = 0.55f),
        style = Stroke(width = 5.dp.toPx(), join = StrokeJoin.Round),
      )

      // Outer gold beveled rim
      drawPath(
        path = shieldPath,
        brush = Brush.linearGradient(
          colors = listOf(IdolGoldHighlight, IdolGold, IdolGoldDeep, IdolGold),
        ),
        style = Stroke(width = 2.6.dp.toPx(), join = StrokeJoin.Round),
      )

      // Center Hololive prism flare between HOLO and TOWER
      val cx = w * 0.34f
      val cy = h * 0.48f
      val flareAlpha = 0.85f * starGlow
      drawCircle(
        color = HoloCyanBright.copy(alpha = flareAlpha * 0.45f),
        radius = 12.dp.toPx(),
        center = Offset(cx, cy),
      )
      drawLine(
        color = StarlightWhite.copy(alpha = flareAlpha),
        start = Offset(cx - 22.dp.toPx(), cy),
        end = Offset(cx + 22.dp.toPx(), cy),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = HoloCyanBright.copy(alpha = flareAlpha),
        start = Offset(cx, cy - 13.dp.toPx()),
        end = Offset(cx, cy + 13.dp.toPx()),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(top = 6.dp, bottom = 8.dp),
    ) {
      Text(
        text = stringResource(R.string.title_holo),
        style = TextStyle(
          fontFamily = CinzelFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = if (compact) 30.sp else 33.sp,
          letterSpacing = 3.sp,
          brush = Brush.verticalGradient(listOf(StarlightWhite, HoloCyanBright, Color(0xFF9AC5FF))),
          shadow = Shadow(color = Color(0xCC000000), offset = Offset(0f, 4f), blurRadius = 6f),
        ),
      )
      Text(
        text = stringResource(R.string.title_tower),
        style = TextStyle(
          fontFamily = CinzelFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = if (compact) 30.sp else 33.sp,
          letterSpacing = 2.5.sp,
          brush = Brush.verticalGradient(listOf(IdolGoldHighlight, StarlightWhite, HoloCyan)),
          shadow = Shadow(color = Color(0xCC000000), offset = Offset(0f, 4f), blurRadius = 6f),
        ),
      )
      Text(
        text = stringResource(R.string.subtitle_edition),
        style = MaterialTheme.typography.labelSmall.copy(
          color = IdolGoldHighlight,
          fontSize = 9.sp,
          letterSpacing = 1.6.sp,
        ),
      )
    }
  }
}

@Composable
fun OshiRankCrestBlock(
  handle: String,
  rankTitle: String,
  rating: Int,
  crest: OshiCrestPreset,
  compact: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val crestW = if (compact) 74.dp else 88.dp
  val crestH = if (compact) 98.dp else 116.dp

  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 4.dp, vertical = 2.dp)
      .testTag("oshi_crest_button"),
  ) {
    Box(
      modifier = Modifier.size(width = crestW, height = crestH),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Top sword/spire hilt
        drawLine(
          color = IdolGold,
          start = Offset(w * 0.50f, h * 0.03f),
          end = Offset(w * 0.50f, h * 0.14f),
          strokeWidth = 3.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawLine(
          color = StarlightWhite,
          start = Offset(w * 0.14f, h * 0.14f),
          end = Offset(w * 0.86f, h * 0.14f),
          strokeWidth = 3.5.dp.toPx(),
          cap = StrokeCap.Round,
        )

        // Side winged ribbons
        val leftWing = Path().apply {
          moveTo(w * 0.16f, h * 0.16f)
          lineTo(w * 0.04f, h * 0.25f)
          lineTo(w * 0.10f, h * 0.55f)
          lineTo(w * 0.22f, h * 0.48f)
          close()
        }
        val rightWing = Path().apply {
          moveTo(w * 0.84f, h * 0.16f)
          lineTo(w * 0.96f, h * 0.25f)
          lineTo(w * 0.90f, h * 0.55f)
          lineTo(w * 0.78f, h * 0.48f)
          close()
        }
        drawPath(leftWing, color = crest.primaryColor.copy(alpha = 0.85f))
        drawPath(rightWing, color = crest.primaryColor.copy(alpha = 0.85f))

        // Main heraldic banner body
        val banner = Path().apply {
          moveTo(w * 0.18f, h * 0.16f)
          lineTo(w * 0.82f, h * 0.16f)
          lineTo(w * 0.82f, h * 0.76f)
          lineTo(w * 0.50f, h * 0.96f)
          lineTo(w * 0.18f, h * 0.76f)
          close()
        }
        drawPath(
          path = banner,
          brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF1A1033), Color(0xFF0E1B3A), Color(0xFF090F24)),
          ),
        )
        drawPath(
          path = banner,
          color = crest.accentColor,
          style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round),
        )

        // Glowing central diamond / idol crystal
        val crystal = Path().apply {
          moveTo(w * 0.50f, h * 0.28f)
          lineTo(w * 0.65f, h * 0.48f)
          lineTo(w * 0.50f, h * 0.74f)
          lineTo(w * 0.35f, h * 0.48f)
          close()
        }
        drawPath(
          path = crystal,
          brush = Brush.verticalGradient(listOf(StarlightWhite, crest.primaryColor)),
        )
        drawPath(
          path = crystal,
          color = crest.accentColor,
          style = Stroke(width = 1.6.dp.toPx()),
        )
      }

      Text(
        text = crest.emblemGlyph,
        color = HoloMidnight,
        fontSize = if (compact) 16.sp else 19.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 4.dp),
      )
    }

    Spacer(modifier = Modifier.width(6.dp))

    Column {
      Text(
        text = handle,
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = CinzelFontFamily,
          color = StarlightWhite,
          fontSize = if (compact) 14.sp else 15.sp,
          shadow = Shadow(Color.Black, Offset(0f, 2f), 4f),
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = crest.unitTitle,
        style = MaterialTheme.typography.bodyMedium.copy(
          color = crest.primaryColor,
          fontWeight = FontWeight.SemiBold,
          shadow = Shadow(Color.Black, Offset(0f, 2f), 4f),
        ),
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = rankTitle,
        style = MaterialTheme.typography.titleLarge.copy(
          color = IdolGold,
          fontSize = if (compact) 19.sp else 22.sp,
          shadow = Shadow(Color(0xDD000000), Offset(0f, 3f), 5f),
        ),
      )
      Text(
        text = stringResource(R.string.rating_format, rating),
        style = MaterialTheme.typography.labelLarge.copy(
          color = StarlightWhite,
          fontSize = if (compact) 12.sp else 13.sp,
          shadow = Shadow(Color.Black, Offset(0f, 2f), 4f),
        ),
      )
    }
  }
}

@Composable
fun StageMenuDock(
  includeLeaderboard: Boolean,
  onCollection: () -> Unit,
  onHistory: () -> Unit,
  onSettings: () -> Unit,
  onLeaderboard: () -> Unit,
  onQuit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    // Crenellated battlement top edge inspired by Oaken Tower's castle parapet
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      repeat(5) { idx ->
        Box(
          modifier = Modifier
            .width(26.dp)
            .height(9.dp)
            .background(
              brush = Brush.verticalGradient(listOf(StageWoodLight, StageWoodMid)),
              shape = RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp),
            )
            .border(
              width = 1.dp,
              color = if (idx % 2 == 0) IdolGold.copy(alpha = 0.6f) else StageWoodDark,
              shape = RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp),
            ),
        )
      }
    }

    // Main framed stage-timber & dark-indigo dock body
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .shadow(12.dp, RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
        .background(
          brush = Brush.verticalGradient(
            colors = listOf(StageWoodMid, StageWoodDark, Color(0xFF2B1A12)),
          ),
          shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp),
        )
        .border(
          width = 2.dp,
          brush = Brush.verticalGradient(listOf(IdolGold.copy(alpha = 0.7f), StageWoodDark)),
          shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp),
        )
        .padding(horizontal = 10.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      StagePlankButton(
        label = stringResource(R.string.menu_collection),
        icon = Icons.Filled.CollectionsBookmark,
        iconTint = HoloCyanBright,
        testTag = "menu_collection_button",
        onClick = onCollection,
      )
      StagePlankButton(
        label = stringResource(R.string.menu_history),
        icon = Icons.Filled.History,
        iconTint = IdolGoldHighlight,
        testTag = "menu_history_button",
        onClick = onHistory,
      )
      StagePlankButton(
        label = stringResource(R.string.menu_settings),
        icon = Icons.Filled.Settings,
        iconTint = StarlightWhite,
        testTag = "menu_settings_button",
        onClick = onSettings,
      )
      if (includeLeaderboard) {
        StagePlankButton(
          label = stringResource(R.string.menu_leaderboard),
          icon = Icons.Filled.Leaderboard,
          iconTint = IdolGold,
          testTag = "menu_leaderboard_compact_button",
          onClick = onLeaderboard,
        )
      }
      StagePlankButton(
        label = stringResource(R.string.menu_quit),
        icon = Icons.AutoMirrored.Filled.ExitToApp,
        iconTint = SakuraPink,
        testTag = "menu_quit_button",
        onClick = onQuit,
      )
    }
  }
}

@Composable
fun StagePlankButton(
  label: String,
  icon: ImageVector?,
  iconTint: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.96f else 1f,
    animationSpec = spring(stiffness = 600f),
    label = "plank_scale",
  )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(48.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .shadow(4.dp, RoundedCornerShape(6.dp))
      .clip(RoundedCornerShape(6.dp))
      .background(
        brush = Brush.verticalGradient(
          colors = listOf(StageWoodPlank, StageWoodLight, StageWoodMid),
        ),
      )
      .border(
        width = 1.5.dp,
        brush = Brush.verticalGradient(
          colors = listOf(IdolGoldHighlight.copy(alpha = 0.65f), StageWoodDark),
        ),
        shape = RoundedCornerShape(6.dp),
      )
      .clickable(
        interactionSource = interactionSource,
        indication = androidx.compose.material3.ripple(color = HoloCyanBright),
        onClick = onClick,
      )
      .padding(horizontal = 10.dp)
      .testTag(testTag),
    contentAlignment = Alignment.CenterStart,
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(22.dp),
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.titleLarge.copy(
        fontSize = 16.sp,
        color = StarlightWhite,
        shadow = Shadow(Color(0xCC000000), Offset(0f, 2f), 4f),
      ),
      textAlign = TextAlign.Center,
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = if (icon != null) 22.dp else 0.dp),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun ModeHangingBanner(
  title: String,
  subtitle: String,
  isRanked: Boolean,
  bannerWidth: Dp,
  bannerHeight: Dp,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.95f else 1f,
    animationSpec = spring(stiffness = 500f),
    label = "banner_scale",
  )

  val swayTransition = rememberInfiniteTransition(label = "banner_sway")
  val swayAngle by swayTransition.animateFloat(
    initialValue = -0.9f,
    targetValue = 0.9f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = if (isRanked) 3400 else 3900, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "sway_angle",
  )

  val primaryTop = if (isRanked) IdolCrimson else CasualSapphire
  val primaryBottom = if (isRanked) IdolCrimsonDeep else CasualSapphireDeep
  val trimColor = if (isRanked) IdolGold else HoloCyanBright
  val glowColor = if (isRanked) IdolGold else HoloCyan

  Box(
    modifier = modifier
      .size(width = bannerWidth, height = bannerHeight + 44.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
        rotationZ = swayAngle
      }
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick,
      )
      .testTag(testTag),
    contentAlignment = Alignment.TopCenter,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val bannerTop = h * 0.10f
      val bannerBottom = h * 0.80f
      val notchY = h * 0.73f

      // Wooden/bronze flagpole running behind banner down into cliff
      drawLine(
        color = Color(0xFF472D1B),
        start = Offset(w * 0.50f, bannerTop - 6.dp.toPx()),
        end = Offset(w * 0.50f, h * 0.98f),
        strokeWidth = 5.dp.toPx(),
        cap = StrokeCap.Round,
      )

      // Top crossbar pole
      drawLine(
        color = trimColor,
        start = Offset(w * 0.04f, bannerTop),
        end = Offset(w * 0.96f, bannerTop),
        strokeWidth = 4.5.dp.toPx(),
        cap = StrokeCap.Round,
      )

      // Banner fabric body with swallowtail notch
      val fabricPath = Path().apply {
        moveTo(w * 0.10f, bannerTop)
        lineTo(w * 0.90f, bannerTop)
        lineTo(w * 0.90f, bannerBottom)
        lineTo(w * 0.50f, notchY)
        lineTo(w * 0.10f, bannerBottom)
        close()
      }

      // Outer subtle glow
      drawPath(
        path = fabricPath,
        color = glowColor.copy(alpha = 0.22f),
        style = Stroke(width = 7.dp.toPx(), join = StrokeJoin.Round),
      )

      // Fabric gradient fill
      drawPath(
        path = fabricPath,
        brush = Brush.verticalGradient(colors = listOf(primaryTop, primaryBottom)),
      )

      // Ornamental border
      drawPath(
        path = fabricPath,
        color = trimColor,
        style = Stroke(width = 2.6.dp.toPx(), join = StrokeJoin.Round),
      )

      // Inner filigree rectangle
      val insetX = w * 0.17f
      val insetRight = w * 0.83f
      val insetTop = bannerTop + 10.dp.toPx()
      val insetBottom = bannerBottom - 16.dp.toPx()
      val innerPath = Path().apply {
        moveTo(insetX, insetTop)
        lineTo(insetRight, insetTop)
        lineTo(insetRight, insetBottom)
        lineTo(w * 0.50f, notchY - 8.dp.toPx())
        lineTo(insetX, insetBottom)
        close()
      }
      drawPath(
        path = innerPath,
        color = trimColor.copy(alpha = 0.55f),
        style = Stroke(width = 1.2.dp.toPx()),
      )

      // Crown or Star crest above crossbar
      if (isRanked) {
        val crown = Path().apply {
          moveTo(w * 0.36f, bannerTop)
          lineTo(w * 0.33f, bannerTop - 13.dp.toPx())
          lineTo(w * 0.44f, bannerTop - 6.dp.toPx())
          lineTo(w * 0.50f, bannerTop - 18.dp.toPx())
          lineTo(w * 0.56f, bannerTop - 6.dp.toPx())
          lineTo(w * 0.67f, bannerTop - 13.dp.toPx())
          lineTo(w * 0.64f, bannerTop)
          close()
        }
        drawPath(crown, color = IdolGold)
        drawPath(crown, color = IdolGoldHighlight, style = Stroke(width = 1.2.dp.toPx()))
      } else {
        drawCircle(
          color = HoloCyanBright,
          radius = 7.dp.toPx(),
          center = Offset(w * 0.50f, bannerTop - 7.dp.toPx()),
        )
        drawCircle(
          color = StarlightWhite,
          radius = 3.5.dp.toPx(),
          center = Offset(w * 0.50f, bannerTop - 7.dp.toPx()),
        )
      }
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier
        .padding(top = bannerHeight * 0.33f)
        .padding(horizontal = 12.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.AutoAwesome,
        contentDescription = null,
        tint = trimColor.copy(alpha = 0.9f),
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium.copy(
          color = StarlightWhite,
          fontSize = if (bannerWidth < 130.dp) 18.sp else 21.sp,
          shadow = Shadow(Color(0xDD000000), Offset(0f, 3f), 5f),
        ),
        textAlign = TextAlign.Center,
        maxLines = 1,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall.copy(
          color = trimColor,
          fontSize = 10.sp,
          letterSpacing = 0.8.sp,
        ),
        textAlign = TextAlign.Center,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun QuickActionBadgesRow(
  onPatchNotes: () -> Unit,
  onCommunity: () -> Unit,
  onSquadBuilder: () -> Unit,
  onTrophies: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    QuickBadgeButton(
      icon = Icons.Filled.Description,
      tint = IdolGoldHighlight,
      bgTop = Color(0xFF3E352B),
      bgBottom = Color(0xFF231D17),
      contentDescription = stringResource(R.string.cd_patch_notes),
      testTag = "badge_patch_notes",
      onClick = onPatchNotes,
    )
    QuickBadgeButton(
      icon = Icons.Filled.Groups,
      tint = StarlightWhite,
      bgTop = Color(0xFF5C6CE8),
      bgBottom = Color(0xFF3A449E),
      contentDescription = stringResource(R.string.cd_community),
      testTag = "badge_community",
      onClick = onCommunity,
    )
    QuickBadgeButton(
      icon = Icons.Filled.Build,
      tint = HoloCyanBright,
      bgTop = Color(0xFF29384D),
      bgBottom = Color(0xFF17202E),
      contentDescription = stringResource(R.string.cd_deck_builder),
      testTag = "badge_squad_builder",
      onClick = onSquadBuilder,
    )
    QuickBadgeButton(
      icon = Icons.Filled.EmojiEvents,
      tint = IdolGold,
      bgTop = Color(0xFF6B427B),
      bgBottom = Color(0xFF43264F),
      contentDescription = stringResource(R.string.cd_achievements),
      testTag = "badge_trophies",
      onClick = onTrophies,
    )
  }
}

@Composable
private fun QuickBadgeButton(
  icon: ImageVector,
  tint: Color,
  bgTop: Color,
  bgBottom: Color,
  contentDescription: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .size(48.dp)
      .clickable(onClick = onClick)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .size(38.dp)
        .shadow(4.dp, RoundedCornerShape(8.dp))
        .clip(RoundedCornerShape(8.dp))
        .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
        .border(
          width = 1.4.dp,
          color = IdolGold.copy(alpha = 0.7f),
          shape = RoundedCornerShape(8.dp),
        ),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = tint,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
fun ServerVersionBadge(
  serverCode: String,
  versionLabel: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(8.dp))
      .clickable(onClick = onClick)
      .background(HoloMidnight.copy(alpha = 0.45f))
      .border(1.dp, HoloIndigoBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
      .padding(horizontal = 10.dp, vertical = 6.dp)
      .testTag("server_region_button"),
  ) {
    Text(
      text = stringResource(R.string.server_label, serverCode),
      style = MaterialTheme.typography.labelLarge.copy(
        color = StarlightWhite,
        fontSize = 12.sp,
        shadow = Shadow(Color.Black, Offset(0f, 1f), 3f),
      ),
    )
    Text(
      text = versionLabel,
      style = MaterialTheme.typography.labelSmall.copy(
        color = HoloCyanBright,
        fontSize = 11.sp,
        shadow = Shadow(Color.Black, Offset(0f, 1f), 3f),
      ),
    )
  }
}

@Composable
fun HoloPanelFrame(
  title: String,
  subtitle: String? = null,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(
    modifier = modifier
      .shadow(20.dp, RoundedCornerShape(16.dp))
      .clip(RoundedCornerShape(16.dp))
      .background(
        brush = Brush.verticalGradient(
          colors = listOf(HoloNavyElevated, HoloNavySurface, HoloMidnight),
        ),
      )
      .border(
        width = 2.dp,
        brush = Brush.linearGradient(listOf(HoloCyan, IdolGold, HoloCyan)),
        shape = RoundedCornerShape(16.dp),
      )
      .padding(16.dp),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(color = IdolGold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (subtitle != null) {
            Text(
              text = subtitle,
              style = MaterialTheme.typography.bodyMedium.copy(color = StarlightMuted),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(IdolCrimsonDeep.copy(alpha = 0.85f))
            .border(1.dp, IdolGold.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClose)
            .testTag("panel_close_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "✕",
            color = StarlightWhite,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
      Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        content()
      }
    }
  }
}

@Composable
fun TimberRivetFrame(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(
    modifier = modifier
      .shadow(10.dp, RoundedCornerShape(6.dp))
      .background(Color(0xE8171B26), RoundedCornerShape(6.dp))
      .border(
        width = 5.dp,
        brush = Brush.verticalGradient(listOf(StageWoodLight, StageWoodMid, StageWoodDark)),
        shape = RoundedCornerShape(6.dp),
      )
      .padding(6.dp),
  ) {
    content()
    val rivetModifier = Modifier
      .size(8.dp)
      .clip(RoundedCornerShape(2.dp))
      .background(Color(0xFF94A3B8))
      .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(2.dp))
    Box(modifier = rivetModifier.align(Alignment.TopStart))
    Box(modifier = rivetModifier.align(Alignment.TopEnd))
    Box(modifier = rivetModifier.align(Alignment.BottomStart))
    Box(modifier = rivetModifier.align(Alignment.BottomEnd))
  }
}

@Composable
fun TimberScrollbarDivider(scrollState: ScrollState) {
  Box(
    modifier = Modifier
      .width(12.dp)
      .fillMaxHeight()
      .background(Color(0xFF2A1C14))
      .border(1.dp, StageWoodDark),
    contentAlignment = Alignment.TopCenter,
  ) {
    val fraction = if (scrollState.maxValue > 0) {
      scrollState.value.toFloat() / scrollState.maxValue.toFloat()
    } else {
      0f
    }
    Column(modifier = Modifier.fillMaxSize().padding(2.dp)) {
      if (fraction > 0f) {
        Spacer(modifier = Modifier.weight(fraction.coerceAtLeast(0.01f)))
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(26.dp)
          .clip(RoundedCornerShape(3.dp))
          .background(StageWoodLight)
          .border(0.8.dp, IdolGold.copy(alpha = 0.5f), RoundedCornerShape(3.dp)),
      )
      if (fraction < 1f) {
        Spacer(modifier = Modifier.weight((1f - fraction).coerceAtLeast(0.01f)))
      }
    }
  }
}

