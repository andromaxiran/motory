package com.example.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.domain.model.BikeSpec
import com.example.domain.model.DistrictTheme
import com.example.domain.model.StageSpec
import com.example.ui.theme.VazirmatnFontFamily
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StreetCanvasRenderer(
  hudState: GameHudState,
  stage: StageSpec,
  bikeSpec: BikeSpec,
  modifier: Modifier = Modifier
) {
  val textMeasurer = rememberTextMeasurer()

  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@Canvas

    val roadMarginX = w * 0.16f
    val roadLeft = roadMarginX
    val roadRight = w - roadMarginX
    val roadWidth = roadRight - roadLeft

    val shakeX = if (hudState.screenShake > 0f) {
      sin(hudState.roadScrollOffset * 90f) * hudState.screenShake * w * 0.018f
    } else 0f
    val shakeY = if (hudState.screenShake > 0f) {
      cos(hudState.roadScrollOffset * 110f) * hudState.screenShake * h * 0.012f
    } else 0f

    translate(left = shakeX, top = shakeY) {
      drawDetailedSidewalksAndOldCity(
        w = w,
        h = h,
        roadLeft = roadLeft,
        roadRight = roadRight,
        scrollOffset = hudState.roadScrollOffset,
        district = stage.district
      )

      drawDetailedRoadSurface(
        h = h,
        roadLeft = roadLeft,
        roadWidth = roadWidth,
        laneCount = stage.laneCount,
        hasOncomingLane = stage.hasOncomingLane,
        scrollOffset = hudState.roadScrollOffset,
        district = stage.district,
        isTurbo = hudState.isTurboActive
      )

      // Finish Banner when within last 110 meters
      val remainingMeters = stage.distanceMeters - hudState.distanceMeters
      if (remainingMeters in -10f..110f) {
        val finishY = hudState.playerYNorm * h - (remainingMeters / 110f) * (h * 0.92f)
        drawFinishLine(roadLeft = roadLeft, roadWidth = roadWidth, y = finishY)
      }

      // Collectibles
      for (item in hudState.collectibles) {
        val cx = roadLeft + item.xNorm * roadWidth
        val cy = item.yNorm * h
        drawCollectible(item = item, cx = cx, cy = cy, roadWidth = roadWidth)
      }

      // Traffic vehicles
      for (vehicle in hudState.vehicles) {
        val vx = roadLeft + vehicle.xNorm * roadWidth
        val vy = vehicle.yNorm * h
        val vw = vehicle.type.widthNorm * roadWidth
        val vh = vehicle.type.heightNorm * h
        drawDetailedIranianVehicle(
          vehicle = vehicle,
          cx = vx,
          cy = vy,
          vw = vw,
          vh = vh,
          isNight = stage.district == DistrictTheme.OLD_BRIDGE_NIGHT,
          scrollOffset = hudState.roadScrollOffset
        )
      }

      // Particles
      for (p in hudState.particles) {
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        drawCircle(
          color = Color(p.colorHex).copy(alpha = alpha),
          radius = p.radiusDp * (w / 400f),
          center = Offset(roadLeft + p.xNorm * roadWidth, p.yNorm * h)
        )
      }

      // Player Motorcycle
      val blinkVisible =
        hudState.invulnerableTimer <= 0f || ((hudState.invulnerableTimer * 12f).toInt() % 2 == 0)
      if (blinkVisible) {
        val px = roadLeft + hudState.playerXNorm * roadWidth
        val py = hudState.playerYNorm * h
        drawDetailedPlayerMotorcycle(
          bikeSpec = bikeSpec,
          cx = px,
          cy = py,
          roadWidth = roadWidth,
          h = h,
          leanDegrees = hudState.playerLeanDegrees,
          isTurbo = hudState.isTurboActive,
          hasShield = hudState.shieldTimer > 0f,
          hasMagnet = hudState.magnetTimer > 0f,
          isNight = stage.district == DistrictTheme.OLD_BRIDGE_NIGHT,
          pulse = hudState.roadScrollOffset
        )
      }

      if (stage.district == DistrictTheme.OLD_BRIDGE_NIGHT) {
        drawDetailedNightLamps(
          w = w,
          h = h,
          roadLeft = roadLeft,
          roadRight = roadRight,
          scrollOffset = hudState.roadScrollOffset
        )
      }

      for (callout in hudState.callouts) {
        drawFloatingCallout(
          textMeasurer = textMeasurer,
          callout = callout,
          cx = roadLeft + callout.xNorm * roadWidth,
          cy = callout.yNorm * h
        )
      }
    }
  }
}

private fun DrawScope.drawFinishLine(roadLeft: Float, roadWidth: Float, y: Float) {
  val rows = 2
  val cols = 12
  val cellW = roadWidth / cols
  val cellH = cellW * 0.6f
  for (r in 0 until rows) {
    for (c in 0 until cols) {
      val isBlack = (r + c) % 2 == 0
      drawRect(
        color = if (isBlack) Color(0xFF111827) else Color.White,
        topLeft = Offset(roadLeft + c * cellW, y + r * cellH),
        size = Size(cellW, cellH)
      )
    }
  }
}

private fun DrawScope.drawCollectible(
  item: CollectibleItem,
  cx: Float,
  cy: Float,
  roadWidth: Float
) {
  val radius = roadWidth * 0.044f
  val pulse = 1f + sin(item.pulsePhase) * 0.1f
  when (item.kind) {
    CollectibleKind.COIN -> {
      drawCircle(color = Color(0xFFF59E0B), radius = radius * pulse, center = Offset(cx, cy))
      drawCircle(color = Color(0xFFFDE047), radius = radius * 0.72f * pulse, center = Offset(cx, cy))
      drawCircle(color = Color(0xFFB45309), radius = radius * 0.26f * pulse, center = Offset(cx, cy))
    }
    CollectibleKind.TURBO_CAN -> {
      drawCircle(color = Color(0xFF0EA5E9).copy(alpha = 0.28f), radius = radius * 1.55f * pulse, center = Offset(cx, cy))
      drawRoundRect(
        color = Color(0xFF0284C7),
        topLeft = Offset(cx - radius * 0.75f, cy - radius),
        size = Size(radius * 1.5f, radius * 2f),
        cornerRadius = CornerRadius(6f, 6f)
      )
      drawCircle(color = Color(0xFFE0F2FE), radius = radius * 0.4f, center = Offset(cx, cy))
    }
    CollectibleKind.SHIELD_HELMET -> {
      drawCircle(color = Color(0xFF14B8A6).copy(alpha = 0.3f), radius = radius * 1.55f * pulse, center = Offset(cx, cy))
      drawCircle(color = Color(0xFF2EC4B6), radius = radius * 1.05f, center = Offset(cx, cy))
      drawCircle(color = Color.White, radius = radius * 0.6f, center = Offset(cx, cy), style = Stroke(width = 3f))
    }
    CollectibleKind.MAGNET -> {
      drawCircle(color = Color(0xFFA855F7).copy(alpha = 0.3f), radius = radius * 1.55f * pulse, center = Offset(cx, cy))
      drawCircle(color = Color(0xFF9333EA), radius = radius * 1.05f, center = Offset(cx, cy))
      drawCircle(color = Color(0xFFFDE047), radius = radius * 0.45f, center = Offset(cx, cy))
    }
  }
}

private fun DrawScope.drawFloatingCallout(
  textMeasurer: TextMeasurer,
  callout: FloatingCallout,
  cx: Float,
  cy: Float
) {
  val alpha = (callout.life / callout.maxLife).coerceIn(0f, 1f)
  val layoutResult = textMeasurer.measure(
    text = callout.textFa,
    style = TextStyle(
      fontFamily = VazirmatnFontFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSize = 18.sp,
      color = Color(callout.colorHex).copy(alpha = alpha)
    )
  )
  val tx = (cx - layoutResult.size.width / 2f).coerceIn(12f, size.width - layoutResult.size.width - 12f)
  val ty = (cy - layoutResult.size.height / 2f).coerceIn(12f, size.height - layoutResult.size.height - 12f)
  drawText(
    textLayoutResult = layoutResult,
    topLeft = Offset(tx, ty)
  )
}
