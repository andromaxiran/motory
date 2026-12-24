package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.BikeSpec
import com.example.ui.theme.SaffronGold

@Composable
fun CoinBadge(
  coins: Int,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = MaterialTheme.colorScheme.surfaceVariant,
    tonalElevation = 4.dp
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Icon(
        imageVector = Icons.Filled.MonetizationOn,
        contentDescription = "سکه",
        tint = SaffronGold,
        modifier = Modifier.size(20.dp)
      )
      Text(
        text = coins.toString(),
        style = MaterialTheme.typography.titleMedium,
        color = SaffronGold
      )
    }
  }
}

@Composable
fun StarRow(
  stars: Int,
  maxStars: Int = 3,
  starSize: Dp = 20.dp,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(3.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    for (i in 1..maxStars) {
      val earned = i <= stars
      Icon(
        imageVector = if (earned) Icons.Filled.Star else Icons.Outlined.StarOutline,
        contentDescription = if (earned) "ستاره کسب‌شده" else "ستاره خالی",
        tint = if (earned) SaffronGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.size(starSize)
      )
    }
  }
}

@Composable
fun StatLevelBar(
  level: Int,
  maxLevel: Int = 5,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    for (i in 1..maxLevel) {
      val filled = i <= level
      Box(
        modifier = Modifier
          .weight(1f)
          .height(8.dp)
          .clip(RoundedCornerShape(4.dp))
          .background(
            if (filled) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
          )
      )
    }
  }
}

@Composable
fun BikeMiniPreviewCanvas(
  bikeSpec: BikeSpec,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(CircleShape)
      .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f))
      .border(1.5.dp, Color(bikeSpec.accentColorHex).copy(alpha = 0.55f), CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.size(52.dp)) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val bw = size.width * 0.46f
      val bh = size.height * 0.78f

      // Tires
      drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(cx - bw * 0.18f, cy - bh * 0.48f),
        size = Size(bw * 0.36f, bh * 0.25f),
        cornerRadius = CornerRadius(4f, 4f)
      )
      drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(cx - bw * 0.20f, cy + bh * 0.24f),
        size = Size(bw * 0.40f, bh * 0.26f),
        cornerRadius = CornerRadius(4f, 4f)
      )
      // Handlebars
      drawLine(
        color = Color(0xFFE2E8F0),
        start = Offset(cx - bw * 0.62f, cy - bh * 0.24f),
        end = Offset(cx + bw * 0.62f, cy - bh * 0.24f),
        strokeWidth = 4f
      )
      // Body & Tank
      drawRoundRect(
        color = Color(bikeSpec.primaryColorHex),
        topLeft = Offset(cx - bw * 0.34f, cy - bh * 0.28f),
        size = Size(bw * 0.68f, bh * 0.56f),
        cornerRadius = CornerRadius(8f, 8f)
      )
      drawRoundRect(
        color = Color(bikeSpec.accentColorHex),
        topLeft = Offset(cx - bw * 0.14f, cy - bh * 0.20f),
        size = Size(bw * 0.28f, bh * 0.20f),
        cornerRadius = CornerRadius(3f, 3f)
      )
      // Helmet
      drawCircle(
        color = Color(bikeSpec.helmetColorHex),
        radius = bw * 0.30f,
        center = Offset(cx, cy + bh * 0.04f)
      )
    }
  }
}

@Composable
fun StatSummaryChip(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center
    ) {
      Box(
        modifier = Modifier
          .size(8.dp)
          .clip(CircleShape)
          .background(accent)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "$label: $value",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
    }
  }
}
