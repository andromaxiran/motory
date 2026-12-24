package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.domain.model.DistrictTheme
import kotlin.math.PI
import kotlin.math.sin

private data class DistrictPalette(
  val sidewalkA: Color,
  val sidewalkB: Color,
  val brickBase: Color,
  val brickDark: Color,
  val tileTurquoise: Color,
  val tileGold: Color
)

internal fun DrawScope.drawDetailedSidewalksAndOldCity(
  w: Float,
  h: Float,
  roadLeft: Float,
  roadRight: Float,
  scrollOffset: Float,
  district: DistrictTheme
) {
  val palette = when (district) {
    DistrictTheme.BAZAAR_DAY -> DistrictPalette(
      sidewalkA = Color(0xFFDCC9AA),
      sidewalkB = Color(0xFFCBB492),
      brickBase = Color(0xFFC98650),
      brickDark = Color(0xFF8C4F27),
      tileTurquoise = Color(0xFF14B8A6),
      tileGold = Color(0xFFF59E0B)
    )
    DistrictTheme.VALIASR_SUNSET -> DistrictPalette(
      sidewalkA = Color(0xFFB79B7D),
      sidewalkB = Color(0xFFA38567),
      brickBase = Color(0xFF9B5A38),
      brickDark = Color(0xFF63341D),
      tileTurquoise = Color(0xFF0D9488),
      tileGold = Color(0xFFFBBF24)
    )
    DistrictTheme.OLD_BRIDGE_NIGHT -> DistrictPalette(
      sidewalkA = Color(0xFF283142),
      sidewalkB = Color(0xFF202736),
      brickBase = Color(0xFF3E2D26),
      brickDark = Color(0xFF231814),
      tileTurquoise = Color(0xFF0EA5E9),
      tileGold = Color(0xFFF59E0B)
    )
  }
  val (sidewalkA, sidewalkB, brickBase, brickDark, tileTurquoise, tileGold) = palette

  // Sidewalk base fill
  drawRect(color = sidewalkA, topLeft = Offset(0f, 0f), size = Size(roadLeft, h))
  drawRect(color = sidewalkA, topLeft = Offset(roadRight, 0f), size = Size(w - roadRight, h))

  // Sidewalk paving stone grid (موزاییک پیاده‌رو)
  val tileH = h * 0.055f
  val tileScroll = (scrollOffset * 5f % 1f) * tileH
  var ty = tileScroll - tileH
  var tileRow = 0
  while (ty < h + tileH) {
    if (tileRow % 2 == 0) {
      drawRect(
        color = sidewalkB.copy(alpha = 0.45f),
        topLeft = Offset(0f, ty),
        size = Size(roadLeft, tileH * 0.5f)
      )
      drawRect(
        color = sidewalkB.copy(alpha = 0.45f),
        topLeft = Offset(roadRight, ty),
        size = Size(w - roadRight, tileH * 0.5f)
      )
    }
    drawLine(
      color = Color.Black.copy(alpha = 0.10f),
      start = Offset(0f, ty),
      end = Offset(roadLeft, ty),
      strokeWidth = 1.2f
    )
    drawLine(
      color = Color.Black.copy(alpha = 0.10f),
      start = Offset(roadRight, ty),
      end = Offset(w, ty),
      strokeWidth = 1.2f
    )
    ty += tileH
    tileRow++
  }

  // Iconic Tehran curb blocks & concrete water channel ("جوب آب")
  val curbW = roadLeft * 0.15f
  val jubeW = roadLeft * 0.12f
  val jubeColor = when (district) {
    DistrictTheme.BAZAAR_DAY -> Color(0xFF475569)
    DistrictTheme.VALIASR_SUNSET -> Color(0xFF334155)
    DistrictTheme.OLD_BRIDGE_NIGHT -> Color(0xFF0F172A)
  }

  // Left & Right water channels
  drawRect(color = jubeColor, topLeft = Offset(roadLeft - curbW - jubeW, 0f), size = Size(jubeW, h))
  drawRect(color = jubeColor, topLeft = Offset(roadRight + curbW, 0f), size = Size(jubeW, h))
  // Water shimmer line inside jube
  val shimmerColor = if (district == DistrictTheme.OLD_BRIDGE_NIGHT) {
    Color(0xFF38BDF8).copy(alpha = 0.25f)
  } else {
    Color(0xFF7DD3FC).copy(alpha = 0.35f)
  }
  drawLine(
    color = shimmerColor,
    start = Offset(roadLeft - curbW - jubeW * 0.5f, 0f),
    end = Offset(roadLeft - curbW - jubeW * 0.5f, h),
    strokeWidth = 2f
  )
  drawLine(
    color = shimmerColor,
    start = Offset(roadRight + curbW + jubeW * 0.5f, 0f),
    end = Offset(roadRight + curbW + jubeW * 0.5f, h),
    strokeWidth = 2f
  )

  // Alternating painted Tehran curb stones (جدول خیابان)
  val curbSegH = h * 0.07f
  val curbOffset = (scrollOffset * 4f % 1f) * curbSegH
  var cy = curbOffset - curbSegH
  var cIdx = 0
  while (cy < h + curbSegH) {
    val isEven = cIdx % 2 == 0
    val cColor = when (district) {
      DistrictTheme.BAZAAR_DAY -> if (isEven) Color(0xFFEAB308) else Color(0xFF1E293B)
      DistrictTheme.VALIASR_SUNSET -> if (isEven) Color(0xFFF8FAFC) else Color(0xFF0F766E)
      DistrictTheme.OLD_BRIDGE_NIGHT -> if (isEven) Color(0xFFF59E0B) else Color(0xFF1E293B)
    }
    drawRect(
      color = cColor,
      topLeft = Offset(roadLeft - curbW, cy),
      size = Size(curbW, curbSegH)
    )
    drawRect(
      color = cColor,
      topLeft = Offset(roadRight, cy),
      size = Size(curbW, curbSegH)
    )

    // Metal pedestrian bridge grates over the water channel every 4 curb blocks
    if (cIdx % 4 == 0) {
      drawRect(
        color = Color(0xFF94A3B8),
        topLeft = Offset(roadLeft - curbW - jubeW - 2f, cy + 2f),
        size = Size(jubeW + 4f, curbSegH * 0.75f)
      )
      drawRect(
        color = Color(0xFF94A3B8),
        topLeft = Offset(roadRight + curbW - 2f, cy + 2f),
        size = Size(jubeW + 4f, curbSegH * 0.75f)
      )
    }
    cy += curbSegH
    cIdx++
  }

  // Historic Iranian brick buildings, arches, awnings & plane trees
  val segmentH = h * 0.30f
  val startY = (scrollOffset * segmentH) - segmentH
  var y = startY
  var idx = 0
  while (y < h + segmentH) {
    val buildingW = roadLeft * 0.64f
    val buildingH = segmentH * 0.84f
    val bTop = y + segmentH * 0.08f

    // --- LEFT HISTORIC BUILDING ---
    drawHistoricFacade(
      x = 0f,
      y = bTop,
      width = buildingW,
      height = buildingH,
      isLeft = true,
      brickBase = brickBase,
      brickDark = brickDark,
      tileTurquoise = tileTurquoise,
      tileGold = tileGold,
      hasAwning = idx % 2 == 0,
      isNight = district == DistrictTheme.OLD_BRIDGE_NIGHT
    )

    // --- RIGHT HISTORIC BUILDING ---
    drawHistoricFacade(
      x = w - buildingW,
      y = bTop,
      width = buildingW,
      height = buildingH,
      isLeft = false,
      brickBase = brickBase,
      brickDark = brickDark,
      tileTurquoise = tileTurquoise,
      tileGold = tileGold,
      hasAwning = idx % 2 == 1,
      isNight = district == DistrictTheme.OLD_BRIDGE_NIGHT
    )

    // --- PLANE TREES (درختان چنار) OR NIGHT STREETLAMPS ---
    if (district != DistrictTheme.OLD_BRIDGE_NIGHT) {
      val treeXLeft = roadLeft - curbW - jubeW * 0.8f
      val treeXRight = roadRight + curbW + jubeW * 0.8f
      val treeY = y + segmentH * 0.50f
      val treeRadius = roadLeft * 0.30f
      drawPlaneTree(
        cx = treeXLeft,
        cy = treeY,
        radius = treeRadius,
        isAutumn = district == DistrictTheme.VALIASR_SUNSET
      )
      drawPlaneTree(
        cx = treeXRight,
        cy = treeY + segmentH * 0.25f,
        radius = treeRadius,
        isAutumn = district == DistrictTheme.VALIASR_SUNSET
      )
    } else {
      // Vintage Tehran wrought-iron streetlamp poles
      val lampY = y + segmentH * 0.45f
      drawCircle(color = Color(0xFF0F172A), radius = 5f, center = Offset(roadLeft - curbW * 1.4f, lampY))
      drawCircle(color = Color(0xFFFDE68A), radius = 4f, center = Offset(roadLeft - curbW * 0.6f, lampY))
      drawCircle(color = Color(0xFF0F172A), radius = 5f, center = Offset(roadRight + curbW * 1.4f, lampY))
      drawCircle(color = Color(0xFFFDE68A), radius = 4f, center = Offset(roadRight + curbW * 0.6f, lampY))
    }

    y += segmentH
    idx++
  }

  // Drifting autumn plane leaves in District 2
  if (district == DistrictTheme.VALIASR_SUNSET) {
    for (i in 0..7) {
      val lx = ((i * 0.137f + sin(scrollOffset * 2f * PI + i).toFloat() * 0.04f) % 1f) * w
      val ly = ((scrollOffset * 1.4f + i * 0.17f) % 1f) * h
      drawOval(
        color = if (i % 2 == 0) Color(0xFFF59E0B).copy(alpha = 0.6f) else Color(0xFFEA580C).copy(alpha = 0.55f),
        topLeft = Offset(lx, ly),
        size = Size(8f, 5f)
      )
    }
  }
}

private fun DrawScope.drawHistoricFacade(
  x: Float,
  y: Float,
  width: Float,
  height: Float,
  isLeft: Boolean,
  brickBase: Color,
  brickDark: Color,
  tileTurquoise: Color,
  tileGold: Color,
  hasAwning: Boolean,
  isNight: Boolean
) {
  // Rooftop ledge shadow
  drawRoundRect(
    color = Color.Black.copy(alpha = 0.25f),
    topLeft = Offset(x + (if (isLeft) 4f else -4f), y + 5f),
    size = Size(width, height),
    cornerRadius = CornerRadius(6f, 6f)
  )

  // Brick main mass
  drawRoundRect(
    color = brickBase,
    topLeft = Offset(x, y),
    size = Size(width, height),
    cornerRadius = CornerRadius(5f, 5f)
  )

  // Brick courses texture
  for (row in 1..4) {
    val lineY = y + height * (row / 5f)
    drawLine(
      color = brickDark.copy(alpha = 0.35f),
      start = Offset(x + 2f, lineY),
      end = Offset(x + width - 2f, lineY),
      strokeWidth = 1.5f
    )
  }

  // Persian turquoise & gold tile frieze facing the street
  val tileStripX = if (isLeft) x + width * 0.72f else x + width * 0.08f
  drawRect(
    color = tileTurquoise,
    topLeft = Offset(tileStripX, y + height * 0.06f),
    size = Size(width * 0.20f, height * 0.88f)
  )
  // Geometric tile diamonds along the turquoise band
  for (d in 0..3) {
    val dy = y + height * (0.18f + d * 0.20f)
    drawCircle(
      color = tileGold,
      radius = width * 0.045f,
      center = Offset(tileStripX + width * 0.10f, dy)
    )
  }

  // Arched shop doorway recess
  val recessX = if (isLeft) x + width * 0.10f else x + width * 0.36f
  drawRoundRect(
    color = brickDark,
    topLeft = Offset(recessX, y + height * 0.16f),
    size = Size(width * 0.54f, height * 0.68f),
    cornerRadius = CornerRadius(14f, 14f)
  )

  // Glowing shop window at night or shuttered bazaar shop during day
  val shopLightColor = if (isNight) Color(0xFFFDE047).copy(alpha = 0.55f) else Color(0xFF475569).copy(alpha = 0.65f)
  drawRoundRect(
    color = shopLightColor,
    topLeft = Offset(recessX + width * 0.08f, y + height * 0.24f),
    size = Size(width * 0.38f, height * 0.52f),
    cornerRadius = CornerRadius(8f, 8f)
  )

  // Striped bazaar fabric awning extending slightly toward sidewalk
  if (hasAwning) {
    val awningX = if (isLeft) x + width * 0.75f else x - width * 0.28f
    val awningW = width * 0.52f
    val awningY = y + height * 0.22f
    val awningH = height * 0.56f
    drawRoundRect(
      color = Color(0xFFB91C1C),
      topLeft = Offset(awningX, awningY),
      size = Size(awningW, awningH),
      cornerRadius = CornerRadius(4f, 4f)
    )
    for (s in 0..2) {
      drawRect(
        color = Color(0xFFFEF3C7),
        topLeft = Offset(awningX, awningY + s * (awningH / 3f) + awningH * 0.08f),
        size = Size(awningW, awningH * 0.14f)
      )
    }
  }
}

private fun DrawScope.drawPlaneTree(
  cx: Float,
  cy: Float,
  radius: Float,
  isAutumn: Boolean
) {
  val outer = if (isAutumn) Color(0xFFD97706) else Color(0xFF2F6F31)
  val mid = if (isAutumn) Color(0xFFF59E0B) else Color(0xFF4D8B43)
  val highlight = if (isAutumn) Color(0xFFFDE047) else Color(0xFF74B757)

  // Soft cast shadow on sidewalk/road edge
  drawCircle(
    color = Color.Black.copy(alpha = 0.24f),
    radius = radius * 1.05f,
    center = Offset(cx + 7f, cy + 9f)
  )
  // Trunk visible near base
  drawCircle(
    color = Color(0xFF5C4033),
    radius = radius * 0.26f,
    center = Offset(cx, cy + 2f)
  )
  // Layered foliage clusters
  drawCircle(color = outer.copy(alpha = 0.95f), radius = radius, center = Offset(cx, cy))
  drawCircle(color = mid.copy(alpha = 0.92f), radius = radius * 0.74f, center = Offset(cx - radius * 0.18f, cy - radius * 0.16f))
  drawCircle(color = mid.copy(alpha = 0.90f), radius = radius * 0.62f, center = Offset(cx + radius * 0.22f, cy + radius * 0.12f))
  drawCircle(color = highlight.copy(alpha = 0.85f), radius = radius * 0.36f, center = Offset(cx - radius * 0.20f, cy - radius * 0.22f))
}

internal fun DrawScope.drawDetailedRoadSurface(
  h: Float,
  roadLeft: Float,
  roadWidth: Float,
  laneCount: Int,
  hasOncomingLane: Boolean,
  scrollOffset: Float,
  district: DistrictTheme,
  isTurbo: Boolean
) {
  val (asphaltDark, asphaltMid, trackShade) = when (district) {
    DistrictTheme.BAZAAR_DAY -> Triple(Color(0xFF313744), Color(0xFF3E4554), Color(0xFF282D38))
    DistrictTheme.VALIASR_SUNSET -> Triple(Color(0xFF2A2D39), Color(0xFF373A4A), Color(0xFF21242E))
    DistrictTheme.OLD_BRIDGE_NIGHT -> Triple(Color(0xFF131722), Color(0xFF1C2232), Color(0xFF0E121B))
  }

  // Subtle horizontal asphalt crown shading (brighter in center, darker near curbs)
  drawRect(
    brush = Brush.horizontalGradient(
      colors = listOf(asphaltDark, asphaltMid, asphaltDark),
      startX = roadLeft,
      endX = roadLeft + roadWidth
    ),
    topLeft = Offset(roadLeft, 0f),
    size = Size(roadWidth, h)
  )

  // Longitudinal tire-wear tracks in every lane
  val laneW = roadWidth / laneCount
  for (lane in 0 until laneCount) {
    val laneStart = roadLeft + lane * laneW
    drawRect(
      color = trackShade.copy(alpha = 0.45f),
      topLeft = Offset(laneStart + laneW * 0.22f, 0f),
      size = Size(laneW * 0.16f, h)
    )
    drawRect(
      color = trackShade.copy(alpha = 0.45f),
      topLeft = Offset(laneStart + laneW * 0.62f, 0f),
      size = Size(laneW * 0.16f, h)
    )
  }

  // Subtle asphalt pebble/grain speckles scrolling with road
  val specklePeriod = h * 0.22f
  var sy = (scrollOffset * specklePeriod) - specklePeriod
  var sRow = 0
  while (sy < h + specklePeriod) {
    for (col in 0..4) {
      val sx = roadLeft + roadWidth * (0.10f + ((col * 0.19f + sRow * 0.07f) % 0.82f))
      drawCircle(
        color = Color.White.copy(alpha = 0.045f),
        radius = 2f,
        center = Offset(sx, sy + (col * 17f % specklePeriod))
      )
    }
    // Periodic manhole cover (دریچه فاضلاب) in center lane
    if (sRow % 3 == 0) {
      val mhX = roadLeft + roadWidth * 0.56f
      drawCircle(
        color = Color(0xFF1E293B),
        radius = laneW * 0.12f,
        center = Offset(mhX, sy + specklePeriod * 0.5f)
      )
      drawCircle(
        color = Color(0xFF475569),
        radius = laneW * 0.09f,
        center = Offset(mhX, sy + specklePeriod * 0.5f),
        style = Stroke(width = 2f)
      )
    }
    sy += specklePeriod
    sRow++
  }

  // Shoulder boundary stripes
  drawLine(
    color = Color(0xFFFBBF24).copy(alpha = 0.85f),
    start = Offset(roadLeft + 4f, 0f),
    end = Offset(roadLeft + 4f, h),
    strokeWidth = 3.5f
  )
  drawLine(
    color = Color(0xFFFBBF24).copy(alpha = 0.85f),
    start = Offset(roadLeft + roadWidth - 4f, 0f),
    end = Offset(roadLeft + roadWidth - 4f, h),
    strokeWidth = 3.5f
  )

  // Lane dividers + Cat's-eye road reflectors (چشم‌گربه‌ای)
  val dashSegment = h * 0.14f
  val dashLen = dashSegment * 0.52f
  val offset = scrollOffset * dashSegment

  for (lane in 1 until laneCount) {
    val lx = roadLeft + roadWidth * (lane.toFloat() / laneCount)
    if (hasOncomingLane && lane == 1) {
      drawLine(
        color = Color(0xFFFACC15),
        start = Offset(lx - 4f, 0f),
        end = Offset(lx - 4f, h),
        strokeWidth = 3.5f
      )
      drawLine(
        color = Color(0xFFFACC15),
        start = Offset(lx + 4f, 0f),
        end = Offset(lx + 4f, h),
        strokeWidth = 3.5f
      )
      // Glowing amber cat's-eyes along double yellow median
      var cy = offset - dashSegment
      while (cy < h + dashSegment) {
        drawCircle(
          color = Color(0xFFF97316),
          radius = 3.2f,
          center = Offset(lx, cy + dashLen * 0.5f)
        )
        cy += dashSegment
      }
    } else {
      var dy = offset - dashSegment
      while (dy < h + dashSegment) {
        drawLine(
          color = Color.White.copy(alpha = 0.72f),
          start = Offset(lx, dy),
          end = Offset(lx, dy + dashLen),
          strokeWidth = 4.2f
        )
        drawCircle(
          color = Color(0xFFE0F2FE).copy(alpha = 0.65f),
          radius = 2.5f,
          center = Offset(lx, dy + dashLen + (dashSegment - dashLen) * 0.5f)
        )
        dy += dashSegment
      }
    }
  }

  // Painted directional road arrows periodically
  val arrowPeriod = h * 0.65f
  val arrowY = ((scrollOffset * 0.25f) % 1f) * arrowPeriod
  for (lane in 0 until laneCount) {
    val isOncoming = hasOncomingLane && lane == 0
    val ax = roadLeft + (lane + 0.5f) * laneW
    var ay = arrowY - arrowPeriod * 0.3f
    while (ay < h + arrowPeriod) {
      drawRoadArrow(cx = ax, cy = ay, laneWidth = laneW, pointingDown = isOncoming)
      ay += arrowPeriod
    }
  }

  // Turbo speed wind lines
  if (isTurbo) {
    for (i in 0..6) {
      val sx = roadLeft + roadWidth * (0.08f + i * 0.14f)
      val sy2 = ((scrollOffset * 2.8f + i * 0.19f) % 1f) * h
      drawLine(
        color = Color(0xFF38BDF8).copy(alpha = 0.42f),
        start = Offset(sx, sy2),
        end = Offset(sx, sy2 + h * 0.14f),
        strokeWidth = 2.8f
      )
    }
  }
}

private fun DrawScope.drawRoadArrow(
  cx: Float,
  cy: Float,
  laneWidth: Float,
  pointingDown: Boolean
) {
  val dir = if (pointingDown) 1f else -1f
  val stemHalf = laneWidth * 0.16f
  val headW = laneWidth * 0.14f
  val color = Color.White.copy(alpha = 0.14f)

  drawLine(
    color = color,
    start = Offset(cx, cy - dir * stemHalf),
    end = Offset(cx, cy + dir * stemHalf),
    strokeWidth = 4.5f
  )
  val headPath = Path().apply {
    moveTo(cx, cy + dir * (stemHalf + headW * 0.8f))
    lineTo(cx - headW, cy + dir * (stemHalf * 0.3f))
    lineTo(cx + headW, cy + dir * (stemHalf * 0.3f))
    close()
  }
  drawPath(headPath, color = color)
}

internal fun DrawScope.drawDetailedNightLamps(
  w: Float,
  h: Float,
  roadLeft: Float,
  roadRight: Float,
  scrollOffset: Float
) {
  val spacing = h * 0.30f
  var y = (scrollOffset * spacing) - spacing * 0.5f
  while (y < h + spacing) {
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color(0xFFFDE68A).copy(alpha = 0.34f), Color.Transparent),
        center = Offset(roadLeft, y),
        radius = w * 0.24f
      ),
      radius = w * 0.24f,
      center = Offset(roadLeft, y)
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color(0xFFFDE68A).copy(alpha = 0.34f), Color.Transparent),
        center = Offset(roadRight, y),
        radius = w * 0.24f
      ),
      radius = w * 0.24f,
      center = Offset(roadRight, y)
    )
    y += spacing
  }
}
