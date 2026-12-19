package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class BracketCorner {
  TOP_LEFT,
  TOP_RIGHT,
  BOTTOM_LEFT,
  BOTTOM_RIGHT,
}

@Composable
fun AngelWingGraphic(
  flipHorizontal: Boolean,
  modifier: Modifier = Modifier,
  outlineColor: Color = Color(0xFF5D89B8),
  shadeColor: Color = Color(0xFFCDE5FA),
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    withTransform({
      if (flipHorizontal) {
        scale(scaleX = -1f, scaleY = 1f, pivot = Offset(w / 2f, h / 2f))
      }
    }) {
      // Lower feather layer
      val wingPath = Path().apply {
        moveTo(w * 0.96f, h * 0.72f)
        cubicTo(w * 0.70f, h * 0.96f, w * 0.34f, h * 0.92f, w * 0.18f, h * 0.72f)
        cubicTo(w * 0.32f, h * 0.68f, w * 0.24f, h * 0.56f, w * 0.10f, h * 0.52f)
        cubicTo(w * 0.26f, h * 0.44f, w * 0.18f, h * 0.28f, w * 0.04f, h * 0.14f)
        cubicTo(w * 0.32f, h * 0.08f, w * 0.72f, h * 0.26f, w * 0.96f, h * 0.54f)
        close()
      }

      drawPath(
        path = wingPath,
        brush = Brush.verticalGradient(
          colors = listOf(Color(0xFFFFFFFF), shadeColor),
        ),
      )

      // Inner feather separation lines
      val feather1 = Path().apply {
        moveTo(w * 0.20f, h * 0.30f)
        quadraticTo(w * 0.50f, h * 0.36f, w * 0.74f, h * 0.56f)
      }
      val feather2 = Path().apply {
        moveTo(w * 0.24f, h * 0.55f)
        quadraticTo(w * 0.48f, h * 0.58f, w * 0.68f, h * 0.70f)
      }
      drawPath(feather1, color = outlineColor.copy(alpha = 0.55f), style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round))
      drawPath(feather2, color = outlineColor.copy(alpha = 0.48f), style = Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round))

      drawPath(
        path = wingPath,
        color = outlineColor,
        style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round),
      )
    }
  }
}

@Composable
fun CrownMedallionBadge(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    // Two pink swallowtail ribbon tails beneath medallion
    val leftTail = Path().apply {
      moveTo(w * 0.34f, h * 0.56f)
      lineTo(w * 0.14f, h * 0.95f)
      lineTo(w * 0.32f, h * 0.87f)
      lineTo(w * 0.44f, h * 0.97f)
      lineTo(w * 0.50f, h * 0.60f)
      close()
    }
    val rightTail = Path().apply {
      moveTo(w * 0.66f, h * 0.56f)
      lineTo(w * 0.86f, h * 0.95f)
      lineTo(w * 0.68f, h * 0.87f)
      lineTo(w * 0.56f, h * 0.97f)
      lineTo(w * 0.50f, h * 0.60f)
      close()
    }
    drawPath(leftTail, Brush.verticalGradient(listOf(Color(0xFFFFA8C2), Color(0xFFE86A92))))
    drawPath(leftTail, Color(0xFF9E3A5C), style = Stroke(width = 1.1.dp.toPx(), join = StrokeJoin.Round))
    drawPath(rightTail, Brush.verticalGradient(listOf(Color(0xFFFFA8C2), Color(0xFFE86A92))))
    drawPath(rightTail, Color(0xFF9E3A5C), style = Stroke(width = 1.1.dp.toPx(), join = StrokeJoin.Round))

    // Circular gold rosette medallion
    val center = Offset(w * 0.50f, h * 0.40f)
    val outerR = w * 0.38f
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color(0xFFFFF7D1), Color(0xFFFFCF5C), Color(0xFFC98B2B)),
        center = Offset(center.x - outerR * 0.25f, center.y - outerR * 0.25f),
      ),
      radius = outerR,
      center = center,
    )
    drawCircle(
      color = Color(0xFF8C5B1A),
      radius = outerR,
      center = center,
      style = Stroke(width = 1.4.dp.toPx()),
    )
    drawCircle(
      brush = Brush.verticalGradient(listOf(Color(0xFFFFE594), Color(0xFFEAB348))),
      radius = outerR * 0.78f,
      center = center,
    )
    drawCircle(
      color = Color(0xFFB77B1E).copy(alpha = 0.7f),
      radius = outerR * 0.78f,
      center = center,
      style = Stroke(width = 1.dp.toPx()),
    )

    // Tiny crown silhouette inside medallion
    val cw = outerR * 1.05f
    val ch = outerR * 0.72f
    val cx = center.x
    val cy = center.y + ch * 0.14f
    val crown = Path().apply {
      moveTo(cx - cw * 0.44f, cy + ch * 0.30f)
      lineTo(cx - cw * 0.52f, cy - ch * 0.25f)
      lineTo(cx - cw * 0.18f, cy + ch * 0.02f)
      lineTo(cx, cy - ch * 0.44f)
      lineTo(cx + cw * 0.18f, cy + ch * 0.02f)
      lineTo(cx + cw * 0.52f, cy - ch * 0.25f)
      lineTo(cx + cw * 0.44f, cy + ch * 0.30f)
      close()
    }
    drawPath(crown, Color(0xFF8C5B1A))
    drawPath(crown, Color(0xFFFFF8D6), style = Stroke(width = 0.8.dp.toPx(), join = StrokeJoin.Round))
  }
}

@Composable
fun GoldSparkleStar(
  modifier: Modifier = Modifier,
  fillTop: Color = Color(0xFFFFF5B8),
  fillBottom: Color = Color(0xFFF5B73B),
  outlineColor: Color = Color(0xFF8C5B1A),
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val outerR = minOf(w, h) * 0.46f
    val innerR = outerR * 0.46f
    val path = Path().apply {
      for (i in 0 until 10) {
        val angle = (-PI / 2.0) + (i * PI / 5.0)
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + (cos(angle) * r).toFloat()
        val y = cy + (sin(angle) * r).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
      }
      close()
    }
    drawPath(path, Brush.verticalGradient(listOf(fillTop, fillBottom)))
    drawPath(path, outlineColor, style = Stroke(width = 1.1.dp.toPx(), join = StrokeJoin.Round))
  }
}

@Composable
fun EmptySlotStarOutline(
  modifier: Modifier = Modifier,
  strokeColor: Color = Color(0xFF7B95B2),
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val outerR = minOf(w, h) * 0.45f
    val innerR = outerR * 0.48f
    val path = Path().apply {
      for (i in 0 until 10) {
        val angle = (-PI / 2.0) + (i * PI / 5.0)
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + (cos(angle) * r).toFloat()
        val y = cy + (sin(angle) * r).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
      }
      close()
    }
    drawPath(path, color = Color(0xFFBCCEE0))
    drawPath(path, color = strokeColor, style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round))
  }
}

@Composable
fun RadiantSunGraphic(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val coreR = minOf(w, h) * 0.25f

    // 8 radiant rays
    for (i in 0 until 8) {
      val angle = i * PI / 4.0
      val rayLen = if (i % 2 == 0) minOf(w, h) * 0.46f else minOf(w, h) * 0.39f
      val spread = 0.20
      val tipX = cx + (cos(angle) * rayLen).toFloat()
      val tipY = cy + (sin(angle) * rayLen).toFloat()
      val base1X = cx + (cos(angle - spread) * (coreR * 1.12f)).toFloat()
      val base1Y = cy + (sin(angle - spread) * (coreR * 1.12f)).toFloat()
      val base2X = cx + (cos(angle + spread) * (coreR * 1.12f)).toFloat()
      val base2Y = cy + (sin(angle + spread) * (coreR * 1.12f)).toFloat()
      val rayPath = Path().apply {
        moveTo(base1X, base1Y)
        lineTo(tipX, tipY)
        lineTo(base2X, base2Y)
        close()
      }
      drawPath(rayPath, Color(0xFFFBBF24))
      drawPath(rayPath, Color(0xFFD97706), style = Stroke(width = 0.8.dp.toPx(), join = StrokeJoin.Round))
    }

    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color(0xFFFFFCE0), Color(0xFFFCD34D), Color(0xFFF59E0B)),
        center = Offset(cx - coreR * 0.25f, cy - coreR * 0.25f),
      ),
      radius = coreR,
      center = Offset(cx, cy),
    )
    drawCircle(
      color = Color(0xFFD97706),
      radius = coreR,
      center = Offset(cx, cy),
      style = Stroke(width = 1.dp.toPx()),
    )
  }
}

@Composable
fun SmallBookmarkFlag(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val flag = Path().apply {
      moveTo(0f, 0f)
      lineTo(w, 0f)
      lineTo(w, h)
      lineTo(w * 0.50f, h * 0.72f)
      lineTo(0f, h)
      close()
    }
    drawPath(flag, color)
    drawPath(flag, Color.White.copy(alpha = 0.55f), style = Stroke(width = 0.8.dp.toPx()))
  }
}

@Composable
fun CornerBracketOrnament(
  corner: BracketCorner,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    withTransform({
      when (corner) {
        BracketCorner.TOP_LEFT -> Unit
        BracketCorner.TOP_RIGHT -> scale(-1f, 1f, Offset(w / 2f, h / 2f))
        BracketCorner.BOTTOM_LEFT -> scale(1f, -1f, Offset(w / 2f, h / 2f))
        BracketCorner.BOTTOM_RIGHT -> scale(-1f, -1f, Offset(w / 2f, h / 2f))
      }
    }) {
      val bracket = Path().apply {
        moveTo(0f, 0f)
        lineTo(w, 0f)
        quadraticTo(w * 0.90f, h * 0.26f, w * 0.62f, h * 0.28f)
        lineTo(w * 0.42f, h * 0.28f)
        quadraticTo(w * 0.28f, h * 0.30f, w * 0.28f, h * 0.44f)
        lineTo(w * 0.28f, h * 0.64f)
        quadraticTo(w * 0.24f, h * 0.92f, 0f, h)
        close()
      }
      drawPath(bracket, Brush.linearGradient(listOf(Color(0xFFFFF0B8), Color(0xFFE0AE4F), Color(0xFFB07822))))
      drawPath(bracket, Color(0xFF6B4212), style = Stroke(width = 1.35.dp.toPx(), join = StrokeJoin.Round))
      drawCircle(Color(0xFFFFF6CE), radius = minOf(w, h) * 0.09f, center = Offset(w * 0.18f, h * 0.18f))
    }
  }
}

@Composable
fun GoldTwistedRope(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    drawLine(
      color = Color(0xFFB08030),
      start = Offset(w / 2f, 0f),
      end = Offset(w / 2f, h),
      strokeWidth = w * 0.8f,
    )
    val segments = (h / 4.dp.toPx()).toInt().coerceAtLeast(2)
    val step = h / segments
    for (i in 0 until segments) {
      drawLine(
        color = if (i % 2 == 0) Color(0xFFFFE7A3) else Color(0xFFD4A24B),
        start = Offset(w * 0.1f, i * step),
        end = Offset(w * 0.9f, (i + 0.6f) * step),
        strokeWidth = 1.2.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }
  }
}

@Composable
fun SparkleGlint(
  modifier: Modifier = Modifier,
  color: Color = Color.White,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val star = Path().apply {
      moveTo(cx, 0f)
      quadraticTo(cx, cy, w, cy)
      quadraticTo(cx, cy, cx, h)
      quadraticTo(cx, cy, 0f, cy)
      quadraticTo(cx, cy, cx, 0f)
      close()
    }
    drawPath(star, color)
  }
}

@Composable
fun GoldCoinGraphic(
  modifier: Modifier = Modifier,
  showInnerRing: Boolean = true,
) {
  Canvas(modifier = modifier) {
    val r = minOf(size.width, size.height) * 0.46f
    val c = Offset(size.width / 2f, size.height / 2f)
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color(0xFFFFF5B5), Color(0xFFF5B832), Color(0xFFB87414)),
        center = Offset(c.x - r * 0.25f, c.y - r * 0.28f),
      ),
      radius = r,
      center = c,
    )
    drawCircle(Color(0xFF8C5310), radius = r, center = c, style = Stroke(width = 1.2.dp.toPx()))
    if (showInnerRing) {
      drawCircle(Color(0xFFFFE58F).copy(alpha = 0.85f), radius = r * 0.66f, center = c, style = Stroke(width = 1.dp.toPx()))
    }
  }
}

@Composable
fun GoldPouchBadge(
  goldText: String,
  fontSize: TextUnit = 13.sp,
  sizeDp: Dp = 44.dp,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.size(sizeDp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Top tied pouch ruffle
      val ruffle = Path().apply {
        moveTo(w * 0.34f, h * 0.26f)
        lineTo(w * 0.28f, h * 0.08f)
        lineTo(w * 0.43f, h * 0.16f)
        lineTo(w * 0.50f, h * 0.04f)
        lineTo(w * 0.57f, h * 0.16f)
        lineTo(w * 0.72f, h * 0.08f)
        lineTo(w * 0.66f, h * 0.26f)
        close()
      }
      drawPath(ruffle, Brush.verticalGradient(listOf(Color(0xFFEEC578), Color(0xFFC28E3B))))
      drawPath(ruffle, Color(0xFF7B4F19), style = Stroke(width = 1.3.dp.toPx(), join = StrokeJoin.Round))

      // Bag body
      val body = Path().apply {
        moveTo(w * 0.34f, h * 0.27f)
        cubicTo(w * 0.08f, h * 0.48f, w * 0.06f, h * 0.88f, w * 0.30f, h * 0.94f)
        lineTo(w * 0.70f, h * 0.94f)
        cubicTo(w * 0.94f, h * 0.88f, w * 0.92f, h * 0.48f, w * 0.66f, h * 0.27f)
        close()
      }
      drawPath(
        body,
        Brush.verticalGradient(listOf(Color(0xFFF6D58F), Color(0xFFD5A14B), Color(0xFFB37929))),
      )
      drawPath(body, Color(0xFF7B4F19), style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round))

      // Drawstring neck band
      drawRoundRect(
        color = Color(0xFF9E6220),
        topLeft = Offset(w * 0.31f, h * 0.24f),
        size = Size(w * 0.38f, h * 0.07f),
        cornerRadius = CornerRadius(3.dp.toPx()),
      )
    }

    Text(
      text = goldText,
      color = Color(0xFF4A2C0A),
      fontSize = fontSize,
      fontWeight = FontWeight.ExtraBold,
      modifier = Modifier.align(Alignment.BottomCenter).size(width = sizeDp, height = sizeDp * 0.56f),
      textAlign = androidx.compose.ui.text.style.TextAlign.Center,
      maxLines = 1,
    )
  }
}

@Composable
fun DicePairGraphic(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    fun drawDie(left: Float, top: Float, s: Float, deg: Float, pips: List<Pair<Float, Float>>) {
      withTransform({
        rotate(degrees = deg, pivot = Offset(left + s / 2f, top + s / 2f))
      }) {
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE5EDF8))),
          topLeft = Offset(left, top),
          size = Size(s, s),
          cornerRadius = CornerRadius(s * 0.2f),
        )
        drawRoundRect(
          color = Color(0xFF6B7F9E),
          topLeft = Offset(left, top),
          size = Size(s, s),
          cornerRadius = CornerRadius(s * 0.2f),
          style = Stroke(width = 1.2.dp.toPx()),
        )
        pips.forEach { (px, py) ->
          drawCircle(
            color = Color(0xFF334155),
            radius = s * 0.10f,
            center = Offset(left + s * px, top + s * py),
          )
        }
      }
    }

    drawDie(
      left = w * 0.08f,
      top = h * 0.18f,
      s = minOf(w, h) * 0.62f,
      deg = -14f,
      pips = listOf(0.28f to 0.28f, 0.50f to 0.50f, 0.72f to 0.72f),
    )
    drawDie(
      left = w * 0.44f,
      top = h * 0.08f,
      s = minOf(w, h) * 0.62f,
      deg = 12f,
      pips = listOf(0.28f to 0.28f, 0.72f to 0.28f, 0.28f to 0.72f, 0.72f to 0.72f, 0.50f to 0.50f),
    )
  }
}
