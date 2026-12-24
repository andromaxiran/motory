package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.StageProgressEntity
import com.example.domain.model.DistrictTheme
import com.example.domain.model.GameCatalog
import com.example.domain.model.StageSpec
import com.example.ui.MotoriUiState
import com.example.ui.components.CoinBadge
import com.example.ui.components.StarRow
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.WarmBrick

@Composable
fun StageSelectScreen(
  uiState: MotoriUiState,
  onSelectStage: (Int) -> Unit,
  onBack: () -> Unit
) {
  val progressMap = uiState.stages.associateBy { it.stageNumber }
  val groupedStages = GameCatalog.stages.groupBy { it.district }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surface
          )
        )
      )
      .windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Top Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp)
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("stages_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.btn_back),
              modifier = Modifier.size(24.dp)
            )
          }
          Text(
            text = "نقشه مراحل شهر",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
          )
        }
        CoinBadge(coins = uiState.profile.coins)
      }

      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp)
          .weight(1f),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        DistrictTheme.entries.forEach { district ->
          val stagesInDistrict = groupedStages[district].orEmpty()
          item(key = "header_${district.name}") {
            DistrictHeader(district = district)
          }
          items(stagesInDistrict, key = { it.stageNumber }) { spec ->
            val progress = progressMap[spec.stageNumber]
              ?: StageProgressEntity(stageNumber = spec.stageNumber, unlocked = spec.stageNumber == 1)
            StageCard(
              spec = spec,
              progress = progress,
              onClick = { if (progress.unlocked) onSelectStage(spec.stageNumber) }
            )
          }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
      }
    }
  }
}

@Composable
private fun DistrictHeader(district: DistrictTheme) {
  val accent = when (district) {
    DistrictTheme.BAZAAR_DAY -> SaffronGold
    DistrictTheme.VALIASR_SUNSET -> WarmBrick
    DistrictTheme.OLD_BRIDGE_NIGHT -> PersianTurquoise
  }
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 8.dp, bottom = 2.dp)
  ) {
    Text(
      text = district.titleFa,
      style = MaterialTheme.typography.titleLarge,
      color = accent
    )
    Text(
      text = district.subtitleFa,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

@Composable
private fun StageCard(
  spec: StageSpec,
  progress: StageProgressEntity,
  onClick: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("stage_card_${spec.stageNumber}")
      .clickable(enabled = progress.unlocked, onClick = onClick),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (progress.unlocked) {
        MaterialTheme.colorScheme.surfaceVariant
      } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
      }
    )
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Surface(
        modifier = Modifier.size(50.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (progress.unlocked) PersianTurquoise else MaterialTheme.colorScheme.surface
      ) {
        Box(contentAlignment = Alignment.Center) {
          if (progress.unlocked) {
            Text(
              text = spec.stageNumber.toString(),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.background
            )
          } else {
            Icon(
              imageVector = Icons.Filled.Lock,
              contentDescription = "قفل شده",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(22.dp)
            )
          }
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = spec.titleFa,
            style = MaterialTheme.typography.titleMedium,
            color = if (progress.unlocked) {
              MaterialTheme.colorScheme.onSurface
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            }
          )
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "مسافت: ${spec.distanceMeters} متر",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          if (spec.hasOncomingLane) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
              Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = SaffronGold,
                modifier = Modifier.size(14.dp)
              )
              Text(
                text = "لاین خلاف",
                style = MaterialTheme.typography.bodyMedium,
                color = SaffronGold
              )
            }
          }
        }
        if (progress.bestScore > 0) {
          Text(
            text = "رکورد: ${progress.bestScore} امتیاز  •  بهترین لایی: ${progress.bestNearMisses}",
            style = MaterialTheme.typography.bodyMedium,
            color = PersianTurquoise
          )
        }
      }

      Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        StarRow(stars = progress.stars)
        if (progress.unlocked) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = "شروع مرحله",
            tint = SaffronGold,
            modifier = Modifier.size(22.dp)
          )
        }
      }
    }
  }
}
