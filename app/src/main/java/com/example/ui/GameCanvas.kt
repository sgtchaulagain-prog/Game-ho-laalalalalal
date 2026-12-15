package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.CoinEntity
import com.example.game.GameEngine
import com.example.game.HoverboardSkin
import com.example.game.ObstacleEntity
import com.example.game.ObstacleType
import com.example.game.PowerUpEntity
import com.example.game.RunnerSkin
import com.example.ui.theme.AmberCoin
import com.example.ui.theme.BoostMint
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GraffitiGold
import com.example.ui.theme.MidnightMetro
import com.example.ui.theme.SignalMagenta
import com.example.ui.theme.TrackSteel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private data class ProjectedPoint(val x: Float, val y: Float, val scale: Float)

@Composable
fun GameCanvas(
  engine: GameEngine,
  frameTick: Long,
  runnerSkin: RunnerSkin,
  boardSkin: HoverboardSkin,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.fillMaxSize()) {
    // Consume frameTick so Compose invalidates cleanly each frame
    @Suppress("UNUSED_VARIABLE") val tick = frameTick

    val w = size.width
    val h = size.height
    val horizonY = h * 0.25f
    val groundBottomY = h * 0.91f
    val laneWidthBottom = w * 0.285f

    // Screen shake offset
    val shakeIntensity =
      if (engine.screenShakeTimer > 0f) (engine.screenShakeTimer * 22f).coerceAtMost(14f) else 0f
    val shakeX = if (shakeIntensity > 0f) sin(engine.runAnimTime * 55f) * shakeIntensity else 0f
    val shakeY = if (shakeIntensity > 0f) cos(engine.runAnimTime * 48f) * shakeIntensity else 0f

    fun project(laneX: Float, worldY: Float, worldZ: Float): ProjectedPoint {
      val clampedZ = max(-4.5f, worldZ)
      val focal = 10.5f
      val scale = (focal / (focal + clampedZ)).coerceIn(0.04f, 1.85f)
      val x = w * 0.5f + laneX * laneWidthBottom * scale + shakeX
      val baseGroundY = horizonY + (groundBottomY - horizonY) * scale
      val y = baseGroundY - worldY * (h * 0.145f) * scale + shakeY
      return ProjectedPoint(x, y, scale)
    }

    val zoneIndex = (engine.distanceMetersFloat.toInt() / 320) % 3

    // 1. Sky / Tunnel backdrop
    drawAtmosphere(w, h, horizonY, zoneIndex, engine.distanceMetersFloat)

    // 2. Track bed, sleepers, rails, neon shoulders, and tunnel arches
    drawTrackAndEnvironment(
      w = w,
      h = h,
      horizonY = horizonY,
      zoneIndex = zoneIndex,
      distance = engine.distanceMetersFloat,
      project = ::project,
    )

    // 3. Express train lane warnings near horizon
    drawExpressWarnings(engine, ::project)

    // 4. Depth-sorted world objects (obstacles, coins, power-ups) back-to-front
    val drawItems = ArrayList<Pair<Float, () -> Unit>>(engine.obstacles.size + engine.coins.size + engine.powerUps.size)

    for (obs in engine.obstacles) {
      if (obs.hitIgnored) continue
      val sortZ = obs.z + obs.type.lengthZ * 0.5f
      drawItems +=
        sortZ to { drawObstacle(obs, engine.runAnimTime, ::project) }
    }

    for (coin in engine.coins) {
      if (coin.collected) continue
      drawItems += coin.z to { drawCoin(coin, engine.runAnimTime, ::project) }
    }

    for (pu in engine.powerUps) {
      if (pu.collected) continue
      drawItems += pu.z to { drawPowerUp(pu, engine.runAnimTime, ::project) }
    }

    drawItems.sortByDescending { it.first }
    for (item in drawItems) {
      item.second()
    }

    // 5. Runner shadow & character
    drawRunner(
      engine = engine,
      runner = runnerSkin,
      board = boardSkin,
      project = ::project,
    )

    // 6. Chasing Metro Warden when alerted
    if (engine.wardenChaseTimer > 0f) {
      drawWardenChaser(engine, ::project)
    }

    // 7. Particles
    for (p in engine.particles) {
      val pt = project(p.xNorm, p.y, p.z)
      val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
      drawCircle(
        color = Color(p.colorHex).copy(alpha = alpha),
        radius = p.sizeDp * pt.scale * density * 0.45f,
        center = Offset(pt.x, pt.y),
      )
    }
  }
}

private fun DrawScope.drawAtmosphere(
  w: Float,
  h: Float,
  horizonY: Float,
  zoneIndex: Int,
  distance: Float,
) {
  val skyTop =
    when (zoneIndex) {
      0 -> Color(0xFF1A96FF)
      1 -> Color(0xFFFF7A45)
      else -> Color(0xFF2843A6)
    }
  val skyHorizon =
    when (zoneIndex) {
      0 -> Color(0xFF8BE8FF)
      1 -> Color(0xFFFFD166)
      else -> Color(0xFF56CFE1)
    }

  drawRect(
    brush = Brush.verticalGradient(listOf(skyTop, skyHorizon), startY = 0f, endY = horizonY + 40f),
    size = Size(w, horizonY + 40f),
  )

  // Soft fluffy cartoon clouds
  for (c in 0..3) {
    val cx = ((c * w * 0.30f + distance * 0.6f) % (w + 140f)) - 70f
    val cy = h * (0.08f + (c % 2) * 0.055f)
    drawCircle(Color.White.copy(alpha = 0.85f), radius = 24f, center = Offset(cx, cy))
    drawCircle(Color.White.copy(alpha = 0.85f), radius = 18f, center = Offset(cx - 20f, cy + 5f))
    drawCircle(Color.White.copy(alpha = 0.85f), radius = 17f, center = Offset(cx + 20f, cy + 6f))
  }

  // Cheerful colorful city buildings along horizon
  val buildingColors =
    listOf(
      Color(0xFFFF7A59),
      Color(0xFF42A5F5),
      Color(0xFFFFCA28),
      Color(0xFFAB47BC),
      Color(0xFF26C6DA),
      Color(0xFF66BB6A),
      Color(0xFFFF6B8B),
      Color(0xFF5C6BC0),
    )
  val towerWidth = w / buildingColors.size
  for (i in buildingColors.indices) {
    val th = h * (0.08f + (i % 3) * 0.035f)
    val tx = i * towerWidth
    drawRoundRect(
      color = buildingColors[i],
      topLeft = Offset(tx + 3f, horizonY - th),
      size = Size(towerWidth - 6f, th + 14f),
      cornerRadius = CornerRadius(8f, 8f),
    )
    drawRoundRect(
      color = Color(0xFF141B38),
      topLeft = Offset(tx + 3f, horizonY - th),
      size = Size(towerWidth - 6f, th + 14f),
      cornerRadius = CornerRadius(8f, 8f),
      style = Stroke(width = 3f),
    )
    drawRect(
      color = Color(0xFFFFF3B0).copy(alpha = 0.8f),
      topLeft = Offset(tx + towerWidth * 0.28f, horizonY - th + 10f),
      size = Size(towerWidth * 0.44f, th * 0.22f),
    )
  }

  // Sunny green grassy ground embankment below horizon
  val grassTop =
    when (zoneIndex) {
      0 -> Color(0xFF5AD64D)
      1 -> Color(0xFF4BB85B)
      else -> Color(0xFF2E7D6B)
    }
  val grassBot =
    when (zoneIndex) {
      0 -> Color(0xFF2E9E3C)
      1 -> Color(0xFF2A7D43)
      else -> Color(0xFF1A4F48)
    }
  drawRect(
    brush = Brush.verticalGradient(listOf(grassTop, grassBot), startY = horizonY, endY = h),
    topLeft = Offset(0f, horizonY),
    size = Size(w, h - horizonY),
  )
}

private inline fun DrawScope.drawTrackAndEnvironment(
  w: Float,
  h: Float,
  horizonY: Float,
  zoneIndex: Int,
  distance: Float,
  project: (Float, Float, Float) -> ProjectedPoint,
) {
  // Warm gravel track bed trapezoid
  val topLeft = project(-1.75f, 0f, GameEngine.HORIZON_Z)
  val topRight = project(1.75f, 0f, GameEngine.HORIZON_Z)
  val botLeft = project(-1.75f, 0f, -2.5f)
  val botRight = project(1.75f, 0f, -2.5f)

  val bedPath =
    Path().apply {
      moveTo(topLeft.x, topLeft.y)
      lineTo(topRight.x, topRight.y)
      lineTo(botRight.x, botRight.y)
      lineTo(botLeft.x, botLeft.y)
      close()
    }
  drawPath(
    path = bedPath,
    brush =
      Brush.verticalGradient(
        listOf(Color(0xFF6B738A), Color(0xFF8C94AA)),
        startY = horizonY,
        endY = h,
      ),
  )

  // Scrolling wooden sleepers / ties across all 3 lanes
  val tieSpacing = 4.0f
  val scrollOffset = (distance / 0.48f) % tieSpacing
  var z = GameEngine.HORIZON_Z - (GameEngine.HORIZON_Z % tieSpacing) - scrollOffset
  while (z > -2.5f) {
    if (z >= 0f) {
      val l = project(-1.45f, 0f, z)
      val r = project(1.45f, 0f, z)
      val strokeW = (6.5f * l.scale).coerceAtLeast(1.2f)
      drawLine(
        color = Color(0xFF6E4726),
        start = Offset(l.x, l.y),
        end = Offset(r.x, r.y),
        strokeWidth = strokeW,
      )
    }
    z -= tieSpacing
  }

  // 3-lane steel rails & crisp curbs
  val laneCenters = listOf(-1f, 0f, 1f)
  for (lane in laneCenters) {
    for (railOffset in listOf(-0.27f, 0.27f)) {
      val far = project(lane + railOffset, 0f, GameEngine.HORIZON_Z)
      val near = project(lane + railOffset, 0f, -2.5f)
      drawLine(
        color = Color(0xFFEBF2FA),
        start = Offset(far.x, far.y),
        end = Offset(near.x, near.y),
        strokeWidth = 3.6f,
      )
    }
  }

  val curbColor =
    when (zoneIndex) {
      0 -> Color(0xFFFFD426)
      1 -> Color(0xFFFF8B1F)
      else -> Color(0xFF2CB5FF)
    }
  for (divider in listOf(-1.58f, -0.5f, 0.5f, 1.58f)) {
    val far = project(divider, 0f, GameEngine.HORIZON_Z)
    val near = project(divider, 0f, -2.5f)
    val isOuter = abs(divider) > 1f
    drawLine(
      color = if (isOuter) curbColor else Color.White.copy(alpha = 0.28f),
      start = Offset(far.x, far.y),
      end = Offset(near.x, near.y),
      strokeWidth = if (isOuter) 5.5f else 2f,
    )
  }

  // Passing colorful station lamp posts along sides
  val archSpacing = 22f
  val archOffset = (distance / 0.48f) % archSpacing
  var az = GameEngine.HORIZON_Z - (GameEngine.HORIZON_Z % archSpacing) - archOffset
  while (az > 0.5f) {
    val leftBase = project(-1.78f, 0f, az)
    val leftTop = project(-1.78f, 3.0f, az)
    val rightBase = project(1.78f, 0f, az)
    val rightTop = project(1.78f, 3.0f, az)
    val pillarWidth = (8f * leftBase.scale).coerceAtLeast(1.5f)

    drawLine(
      color = Color(0xFF141B38),
      start = Offset(leftBase.x, leftBase.y),
      end = Offset(leftTop.x, leftTop.y),
      strokeWidth = pillarWidth,
    )
    drawLine(
      color = Color(0xFF141B38),
      start = Offset(rightBase.x, rightBase.y),
      end = Offset(rightTop.x, rightTop.y),
      strokeWidth = pillarWidth,
    )
    drawCircle(
      color = curbColor,
      radius = (5.5f * leftBase.scale).coerceAtLeast(1.5f),
      center = Offset(leftTop.x, leftTop.y),
    )
    drawCircle(
      color = curbColor,
      radius = (5.5f * rightBase.scale).coerceAtLeast(1.5f),
      center = Offset(rightTop.x, rightTop.y),
    )
    az -= archSpacing
  }
}

private inline fun DrawScope.drawExpressWarnings(
  engine: GameEngine,
  project: (Float, Float, Float) -> ProjectedPoint,
) {
  val pulse = 0.55f + 0.45f * sin(engine.runAnimTime * 14f)
  for (obs in engine.obstacles) {
    if (obs.type != ObstacleType.EXPRESS_TRAIN || obs.hitIgnored) continue
    if (obs.z in 24f..105f) {
      val pt = project(obs.lane.toFloat(), 2.2f, 22f)
      val r = 20f * pt.scale.coerceAtLeast(0.55f)
      drawCircle(
        color = DangerCrimson.copy(alpha = 0.85f * pulse),
        radius = r * 1.4f,
        center = Offset(pt.x, pt.y),
      )
      drawCircle(
        color = GraffitiGold,
        radius = r * 0.9f,
        center = Offset(pt.x, pt.y),
        style = Stroke(width = 3f),
      )
      // Exclamation mark
      drawLine(
        color = Color.White,
        start = Offset(pt.x, pt.y - r * 0.48f),
        end = Offset(pt.x, pt.y + r * 0.12f),
        strokeWidth = 3.5f,
        cap = StrokeCap.Round,
      )
      drawCircle(
        color = Color.White,
        radius = 2.2f,
        center = Offset(pt.x, pt.y + r * 0.42f),
      )
    }
  }
}

private inline fun DrawScope.drawObstacle(
  obs: ObstacleEntity,
  animTime: Float,
  project: (Float, Float, Float) -> ProjectedPoint,
) {
  val lane = obs.lane.toFloat()
  val frontZ = max(-2.2f, obs.z)
  val backZ = min(GameEngine.HORIZON_Z, obs.z + obs.type.lengthZ)
  if (backZ <= -2.2f) return

  when (obs.type) {
    ObstacleType.LOW_BARRIER -> {
      val bl = project(lane - 0.38f, 0f, frontZ)
      val br = project(lane + 0.38f, 0f, frontZ)
      val tl = project(lane - 0.38f, obs.type.height, frontZ)
      val tr = project(lane + 0.38f, obs.type.height, frontZ)
      val widthPx = br.x - bl.x
      val heightPx = bl.y - tl.y
      if (widthPx <= 2f || heightPx <= 2f) return

      // Legs
      drawLine(
        color = Color(0xFF90A4AE),
        start = Offset(bl.x + widthPx * 0.14f, bl.y),
        end = Offset(tl.x + widthPx * 0.14f, tl.y),
        strokeWidth = max(2f, 6f * bl.scale),
      )
      drawLine(
        color = Color(0xFF90A4AE),
        start = Offset(br.x - widthPx * 0.14f, br.y),
        end = Offset(tr.x - widthPx * 0.14f, tr.y),
        strokeWidth = max(2f, 6f * bl.scale),
      )

      // Hazard crossbar
      val barTop = tl.y
      val barH = heightPx * 0.52f
      drawRoundRect(
        color = DangerCrimson,
        topLeft = Offset(tl.x, barTop),
        size = Size(widthPx, barH),
        cornerRadius = CornerRadius(6f * bl.scale, 6f * bl.scale),
      )
      // Yellow hazard stripes
      for (s in 0..2) {
        val sx = tl.x + widthPx * (0.14f + s * 0.30f)
        drawRect(
          color = GraffitiGold,
          topLeft = Offset(sx, barTop + barH * 0.15f),
          size = Size(widthPx * 0.14f, barH * 0.70f),
        )
      }
      // Upward JUMP chevron
      val midX = (tl.x + tr.x) * 0.5f
      val chevY = barTop - heightPx * 0.18f
      val chev =
        Path().apply {
          moveTo(midX - widthPx * 0.14f, chevY + heightPx * 0.12f)
          lineTo(midX, chevY)
          lineTo(midX + widthPx * 0.14f, chevY + heightPx * 0.12f)
        }
      drawPath(
        path = chev,
        color = ElectricCyan,
        style = Stroke(width = max(2f, 4f * bl.scale), cap = StrokeCap.Round),
      )
    }

    ObstacleType.OVERHEAD_SIGN,
    ObstacleType.LASER_GATE -> {
      val bottomH = 0.98f
      val topH = obs.type.height
      val postLBot = project(lane - 0.41f, 0f, frontZ)
      val postRBot = project(lane + 0.41f, 0f, frontZ)
      val postLTop = project(lane - 0.41f, topH, frontZ)
      val postRTop = project(lane + 0.41f, topH, frontZ)
      val beamLBot = project(lane - 0.42f, bottomH, frontZ)
      val beamRBot = project(lane + 0.42f, bottomH, frontZ)

      val widthPx = postRTop.x - postLTop.x
      val beamH = beamLBot.y - postLTop.y
      if (widthPx <= 2f || beamH <= 2f) return

      // Support posts
      drawLine(
        color = Color(0xFF455A80),
        start = Offset(postLBot.x, postLBot.y),
        end = Offset(postLTop.x, postLTop.y),
        strokeWidth = max(2f, 7f * postLBot.scale),
      )
      drawLine(
        color = Color(0xFF455A80),
        start = Offset(postRBot.x, postRBot.y),
        end = Offset(postRTop.x, postRTop.y),
        strokeWidth = max(2f, 7f * postRBot.scale),
      )

      val isLaser = obs.type == ObstacleType.LASER_GATE
      val panelColor = if (isLaser) Color(0xFF33113A) else Color(0xFF1D2847)
      val neonEdge = if (isLaser) SignalMagenta else GraffitiGold

      drawRoundRect(
        color = panelColor,
        topLeft = Offset(postLTop.x, postLTop.y),
        size = Size(widthPx, beamH),
        cornerRadius = CornerRadius(6f * postLBot.scale, 6f * postLBot.scale),
      )
      drawRoundRect(
        color = neonEdge,
        topLeft = Offset(postLTop.x, postLTop.y),
        size = Size(widthPx, beamH),
        cornerRadius = CornerRadius(6f * postLBot.scale, 6f * postLBot.scale),
        style = Stroke(width = max(1.5f, 3.5f * postLBot.scale)),
      )

      // Pulsing danger strip at bottom edge of overhead beam
      val pulse = 0.6f + 0.4f * sin(animTime * 10f)
      drawLine(
        color = DangerCrimson.copy(alpha = pulse),
        start = Offset(beamLBot.x, beamLBot.y),
        end = Offset(beamRBot.x, beamRBot.y),
        strokeWidth = max(2f, 5f * postLBot.scale),
      )

      // Downward SLIDE chevron inside panel
      val midX = (postLTop.x + postRTop.x) * 0.5f
      val midY = postLTop.y + beamH * 0.55f
      val chev =
        Path().apply {
          moveTo(midX - widthPx * 0.16f, midY - beamH * 0.16f)
          lineTo(midX, midY + beamH * 0.16f)
          lineTo(midX + widthPx * 0.16f, midY - beamH * 0.16f)
        }
      drawPath(
        path = chev,
        color = ElectricCyan,
        style = Stroke(width = max(2f, 4f * postLBot.scale), cap = StrokeCap.Round),
      )
    }

    ObstacleType.PARKED_TRAIN,
    ObstacleType.RAMP_TRAIN,
    ObstacleType.EXPRESS_TRAIN -> {
      val isRamp = obs.type == ObstacleType.RAMP_TRAIN
      val isExpress = obs.type == ObstacleType.EXPRESS_TRAIN
      val rampLen = if (isRamp) 4.6f else 0f
      val bodyFrontZ = max(-2.2f, obs.z + rampLen)

      val bodyColor =
        when {
          isExpress -> Color(0xFFD62849)
          isRamp -> Color(0xFF284173)
          else -> Color(0xFF243B6B)
        }
      val roofColor =
        when {
          isExpress -> Color(0xFFFF758F)
          isRamp -> Color(0xFF4569A8)
          else -> Color(0xFF3A578F)
        }
      val stripeColor =
        when {
          isExpress -> GraffitiGold
          isRamp -> BoostMint
          else -> ElectricCyan
        }

      if (bodyFrontZ < backZ) {
        val fbl = project(lane - 0.39f, 0f, bodyFrontZ)
        val fbr = project(lane + 0.39f, 0f, bodyFrontZ)
        val ftl = project(lane - 0.39f, obs.type.height, bodyFrontZ)
        val ftr = project(lane + 0.39f, obs.type.height, bodyFrontZ)
        val btl = project(lane - 0.39f, obs.type.height, backZ)
        val btr = project(lane + 0.39f, obs.type.height, backZ)
        val bbl = project(lane - 0.39f, 0f, backZ)
        val bbr = project(lane + 0.39f, 0f, backZ)

        // Side wall if train is in left or right lane
        if (obs.lane < 0) {
          val sidePath =
            Path().apply {
              moveTo(ftr.x, ftr.y)
              lineTo(btr.x, btr.y)
              lineTo(bbr.x, bbr.y)
              lineTo(fbr.x, fbr.y)
              close()
            }
          drawPath(sidePath, bodyColor.copy(alpha = 0.85f))
        } else if (obs.lane > 0) {
          val sidePath =
            Path().apply {
              moveTo(ftl.x, ftl.y)
              lineTo(btl.x, btl.y)
              lineTo(bbl.x, bbl.y)
              lineTo(fbl.x, fbl.y)
              close()
            }
          drawPath(sidePath, bodyColor.copy(alpha = 0.85f))
        }

        // Roof polygon
        val roofPath =
          Path().apply {
            moveTo(ftl.x, ftl.y)
            lineTo(ftr.x, ftr.y)
            lineTo(btr.x, btr.y)
            lineTo(btl.x, btl.y)
            close()
          }
        drawPath(roofPath, roofColor)

        // Front face
        val frontW = fbr.x - fbl.x
        val frontH = fbl.y - ftl.y
        if (frontW > 2f && frontH > 2f) {
          drawRoundRect(
            color = bodyColor,
            topLeft = Offset(ftl.x, ftl.y),
            size = Size(frontW, frontH),
            cornerRadius = CornerRadius(8f * fbl.scale, 8f * fbl.scale),
          )
          // Windshield
          drawRoundRect(
            color = Color(0xFF0E172E),
            topLeft = Offset(ftl.x + frontW * 0.14f, ftl.y + frontH * 0.16f),
            size = Size(frontW * 0.72f, frontH * 0.34f),
            cornerRadius = CornerRadius(5f * fbl.scale, 5f * fbl.scale),
          )
          // Neon accent stripe
          drawRect(
            color = stripeColor,
            topLeft = Offset(ftl.x, ftl.y + frontH * 0.58f),
            size = Size(frontW, frontH * 0.09f),
          )
          // Headlights
          val lightColor = if (isExpress) GraffitiGold else Color(0xFFD8F6FF)
          val lightR = max(2f, frontW * 0.09f)
          drawCircle(
            color = lightColor,
            radius = lightR,
            center = Offset(ftl.x + frontW * 0.22f, ftl.y + frontH * 0.80f),
          )
          drawCircle(
            color = lightColor,
            radius = lightR,
            center = Offset(ftl.x + frontW * 0.78f, ftl.y + frontH * 0.80f),
          )
          if (isExpress) {
            // Blazing headlight beam glow
            drawCircle(
              color = GraffitiGold.copy(alpha = 0.24f),
              radius = lightR * 2.8f,
              center = Offset(ftl.x + frontW * 0.22f, ftl.y + frontH * 0.80f),
            )
            drawCircle(
              color = GraffitiGold.copy(alpha = 0.24f),
              radius = lightR * 2.8f,
              center = Offset(ftl.x + frontW * 0.78f, ftl.y + frontH * 0.80f),
            )
          }
        }
      }

      // Golden sloped ramp in front of RAMP_TRAIN
      if (isRamp) {
        val rampEndZ = min(GameEngine.HORIZON_Z, obs.z + rampLen)
        if (rampEndZ > frontZ) {
          val rfl = project(lane - 0.37f, 0f, frontZ)
          val rfr = project(lane + 0.37f, 0f, frontZ)
          val rbl = project(lane - 0.37f, obs.type.height, rampEndZ)
          val rbr = project(lane + 0.37f, obs.type.height, rampEndZ)
          val rampPath =
            Path().apply {
              moveTo(rfl.x, rfl.y)
              lineTo(rfr.x, rfr.y)
              lineTo(rbr.x, rbr.y)
              lineTo(rbl.x, rbl.y)
              close()
            }
          drawPath(
            path = rampPath,
            brush = Brush.verticalGradient(listOf(GraffitiGold, AmberCoin)),
          )
          drawPath(
            path = rampPath,
            color = Color.White.copy(alpha = 0.65f),
            style = Stroke(width = max(1.5f, 2.5f * rfl.scale)),
          )
        }
      }
    }
  }
}

private inline fun DrawScope.drawCoin(
  coin: CoinEntity,
  animTime: Float,
  project: (Float, Float, Float) -> ProjectedPoint,
) {
  if (coin.z < -1.5f) return
  val pt = project(coin.laneFloat, coin.y, coin.z)
  val baseR = (20f * pt.scale).coerceAtLeast(2.5f)
  val spinWidthFactor = (0.35f + 0.65f * abs(cos(animTime * 5.2f + coin.id * 0.5f)))
  val w = baseR * 2f * spinWidthFactor
  val h = baseR * 2f

  // Soft shadow on ground
  val shadow = project(coin.laneFloat, 0f, coin.z)
  drawOval(
    color = Color.Black.copy(alpha = 0.25f),
    topLeft = Offset(shadow.x - baseR * 0.7f, shadow.y - baseR * 0.2f),
    size = Size(baseR * 1.4f, baseR * 0.4f),
  )

  drawOval(
    color = AmberCoin,
    topLeft = Offset(pt.x - w * 0.5f, pt.y - h * 0.5f),
    size = Size(w, h),
  )
  drawOval(
    color = GraffitiGold,
    topLeft = Offset(pt.x - w * 0.38f, pt.y - h * 0.38f),
    size = Size(w * 0.76f, h * 0.76f),
  )
  if (baseR > 6f) {
    drawOval(
      color = Color.White.copy(alpha = 0.55f),
      topLeft = Offset(pt.x - w * 0.15f, pt.y - h * 0.25f),
      size = Size(w * 0.25f, h * 0.3f),
    )
  }
}

private inline fun DrawScope.drawPowerUp(
  pu: PowerUpEntity,
  animTime: Float,
  project: (Float, Float, Float) -> ProjectedPoint,
) {
  if (pu.z < -1.5f) return
  val bobY = pu.y + sin(animTime * 4.5f + pu.id) * 0.14f
  val pt = project(pu.lane.toFloat(), bobY, pu.z)
  val r = (28f * pt.scale).coerceAtLeast(4f)
  val accent = pu.type.accentColor

  // Outer glow ring
  drawCircle(
    color = accent.copy(alpha = 0.28f),
    radius = r * 1.45f,
    center = Offset(pt.x, pt.y),
  )
  drawCircle(
    color = Color(0xFF101933),
    radius = r,
    center = Offset(pt.x, pt.y),
  )
  drawCircle(
    color = accent,
    radius = r,
    center = Offset(pt.x, pt.y),
    style = Stroke(width = max(2f, 4f * pt.scale)),
  )

  // Inner geometric glyph representing power-up
  drawCircle(
    color = Color.White,
    radius = r * 0.36f,
    center = Offset(pt.x, pt.y),
  )
}

private inline fun DrawScope.drawRunner(
  engine: GameEngine,
  runner: RunnerSkin,
  board: HoverboardSkin,
  project: (Float, Float, Float) -> ProjectedPoint,
) {
  val laneX = engine.playerLaneFloat
  val shadowPt = project(laneX, 0.02f, 0f)
  val shadowAlpha = (0.45f - engine.playerY * 0.08f).coerceIn(0.12f, 0.45f)
  val shadowScale = (1f - engine.playerY * 0.12f).coerceIn(0.45f, 1f)
  drawOval(
    color = Color.Black.copy(alpha = shadowAlpha),
    topLeft = Offset(shadowPt.x - 42f * shadowScale, shadowPt.y - 11f * shadowScale),
    size = Size(84f * shadowScale, 22f * shadowScale),
  )

  val footPt = project(laneX, engine.playerY, 0f)
  val blinkSkip =
    engine.invulnerableTimer > 0f && ((engine.invulnerableTimer * 18f).toInt() % 2 == 0)
  if (blinkSkip) return

  // Magnet aura pulse
  if (engine.magnetTimer > 0f) {
    val pulse = 1f + 0.18f * sin(engine.runAnimTime * 9f)
    drawCircle(
      color = SignalMagenta.copy(alpha = 0.35f),
      radius = 66f * pulse,
      center = Offset(footPt.x, footPt.y - 54f),
      style = Stroke(width = 3.5f),
    )
  }

  // Hoverboard under feet
  if (engine.isOnHoverboard) {
    rotate(degrees = engine.leanAngle * 0.8f, pivot = Offset(footPt.x, footPt.y)) {
      drawOval(
        color = board.glowColor.copy(alpha = 0.35f),
        topLeft = Offset(footPt.x - 50f, footPt.y - 10f),
        size = Size(100f, 26f),
      )
      drawRoundRect(
        color = board.deckColor,
        topLeft = Offset(footPt.x - 42f, footPt.y - 7f),
        size = Size(84f, 16f),
        cornerRadius = CornerRadius(8f, 8f),
      )
      drawRoundRect(
        color = board.trimColor,
        topLeft = Offset(footPt.x - 42f, footPt.y - 7f),
        size = Size(84f, 16f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(width = 3f),
      )
    }
  }

  // Jetpack flames
  if (engine.isJetpackActive) {
    val flameFlicker = 22f + 14f * sin(engine.runAnimTime * 28f)
    for (fx in listOf(-14f, 14f)) {
      drawOval(
        color = Color(0xFFFF9800),
        topLeft = Offset(footPt.x + fx - 8f, footPt.y - 26f),
        size = Size(16f, flameFlicker + 16f),
      )
      drawOval(
        color = GraffitiGold,
        topLeft = Offset(footPt.x + fx - 4f, footPt.y - 24f),
        size = Size(8f, flameFlicker),
      )
    }
  }

  val isSliding = engine.isSliding
  val stride = sin(engine.runAnimTime * 3.4f)
  val pivot = Offset(footPt.x, footPt.y - 36f)
  val totalTilt = if (isSliding) -28f else engine.leanAngle

  rotate(degrees = totalTilt, pivot = pivot) {
    if (isSliding) {
      // Compact rolling/sliding capsule pose
      drawRoundRect(
        color = runner.jacketColor,
        topLeft = Offset(footPt.x - 28f, footPt.y - 46f),
        size = Size(56f, 38f),
        cornerRadius = CornerRadius(18f, 18f),
      )
      drawCircle(
        color = runner.helmetColor,
        radius = 17f,
        center = Offset(footPt.x + 8f, footPt.y - 44f),
      )
      drawCircle(
        color = runner.accentColor,
        radius = 6f,
        center = Offset(footPt.x + 12f, footPt.y - 44f),
      )
    } else {
      // Animated legs
      val legSwing = if (engine.isOnHoverboard || engine.isJetpackActive) 0f else stride * 14f
      drawLine(
        color = Color(0xFF192240),
        start = Offset(footPt.x - 10f, footPt.y - 34f),
        end = Offset(footPt.x - 13f, footPt.y - 6f + legSwing),
        strokeWidth = 11f,
        cap = StrokeCap.Round,
      )
      drawLine(
        color = Color(0xFF192240),
        start = Offset(footPt.x + 10f, footPt.y - 34f),
        end = Offset(footPt.x + 13f, footPt.y - 6f - legSwing),
        strokeWidth = 11f,
        cap = StrokeCap.Round,
      )

      // Sneakers (glow mint when Super Sneakers active)
      val shoeColor = if (engine.sneakersTimer > 0f) BoostMint else runner.accentColor
      drawRoundRect(
        color = shoeColor,
        topLeft = Offset(footPt.x - 21f, footPt.y - 10f + legSwing),
        size = Size(16f, 10f),
        cornerRadius = CornerRadius(4f, 4f),
      )
      drawRoundRect(
        color = shoeColor,
        topLeft = Offset(footPt.x + 5f, footPt.y - 10f - legSwing),
        size = Size(16f, 10f),
        cornerRadius = CornerRadius(4f, 4f),
      )

      // Torso jacket
      drawRoundRect(
        color = runner.jacketColor,
        topLeft = Offset(footPt.x - 20f, footPt.y - 78f),
        size = Size(40f, 46f),
        cornerRadius = CornerRadius(12f, 12f),
      )
      // Accent backpack / hoodie stripe
      drawRoundRect(
        color = runner.accentColor,
        topLeft = Offset(footPt.x - 10f, footPt.y - 72f),
        size = Size(20f, 24f),
        cornerRadius = CornerRadius(6f, 6f),
      )

      // Animated arms
      val armSwing = if (engine.isJetpackActive) -12f else -stride * 12f
      drawLine(
        color = runner.jacketColor,
        start = Offset(footPt.x - 20f, footPt.y - 70f),
        end = Offset(footPt.x - 30f, footPt.y - 48f + armSwing),
        strokeWidth = 9f,
        cap = StrokeCap.Round,
      )
      drawLine(
        color = runner.jacketColor,
        start = Offset(footPt.x + 20f, footPt.y - 70f),
        end = Offset(footPt.x + 30f, footPt.y - 48f - armSwing),
        strokeWidth = 9f,
        cap = StrokeCap.Round,
      )

      // Head & cap/helmet
      drawCircle(
        color = runner.helmetColor,
        radius = 18f,
        center = Offset(footPt.x, footPt.y - 96f),
      )
      drawRoundRect(
        color = runner.accentColor,
        topLeft = Offset(footPt.x - 14f, footPt.y - 108f),
        size = Size(28f, 8f),
        cornerRadius = CornerRadius(4f, 4f),
      )
    }
  }
}

private inline fun DrawScope.drawWardenChaser(
  engine: GameEngine,
  project: (Float, Float, Float) -> ProjectedPoint,
) {
  val pt = project(engine.playerLaneFloat * 0.9f, 0f, -2.1f)
  val pulse = if (((engine.runAnimTime * 8f).toInt() % 2) == 0) DangerCrimson else ElectricCyan
  // Chasing Metro Warden silhouette at bottom edge
  drawRoundRect(
    color = Color(0xFF1D274D),
    topLeft = Offset(pt.x - 26f, pt.y - 72f),
    size = Size(52f, 56f),
    cornerRadius = CornerRadius(12f, 12f),
  )
  drawCircle(
    color = Color(0xFF101730),
    radius = 19f,
    center = Offset(pt.x, pt.y - 88f),
  )
  // Flashing patrol cap beacon
  drawCircle(
    color = pulse,
    radius = 6f,
    center = Offset(pt.x, pt.y - 103f),
  )
}
