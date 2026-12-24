package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.domain.model.BikeSpec
import kotlin.math.PI
import kotlin.math.sin

internal fun DrawScope.drawDetailedIranianVehicle(
  vehicle: TrafficVehicle,
  cx: Float,
  cy: Float,
  vw: Float,
  vh: Float,
  isNight: Boolean,
  scrollOffset: Float
) {
  if (vehicle.type == IranianCarType.ROAD_CONE) {
    val base = vw * 0.92f
    drawRoundRect(
      color = Color.Black.copy(alpha = 0.35f),
      topLeft = Offset(cx - base * 0.5f + 3f, cy - base * 0.5f + 4f),
      size = Size(base, base),
      cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
      color = Color(0xFF1E293B),
      topLeft = Offset(cx - base * 0.5f, cy - base * 0.5f),
      size = Size(base, base),
      cornerRadius = CornerRadius(4f, 4f)
    )
    val r = vw * 0.44f
    drawCircle(color = Color(0xFFEA580C), radius = r, center = Offset(cx, cy))
    drawCircle(color = Color.White, radius = r * 0.60f, center = Offset(cx, cy))
    drawCircle(color = Color(0xFFF97316), radius = r * 0.32f, center = Offset(cx, cy))
    return
  }

  val left = cx - vw / 2f
  val top = cy - vh / 2f
  val bodyColor = Color(vehicle.bodyColorHex)
  val darkerShade = Color(
    red = (bodyColor.red * 0.74f).coerceIn(0f, 1f),
    green = (bodyColor.green * 0.74f).coerceIn(0f, 1f),
    blue = (bodyColor.blue * 0.74f).coerceIn(0f, 1f)
  )
  val lighterHighlight = Color(
    red = (bodyColor.red + (1f - bodyColor.red) * 0.28f).coerceIn(0f, 1f),
    green = (bodyColor.green + (1f - bodyColor.green) * 0.28f).coerceIn(0f, 1f),
    blue = (bodyColor.blue + (1f - bodyColor.blue) * 0.28f).coerceIn(0f, 1f)
  )

  // Soft multi-pass ambient + contact drop shadow
  drawRoundRect(
    color = Color.Black.copy(alpha = 0.20f),
    topLeft = Offset(left + 6f, top + 8f),
    size = Size(vw, vh),
    cornerRadius = CornerRadius(vw * 0.22f, vw * 0.22f)
  )
  drawRoundRect(
    color = Color.Black.copy(alpha = 0.36f),
    topLeft = Offset(left + 3f, top + 4f),
    size = Size(vw, vh),
    cornerRadius = CornerRadius(vw * 0.20f, vw * 0.20f)
  )

  // Headlight beams in night district or oncoming traffic
  if (isNight || vehicle.isOncoming) {
    val beamY = if (vehicle.isOncoming) top + vh else top
    val beamDir = if (vehicle.isOncoming) 1f else -1f
    val beamLength = vh * (if (isNight) 1.55f else 0.75f)
    val beamAlpha = if (isNight) 0.30f else 0.16f
    val beamPath = Path().apply {
      moveTo(left + vw * 0.14f, beamY)
      lineTo(left + vw * 0.86f, beamY)
      lineTo(left + vw * 1.25f, beamY + beamDir * beamLength)
      lineTo(left - vw * 0.25f, beamY + beamDir * beamLength)
      close()
    }
    drawPath(
      path = beamPath,
      brush = Brush.verticalGradient(
        colors = listOf(Color(0xFFFEF08A).copy(alpha = beamAlpha), Color.Transparent),
        startY = beamY,
        endY = beamY + beamDir * beamLength
      )
    )
  }

  // Four black rubber tires peeking at wheel arches
  val tireW = vw * 0.10f
  val tireH = vh * 0.17f
  val frontWheelY = if (vehicle.isOncoming) top + vh * 0.70f else top + vh * 0.13f
  val rearWheelY = if (vehicle.isOncoming) top + vh * 0.13f else top + vh * 0.70f
  drawRoundRect(color = Color(0xFF090D16), topLeft = Offset(left - tireW * 0.45f, frontWheelY), size = Size(tireW, tireH), cornerRadius = CornerRadius(3f, 3f))
  drawRoundRect(color = Color(0xFF090D16), topLeft = Offset(left + vw - tireW * 0.55f, frontWheelY), size = Size(tireW, tireH), cornerRadius = CornerRadius(3f, 3f))
  drawRoundRect(color = Color(0xFF090D16), topLeft = Offset(left - tireW * 0.45f, rearWheelY), size = Size(tireW, tireH), cornerRadius = CornerRadius(3f, 3f))
  drawRoundRect(color = Color(0xFF090D16), topLeft = Offset(left + vw - tireW * 0.55f, rearWheelY), size = Size(tireW, tireH), cornerRadius = CornerRadius(3f, 3f))

  // Side mirrors (on passenger cars & trucks)
  val mirrorY = if (vehicle.isOncoming) top + vh * 0.62f else top + vh * 0.28f
  drawRoundRect(
    color = if (vehicle.type == IranianCarType.PEUGEOT_405) bodyColor else Color(0xFF1E293B),
    topLeft = Offset(left - vw * 0.09f, mirrorY),
    size = Size(vw * 0.10f, vh * 0.06f),
    cornerRadius = CornerRadius(2f, 2f)
  )
  drawRoundRect(
    color = if (vehicle.type == IranianCarType.PEUGEOT_405) bodyColor else Color(0xFF1E293B),
    topLeft = Offset(left + vw - vw * 0.01f, mirrorY),
    size = Size(vw * 0.10f, vh * 0.06f),
    cornerRadius = CornerRadius(2f, 2f)
  )

  // Sculpted metallic body shell with horizontal clear-coat highlight
  drawRoundRect(
    brush = Brush.horizontalGradient(
      colors = listOf(darkerShade, bodyColor, lighterHighlight, bodyColor, darkerShade),
      startX = left,
      endX = left + vw
    ),
    topLeft = Offset(left, top),
    size = Size(vw, vh),
    cornerRadius = CornerRadius(vw * 0.19f, vw * 0.19f)
  )
  // Crisp outer edge outline
  drawRoundRect(
    color = Color.Black.copy(alpha = 0.28f),
    topLeft = Offset(left, top),
    size = Size(vw, vh),
    cornerRadius = CornerRadius(vw * 0.19f, vw * 0.19f),
    style = Stroke(width = 1.5f)
  )

  when (vehicle.type) {
    IranianCarType.NISSAN_BLUE -> {
      // Iconic Blue Nissan Zamyad pickup
      val cabTop = if (vehicle.isOncoming) top + vh * 0.56f else top + vh * 0.03f
      val bedTop = if (vehicle.isOncoming) top + vh * 0.04f else top + vh * 0.44f
      val hoodY = if (vehicle.isOncoming) top + vh * 0.78f else top + vh * 0.04f

      // Hood bulge & chrome front grille
      drawRoundRect(
        color = Color(0xFF2563EB),
        topLeft = Offset(left + vw * 0.12f, hoodY),
        size = Size(vw * 0.76f, vh * 0.18f),
        cornerRadius = CornerRadius(6f, 6f)
      )
      // Cab roof + windshield
      drawRoundRect(
        color = Color(0xFF1E40AF),
        topLeft = Offset(left + vw * 0.08f, cabTop),
        size = Size(vw * 0.84f, vh * 0.36f),
        cornerRadius = CornerRadius(8f, 8f)
      )
      val glassY = if (vehicle.isOncoming) cabTop + vh * 0.16f else cabTop + vh * 0.06f
      drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(left + vw * 0.14f, glassY),
        size = Size(vw * 0.72f, vh * 0.13f),
        cornerRadius = CornerRadius(4f, 4f)
      )

      // Wooden/metal cargo bed with planks
      drawRoundRect(
        color = Color(0xFF7C2D12),
        topLeft = Offset(left + vw * 0.07f, bedTop),
        size = Size(vw * 0.86f, vh * 0.52f),
        cornerRadius = CornerRadius(5f, 5f)
      )
      drawRoundRect(
        color = Color(0xFF3B82F6),
        topLeft = Offset(left + vw * 0.07f, bedTop),
        size = Size(vw * 0.86f, vh * 0.52f),
        cornerRadius = CornerRadius(5f, 5f),
        style = Stroke(width = 3f)
      )
      // Watermelons & crates cargo
      drawCircle(color = Color(0xFF15803D), radius = vw * 0.13f, center = Offset(cx - vw * 0.17f, bedTop + vh * 0.16f))
      drawCircle(color = Color(0xFF22C55E), radius = vw * 0.05f, center = Offset(cx - vw * 0.19f, bedTop + vh * 0.14f))
      drawCircle(color = Color(0xFF166534), radius = vw * 0.13f, center = Offset(cx + vw * 0.16f, bedTop + vh * 0.19f))
      drawRoundRect(
        color = Color(0xFFD97706),
        topLeft = Offset(left + vw * 0.16f, bedTop + vh * 0.31f),
        size = Size(vw * 0.68f, vh * 0.16f),
        cornerRadius = CornerRadius(3f, 3f)
      )
      // Rope tie lines across bed
      drawLine(
        color = Color(0xFFFDE68A).copy(alpha = 0.7f),
        start = Offset(left + vw * 0.08f, bedTop + vh * 0.25f),
        end = Offset(left + vw * 0.92f, bedTop + vh * 0.25f),
        strokeWidth = 2f
      )
    }

    IranianCarType.KHAVAR_TRUCK -> {
      val cargoTop = if (vehicle.isOncoming) top + vh * 0.02f else top + vh * 0.28f
      val cabTop = if (vehicle.isOncoming) top + vh * 0.72f else top + vh * 0.02f
      // Corrugated cargo container
      drawRoundRect(
        brush = Brush.horizontalGradient(
          colors = listOf(Color(0xFFCBD5E1), Color(0xFFF8FAFC), Color(0xFFCBD5E1)),
          startX = left,
          endX = left + vw
        ),
        topLeft = Offset(left + 2f, cargoTop),
        size = Size(vw - 4f, vh * 0.69f),
        cornerRadius = CornerRadius(5f, 5f)
      )
      for (rib in 1..4) {
        val ry = cargoTop + vh * 0.69f * (rib / 5f)
        drawLine(
          color = Color(0xFF94A3B8).copy(alpha = 0.55f),
          start = Offset(left + 4f, ry),
          end = Offset(left + vw - 4f, ry),
          strokeWidth = 2f
        )
      }
      // Cab roof & split windshield
      drawRoundRect(
        color = bodyColor,
        topLeft = Offset(left + vw * 0.05f, cabTop),
        size = Size(vw * 0.90f, vh * 0.26f),
        cornerRadius = CornerRadius(7f, 7f)
      )
      val windY = if (vehicle.isOncoming) cabTop + vh * 0.14f else cabTop + vh * 0.04f
      drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(left + vw * 0.12f, windY),
        size = Size(vw * 0.76f, vh * 0.09f),
        cornerRadius = CornerRadius(3f, 3f)
      )
      // Amber truck roof marker lights
      val markerY = cabTop + vh * 0.12f
      drawCircle(color = Color(0xFFF59E0B), radius = 2.5f, center = Offset(cx - vw * 0.22f, markerY))
      drawCircle(color = Color(0xFFF59E0B), radius = 2.5f, center = Offset(cx, markerY))
      drawCircle(color = Color(0xFFF59E0B), radius = 2.5f, center = Offset(cx + vw * 0.22f, markerY))
    }

    IranianCarType.PAYKAN_TAXI -> {
      drawSculptedCarGlassAndRoof(left, top, vw, vh, lighterHighlight, vehicle.isOncoming)
      // Tehran Taxi green/black checkered side trim & illuminated roof sign
      drawRect(
        color = Color(0xFF15803D),
        topLeft = Offset(left + 2f, top + vh * 0.25f),
        size = Size(3.5f, vh * 0.50f)
      )
      drawRect(
        color = Color(0xFF15803D),
        topLeft = Offset(left + vw - 5.5f, top + vh * 0.25f),
        size = Size(3.5f, vh * 0.50f)
      )
      // Roof TAXI lightbox
      drawRoundRect(
        color = Color(0xFF111827),
        topLeft = Offset(cx - vw * 0.28f, cy - vh * 0.07f),
        size = Size(vw * 0.56f, vh * 0.11f),
        cornerRadius = CornerRadius(4f, 4f)
      )
      drawRoundRect(
        color = Color(0xFFFEF08A),
        topLeft = Offset(cx - vw * 0.22f, cy - vh * 0.05f),
        size = Size(vw * 0.44f, vh * 0.07f),
        cornerRadius = CornerRadius(2f, 2f)
      )
    }

    IranianCarType.PAYKAN_WHITE -> {
      drawSculptedCarGlassAndRoof(left, top, vw, vh, lighterHighlight, vehicle.isOncoming)
      // Iconic Paykan chrome bumpers & classic roof luggage rack on some
      val frontBumperY = if (vehicle.isOncoming) top + vh - 5f else top + 1.5f
      val rearBumperY = if (vehicle.isOncoming) top + 1.5f else top + vh - 5f
      drawRect(color = Color(0xFFCBD5E1), topLeft = Offset(left + vw * 0.08f, frontBumperY), size = Size(vw * 0.84f, 3.5f))
      drawRect(color = Color(0xFFCBD5E1), topLeft = Offset(left + vw * 0.08f, rearBumperY), size = Size(vw * 0.84f, 3.5f))
      if (vehicle.id % 3 == 0) {
        // Retro metal roof rack
        drawRoundRect(
          color = Color(0xFF64748B),
          topLeft = Offset(cx - vw * 0.28f, cy - vh * 0.11f),
          size = Size(vw * 0.56f, vh * 0.20f),
          cornerRadius = CornerRadius(3f, 3f),
          style = Stroke(width = 2f)
        )
      }
    }

    IranianCarType.PEUGEOT_405 -> {
      drawSculptedCarGlassAndRoof(left, top, vw, vh, lighterHighlight, vehicle.isOncoming)
      // Twin sculpted hood character lines
      val hoodStartY = if (vehicle.isOncoming) top + vh * 0.72f else top + vh * 0.06f
      val hoodEndY = if (vehicle.isOncoming) top + vh * 0.94f else top + vh * 0.26f
      drawLine(color = darkerShade, start = Offset(cx - vw * 0.20f, hoodStartY), end = Offset(cx - vw * 0.15f, hoodEndY), strokeWidth = 2f)
      drawLine(color = darkerShade, start = Offset(cx + vw * 0.20f, hoodStartY), end = Offset(cx + vw * 0.15f, hoodEndY), strokeWidth = 2f)
    }

    else -> {
      // Pride 131
      drawSculptedCarGlassAndRoof(left, top, vw, vh, lighterHighlight, vehicle.isOncoming)
      // Black side molding strips
      drawRect(color = Color(0xFF1E293B), topLeft = Offset(left + 1.5f, top + vh * 0.30f), size = Size(2.5f, vh * 0.40f))
      drawRect(color = Color(0xFF1E293B), topLeft = Offset(left + vw - 4f, top + vh * 0.30f), size = Size(2.5f, vh * 0.40f))
    }
  }

  // Headlights, Taillights & Iranian White License Plate Strip
  val frontY = if (vehicle.isOncoming) top + vh - 5f else top + 1.5f
  val rearY = if (vehicle.isOncoming) top + 1.5f else top + vh - 5f
  drawRoundRect(color = Color(0xFFFEF08A), topLeft = Offset(left + vw * 0.10f, frontY), size = Size(vw * 0.20f, 4.5f), cornerRadius = CornerRadius(2f, 2f))
  drawRoundRect(color = Color(0xFFFEF08A), topLeft = Offset(left + vw * 0.70f, frontY), size = Size(vw * 0.20f, 4.5f), cornerRadius = CornerRadius(2f, 2f))
  drawRoundRect(color = Color(0xFFEF4444), topLeft = Offset(left + vw * 0.10f, rearY), size = Size(vw * 0.22f, 4.5f), cornerRadius = CornerRadius(2f, 2f))
  drawRoundRect(color = Color(0xFFEF4444), topLeft = Offset(left + vw * 0.68f, rearY), size = Size(vw * 0.22f, 4.5f), cornerRadius = CornerRadius(2f, 2f))

  // Iranian white license plate with blue left bar
  drawRect(color = Color.White, topLeft = Offset(cx - vw * 0.14f, rearY), size = Size(vw * 0.28f, 3.5f))
  drawRect(color = Color(0xFF1D4ED8), topLeft = Offset(cx - vw * 0.14f, rearY), size = Size(vw * 0.05f, 3.5f))

  // Blinking amber turn signal when changing lanes
  if (vehicle.blinkerDir != 0 && ((scrollOffset * 22f).toInt() % 2 == 0)) {
    val bx = if (vehicle.blinkerDir < 0) left else left + vw - 7f
    drawCircle(color = Color(0xFFF59E0B), radius = 6f, center = Offset(bx + 3.5f, rearY))
  }
}

private fun DrawScope.drawSculptedCarGlassAndRoof(
  left: Float,
  top: Float,
  vw: Float,
  vh: Float,
  roofHighlight: Color,
  isOncoming: Boolean
) {
  val frontGlassY = if (isOncoming) top + vh * 0.57f else top + vh * 0.22f
  val rearGlassY = if (isOncoming) top + vh * 0.17f else top + vh * 0.67f
  val roofTop = if (isOncoming) top + vh * 0.30f else top + vh * 0.40f

  // Front windshield with diagonal sky reflection
  drawRoundRect(
    color = Color(0xFF0F172A),
    topLeft = Offset(left + vw * 0.13f, frontGlassY),
    size = Size(vw * 0.74f, vh * 0.19f),
    cornerRadius = CornerRadius(5f, 5f)
  )
  drawLine(
    color = Color.White.copy(alpha = 0.22f),
    start = Offset(left + vw * 0.22f, frontGlassY + vh * 0.03f),
    end = Offset(left + vw * 0.38f, frontGlassY + vh * 0.16f),
    strokeWidth = 3f
  )

  // Rear window
  drawRoundRect(
    color = Color(0xFF1E293B),
    topLeft = Offset(left + vw * 0.15f, rearGlassY),
    size = Size(vw * 0.70f, vh * 0.13f),
    cornerRadius = CornerRadius(4f, 4f)
  )

  // Raised roof panel with glossy specular center
  drawRoundRect(
    color = roofHighlight,
    topLeft = Offset(left + vw * 0.17f, roofTop),
    size = Size(vw * 0.66f, vh * 0.26f),
    cornerRadius = CornerRadius(6f, 6f)
  )
}

internal fun DrawScope.drawDetailedPlayerMotorcycle(
  bikeSpec: BikeSpec,
  cx: Float,
  cy: Float,
  roadWidth: Float,
  h: Float,
  leanDegrees: Float,
  isTurbo: Boolean,
  hasShield: Boolean,
  hasMagnet: Boolean,
  isNight: Boolean,
  pulse: Float
) {
  val bw = roadWidth * 0.092f
  val bh = h * 0.120f

  if (hasMagnet) {
    val r = bw * (1.28f + 0.12f * sin(pulse * 2f * PI).toFloat())
    drawCircle(
      color = Color(0xFFA855F7).copy(alpha = 0.25f),
      radius = r,
      center = Offset(cx, cy),
      style = Stroke(width = 4f)
    )
  }

  if (hasShield) {
    val r = bw * 1.12f
    drawCircle(color = Color(0xFF2EC4B6).copy(alpha = 0.22f), radius = r, center = Offset(cx, cy))
    drawCircle(color = Color(0xFF2EC4B6), radius = r, center = Offset(cx, cy), style = Stroke(width = 4f))
  }

  rotate(degrees = leanDegrees, pivot = Offset(cx, cy)) {
    // Dynamic headlight beam
    val beamLen = if (isNight) bh * 2.8f else bh * 1.25f
    val beamAlpha = if (isNight) 0.40f else 0.16f
    val beamPath = Path().apply {
      moveTo(cx - bw * 0.18f, cy - bh * 0.52f)
      lineTo(cx + bw * 0.18f, cy - bh * 0.52f)
      lineTo(cx + bw * 1.05f, cy - bh * 0.52f - beamLen)
      lineTo(cx - bw * 1.05f, cy - bh * 0.52f - beamLen)
      close()
    }
    drawPath(
      path = beamPath,
      brush = Brush.verticalGradient(
        colors = listOf(Color(0xFFFEF08A).copy(alpha = beamAlpha), Color.Transparent),
        startY = cy - bh * 0.52f,
        endY = cy - bh * 0.52f - beamLen
      )
    )

    // Ground shadow
    drawRoundRect(
      color = Color.Black.copy(alpha = 0.38f),
      topLeft = Offset(cx - bw * 0.38f + 5f, cy - bh * 0.46f + 7f),
      size = Size(bw * 0.76f, bh * 0.94f),
      cornerRadius = CornerRadius(12f, 12f)
    )

    // Dual chrome exhaust pipes
    drawRoundRect(
      color = Color(0xFF94A3B8),
      topLeft = Offset(cx - bw * 0.32f, cy + bh * 0.14f),
      size = Size(bw * 0.12f, bh * 0.34f),
      cornerRadius = CornerRadius(3f, 3f)
    )
    drawRoundRect(
      color = Color(0xFF94A3B8),
      topLeft = Offset(cx + bw * 0.20f, cy + bh * 0.14f),
      size = Size(bw * 0.12f, bh * 0.34f),
      cornerRadius = CornerRadius(3f, 3f)
    )

    // Front & rear rubber tires
    drawRoundRect(
      color = Color(0xFF090D16),
      topLeft = Offset(cx - bw * 0.16f, cy - bh * 0.52f),
      size = Size(bw * 0.32f, bh * 0.25f),
      cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
      color = Color(0xFF090D16),
      topLeft = Offset(cx - bw * 0.19f, cy + bh * 0.26f),
      size = Size(bw * 0.38f, bh * 0.26f),
      cornerRadius = CornerRadius(6f, 6f)
    )

    // Chrome headlight & handlebars
    drawCircle(color = Color(0xFFFEF08A), radius = bw * 0.14f, center = Offset(cx, cy - bh * 0.34f))
    drawLine(
      color = Color(0xFFE2E8F0),
      start = Offset(cx - bw * 0.58f, cy - bh * 0.25f),
      end = Offset(cx + bw * 0.58f, cy - bh * 0.25f),
      strokeWidth = 5f
    )
    // Hand grips
    drawLine(color = Color(0xFF0F172A), start = Offset(cx - bw * 0.58f, cy - bh * 0.25f), end = Offset(cx - bw * 0.42f, cy - bh * 0.25f), strokeWidth = 7f)
    drawLine(color = Color(0xFF0F172A), start = Offset(cx + bw * 0.42f, cy - bh * 0.25f), end = Offset(cx + bw * 0.58f, cy - bh * 0.25f), strokeWidth = 7f)

    // Sculpted bike fuel tank & frame
    drawRoundRect(
      color = Color(bikeSpec.primaryColorHex),
      topLeft = Offset(cx - bw * 0.32f, cy - bh * 0.30f),
      size = Size(bw * 0.64f, bh * 0.58f),
      cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
      color = Color(bikeSpec.accentColorHex),
      topLeft = Offset(cx - bw * 0.10f, cy - bh * 0.26f),
      size = Size(bw * 0.20f, bh * 0.28f),
      cornerRadius = CornerRadius(4f, 4f)
    )

    // Animated Nitro exhaust flames
    if (isTurbo) {
      val flameH = bh * (0.30f + 0.10f * sin(pulse * 32f))
      drawOval(color = Color(0xFF38BDF8), topLeft = Offset(cx - bw * 0.20f, cy + bh * 0.48f), size = Size(bw * 0.40f, flameH))
      drawOval(color = Color(0xFFE0F2FE), topLeft = Offset(cx - bw * 0.10f, cy + bh * 0.48f), size = Size(bw * 0.20f, flameH * 0.6f))
    }

    // Rider arms reaching handlebars & padded jacket shoulders
    drawLine(color = Color(0xFF1E293B), start = Offset(cx - bw * 0.34f, cy - bh * 0.02f), end = Offset(cx - bw * 0.48f, cy - bh * 0.24f), strokeWidth = 7f)
    drawLine(color = Color(0xFF1E293B), start = Offset(cx + bw * 0.34f, cy - bh * 0.02f), end = Offset(cx + bw * 0.48f, cy - bh * 0.24f), strokeWidth = 7f)
    drawRoundRect(
      color = Color(0xFF1E293B),
      topLeft = Offset(cx - bw * 0.43f, cy - bh * 0.09f),
      size = Size(bw * 0.86f, bh * 0.29f),
      cornerRadius = CornerRadius(11f, 11f)
    )

    // Glossy dual-tone rider helmet + tinted visor + specular highlight
    drawCircle(color = Color(bikeSpec.helmetColorHex), radius = bw * 0.31f, center = Offset(cx, cy + bh * 0.03f))
    drawArc(
      color = Color(0xFF0F172A),
      startAngle = 200f,
      sweepAngle = 140f,
      useCenter = false,
      topLeft = Offset(cx - bw * 0.23f, cy - bh * 0.09f),
      size = Size(bw * 0.46f, bw * 0.30f),
      style = Stroke(width = 4.5f)
    )
    drawCircle(
      color = Color.White.copy(alpha = 0.45f),
      radius = bw * 0.08f,
      center = Offset(cx - bw * 0.09f, cy + bh * 0.01f)
    )
  }
}
