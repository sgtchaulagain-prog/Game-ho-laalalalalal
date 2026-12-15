package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.HoverboardSkin
import com.example.game.RunnerSkin
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldShadow
import com.example.ui.theme.CreamCard
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkTextDark
import com.example.ui.theme.SkyHorizonCyan
import com.example.ui.theme.SkyTopBlue
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ArcadePushButton(
  onClick: () -> Unit,
  faceColor: Color,
  shadowColor: Color,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  height: Dp = 56.dp,
  cornerRadius: Dp = 20.dp,
  contentColor: Color = Color.White,
  content: @Composable RowScope.() -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val activeFace = if (enabled) faceColor else Color(0xFFB5BDD4)
  val activeShadow = if (enabled) shadowColor else Color(0xFF7B85A3)
  val pressOffset = if (isPressed && enabled) 4.dp else 0.dp
  val shape = RoundedCornerShape(cornerRadius)

  Box(modifier = modifier.height(height + 5.dp)) {
    // 3D bottom lip
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(height)
          .align(Alignment.BottomCenter)
          .clip(shape)
          .background(activeShadow)
          .border(2.5.dp, InkOutline, shape)
    )

    // Top tactile face
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(height)
          .offset(y = pressOffset)
          .clip(shape)
          .background(activeFace)
          .border(2.5.dp, InkOutline, shape)
          .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = ripple(color = Color.White),
            onClick = onClick,
          ),
      contentAlignment = Alignment.Center,
    ) {
      // Glossy top highlight strip
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .height(6.dp)
            .align(Alignment.TopCenter)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = if (enabled) 0.30f else 0.12f))
      )
      Row(
        modifier = Modifier.padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        androidx.compose.runtime.CompositionLocalProvider(
          androidx.compose.material3.LocalContentColor provides contentColor
        ) {
          content()
        }
      }
    }
  }
}

@Composable
fun CartoonPanel(
  modifier: Modifier = Modifier,
  containerColor: Color = CreamCard,
  lipColor: Color = Color(0xFFD5CCB5),
  cornerRadius: Dp = 24.dp,
  content: @Composable BoxScope.() -> Unit,
) {
  val shape = RoundedCornerShape(cornerRadius)
  Box(modifier = modifier.padding(bottom = 5.dp)) {
    // Drop lip
    Box(
      modifier =
        Modifier.matchParentSize()
          .offset(y = 5.dp)
          .clip(shape)
          .background(lipColor)
          .border(2.5.dp, InkOutline, shape)
    )
    // Main panel
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .clip(shape)
          .background(containerColor)
          .border(2.5.dp, InkOutline, shape),
      content = content,
    )
  }
}

@Composable
fun StatPill(
  icon: ImageVector,
  iconTint: Color,
  text: String,
  testTag: String,
  backgroundColor: Color = CreamCard,
  textColor: Color = InkTextDark,
) {
  Surface(
    modifier = Modifier.testTag(testTag),
    color = backgroundColor,
    shape = CircleShape,
    border = BorderStroke(2.5.dp, InkOutline),
    shadowElevation = 4.dp,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = textColor,
      )
    }
  }
}

@Composable
fun StickerBadge(
  text: String,
  backgroundColor: Color,
  textColor: Color = InkTextDark,
  tiltDegrees: Float = -3f,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.graphicsLayer { rotationZ = tiltDegrees },
    color = backgroundColor,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(2.dp, InkOutline),
    shadowElevation = 3.dp,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = textColor,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun HomeSceneBackdrop(
  runner: RunnerSkin,
  board: HoverboardSkin,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "home_scene")
  val animPhase by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 6.28318f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 3600, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "phase",
    )

  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.44f

    // Sunny sky gradient
    drawRect(
      brush =
        Brush.verticalGradient(
          listOf(SkyTopBlue, SkyHorizonCyan, Color(0xFFFFF3B0)),
          startY = 0f,
          endY = horizonY + 40f,
        ),
      size = Size(w, horizonY + 40f),
    )

    // Drifting cartoon clouds
    val cloudDrift = ((animPhase / 6.28318f) * w * 0.35f)
    for (i in 0..3) {
      val cx = ((i * w * 0.34f + cloudDrift) % (w + 180f)) - 90f
      val cy = h * (0.11f + (i % 2) * 0.08f)
      drawCircle(Color.White.copy(alpha = 0.92f), radius = 34f, center = Offset(cx, cy))
      drawCircle(Color.White.copy(alpha = 0.92f), radius = 26f, center = Offset(cx - 26f, cy + 8f))
      drawCircle(Color.White.copy(alpha = 0.92f), radius = 24f, center = Offset(cx + 28f, cy + 9f))
    }

    // Colorful cartoon buildings on horizon
    val bColors =
      listOf(
        Color(0xFFFF7A59),
        Color(0xFF42A5F5),
        Color(0xFFFFCA28),
        Color(0xFFAB47BC),
        Color(0xFF26C6DA),
        Color(0xFF66BB6A),
      )
    val bw = w / bColors.size
    for (i in bColors.indices) {
      val bh = h * (0.10f + (i % 3) * 0.045f)
      val bx = i * bw
      drawRoundRect(
        color = bColors[i],
        topLeft = Offset(bx + 4f, horizonY - bh),
        size = Size(bw - 8f, bh + 18f),
        cornerRadius = CornerRadius(10f, 10f),
      )
      drawRoundRect(
        color = InkOutline,
        topLeft = Offset(bx + 4f, horizonY - bh),
        size = Size(bw - 8f, bh + 18f),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 4f),
      )
    }

    // Green grassy embankment & gravel track bed
    drawRect(
      color = Color(0xFF53C947),
      topLeft = Offset(0f, horizonY),
      size = Size(w, h - horizonY),
    )

    val trackPath =
      Path().apply {
        moveTo(w * 0.34f, horizonY)
        lineTo(w * 0.66f, horizonY)
        lineTo(w * 1.06f, h)
        lineTo(-w * 0.06f, h)
        close()
      }
    drawPath(trackPath, Color(0xFF7D8597))
    drawPath(trackPath, InkOutline, style = Stroke(width = 5f))

    // Ties & rails
    for (row in 1..10) {
      val t = row / 10f
      val y = horizonY + (h - horizonY) * (t * t)
      val halfW = w * (0.14f + 0.42f * (t * t))
      drawLine(
        color = Color(0xFF6E4726),
        start = Offset(w * 0.5f - halfW, y),
        end = Offset(w * 0.5f + halfW, y),
        strokeWidth = 4f + 10f * t,
        cap = StrokeCap.Round,
      )
    }

    for (lane in listOf(-0.32f, 0f, 0.32f)) {
      for (r in listOf(-0.08f, 0.08f)) {
        val topX = w * 0.5f + (lane + r) * w * 0.42f
        val botX = w * 0.5f + (lane + r) * w * 1.45f
        drawLine(
          color = Color(0xFFE6ECF5),
          start = Offset(topX, horizonY),
          end = Offset(botX, h),
          strokeWidth = 5f,
        )
      }
    }

    // Parked colorful cartoon train on right track
    val trainLeft = w * 0.64f
    val trainTop = horizonY - h * 0.04f
    val trainW = w * 0.25f
    val trainH = h * 0.16f
    drawRoundRect(
      color = Color(0xFFFF595E),
      topLeft = Offset(trainLeft, trainTop),
      size = Size(trainW, trainH),
      cornerRadius = CornerRadius(18f, 18f),
    )
    drawRoundRect(
      color = InkOutline,
      topLeft = Offset(trainLeft, trainTop),
      size = Size(trainW, trainH),
      cornerRadius = CornerRadius(18f, 18f),
      style = Stroke(width = 5f),
    )
    drawRoundRect(
      color = Color(0xFF1B2A4A),
      topLeft = Offset(trainLeft + trainW * 0.15f, trainTop + trainH * 0.16f),
      size = Size(trainW * 0.70f, trainH * 0.34f),
      cornerRadius = CornerRadius(10f, 10f),
    )
    drawCircle(
      color = CoinGold,
      radius = 10f,
      center = Offset(trainLeft + trainW * 0.26f, trainTop + trainH * 0.76f),
    )
    drawCircle(
      color = CoinGold,
      radius = 10f,
      center = Offset(trainLeft + trainW * 0.74f, trainTop + trainH * 0.76f),
    )

    // Floating spinning coins on left track
    for (c in 0..2) {
      val cy = horizonY + h * (0.09f + c * 0.055f) + sin(animPhase + c) * 6f
      val cx = w * (0.28f - c * 0.04f)
      val cr = 14f + c * 4f
      val spinW = cr * (0.45f + 0.55f * abs(cos(animPhase + c)))
      drawOval(
        color = CoinGoldShadow,
        topLeft = Offset(cx - spinW, cy - cr),
        size = Size(spinW * 2f, cr * 2f),
      )
      drawOval(
        color = CoinGold,
        topLeft = Offset(cx - spinW * 0.8f, cy - cr * 0.8f),
        size = Size(spinW * 1.6f, cr * 1.6f),
      )
      drawOval(
        color = InkOutline,
        topLeft = Offset(cx - spinW, cy - cr),
        size = Size(spinW * 2f, cr * 2f),
        style = Stroke(width = 3f),
      )
    }

    // Center hero character preview bobbing on hoverboard!
    val bob = sin(animPhase * 2f) * 9f
    val charX = w * 0.5f
    val charY = h * 0.65f + bob

    // Drop shadow
    drawOval(
      color = InkOutline.copy(alpha = 0.28f),
      topLeft = Offset(charX - 66f, h * 0.65f + 8f),
      size = Size(132f, 28f),
    )

    // Hoverboard under character
    drawRoundRect(
      color = board.deckColor,
      topLeft = Offset(charX - 64f, charY - 6f),
      size = Size(128f, 24f),
      cornerRadius = CornerRadius(12f, 12f),
    )
    drawRoundRect(
      color = board.glowColor,
      topLeft = Offset(charX - 54f, charY),
      size = Size(108f, 10f),
      cornerRadius = CornerRadius(6f, 6f),
    )
    drawRoundRect(
      color = InkOutline,
      topLeft = Offset(charX - 64f, charY - 6f),
      size = Size(128f, 24f),
      cornerRadius = CornerRadius(12f, 12f),
      style = Stroke(width = 4.5f),
    )

    // Legs
    drawLine(
      color = InkOutline,
      start = Offset(charX - 16f, charY - 48f),
      end = Offset(charX - 20f, charY - 8f),
      strokeWidth = 18f,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = InkOutline,
      start = Offset(charX + 16f, charY - 48f),
      end = Offset(charX + 20f, charY - 8f),
      strokeWidth = 18f,
      cap = StrokeCap.Round,
    )

    // Jacket torso with bold cartoon outline
    drawRoundRect(
      color = runner.jacketColor,
      topLeft = Offset(charX - 32f, charY - 116f),
      size = Size(64f, 70f),
      cornerRadius = CornerRadius(18f, 18f),
    )
    drawRoundRect(
      color = InkOutline,
      topLeft = Offset(charX - 32f, charY - 116f),
      size = Size(64f, 70f),
      cornerRadius = CornerRadius(18f, 18f),
      style = Stroke(width = 5f),
    )
    drawRoundRect(
      color = runner.accentColor,
      topLeft = Offset(charX - 15f, charY - 102f),
      size = Size(30f, 34f),
      cornerRadius = CornerRadius(8f, 8f),
    )

    // Arms waving cheerfully
    val wave = sin(animPhase * 2f) * 10f
    drawLine(
      color = runner.jacketColor,
      start = Offset(charX - 30f, charY - 102f),
      end = Offset(charX - 54f, charY - 72f + wave),
      strokeWidth = 16f,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = runner.jacketColor,
      start = Offset(charX + 30f, charY - 102f),
      end = Offset(charX + 54f, charY - 122f - wave),
      strokeWidth = 16f,
      cap = StrokeCap.Round,
    )

    // Cartoon head & cap
    drawCircle(color = Color(0xFFFFD8B8), radius = 28f, center = Offset(charX, charY - 142f))
    drawCircle(
      color = InkOutline,
      radius = 28f,
      center = Offset(charX, charY - 142f),
      style = Stroke(width = 5f),
    )
    // Eyes
    drawCircle(color = InkOutline, radius = 4f, center = Offset(charX - 9f, charY - 144f))
    drawCircle(color = InkOutline, radius = 4f, center = Offset(charX + 9f, charY - 144f))
    // Cap
    drawRoundRect(
      color = runner.helmetColor,
      topLeft = Offset(charX - 28f, charY - 172f),
      size = Size(56f, 22f),
      cornerRadius = CornerRadius(12f, 12f),
    )
    drawRoundRect(
      color = runner.accentColor,
      topLeft = Offset(charX - 22f, charY - 158f),
      size = Size(54f, 10f),
      cornerRadius = CornerRadius(5f, 5f),
    )
    drawRoundRect(
      color = InkOutline,
      topLeft = Offset(charX - 28f, charY - 172f),
      size = Size(56f, 22f),
      cornerRadius = CornerRadius(12f, 12f),
      style = Stroke(width = 4.5f),
    )
  }
}
