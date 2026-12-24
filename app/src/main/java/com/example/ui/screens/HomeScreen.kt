package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.model.GameCatalog
import com.example.ui.MotoriUiState
import com.example.ui.components.BikeMiniPreviewCanvas
import com.example.ui.components.CoinBadge
import com.example.ui.components.StatSummaryChip
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.WarmBrick

@Composable
fun HomeScreen(
  uiState: MotoriUiState,
  onQuickPlayStage: (Int) -> Unit,
  onOpenStages: () -> Unit,
  onOpenGarage: () -> Unit,
  onToggleSound: () -> Unit,
  onToggleHaptics: () -> Unit
) {
  val selectedBike = GameCatalog.getBike(uiState.profile.selectedBikeId)
  val nextStage = GameCatalog.getStage(uiState.latestAvailableStage)
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_hero_tehran)
  } else null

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
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 620.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // Top Status Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          CoinBadge(coins = uiState.profile.coins)
          Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceVariant
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = stringResource(R.string.label_stars),
                tint = SaffronGold,
                modifier = Modifier.size(18.dp)
              )
              Text(
                text = "${uiState.totalStars} / ${uiState.maxStars}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }

        // Hero Banner Card with generated historic Tehran artwork
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp)),
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(16f / 9f)
          ) {
            AsyncImage(
              model = R.drawable.img_hero_tehran,
              contentDescription = stringResource(R.string.hero_banner_desc),
              placeholder = previewPainter,
              error = previewPainter,
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(
                      Color.Transparent,
                      Color(0xCC111827)
                    )
                  )
                )
            )
            Column(
              modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(18.dp)
            ) {
              Text(
                text = "موتوری: خیابان‌های قدیم",
                style = MaterialTheme.typography.displayMedium,
                color = Color.White
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "لایی‌کشی پرهیجان بین ماشین‌های ایرانی در تهران قدیم",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE2E8F0)
              )
              Spacer(modifier = Modifier.height(6.dp))
              Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xAA1C2436)
              ) {
                Text(
                  text = "سازنده: احمد شمسایی",
                  style = MaterialTheme.typography.labelLarge,
                  color = SaffronGold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
              }
            }
          }
        }

        // Active Bike & Stage Summary Card
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            BikeMiniPreviewCanvas(
              bikeSpec = selectedBike,
              modifier = Modifier.size(64.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "موتور فعال: ${selectedBike.nameFa}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "مرحله ${nextStage.stageNumber}: ${nextStage.titleFa}",
                style = MaterialTheme.typography.bodyMedium,
                color = PersianTurquoise
              )
            }
          }
        }

        // Primary CTA Button
        Button(
          onClick = { onQuickPlayStage(nextStage.stageNumber) },
          modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .testTag("home_play_button"),
          shape = RoundedCornerShape(18.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = SaffronGold,
            contentColor = MaterialTheme.colorScheme.background
          )
        ) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(26.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "شروع مرحله ${nextStage.stageNumber}",
            style = MaterialTheme.typography.titleLarge
          )
        }

        // Secondary Action Buttons (Stages & Garage)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          OutlinedButton(
            onClick = onOpenStages,
            modifier = Modifier
              .weight(1f)
              .height(54.dp)
              .testTag("home_stages_button"),
            shape = RoundedCornerShape(16.dp)
          ) {
            Icon(
              imageVector = Icons.Filled.Map,
              contentDescription = null,
              tint = PersianTurquoise,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.btn_stages),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface
            )
          }

          OutlinedButton(
            onClick = onOpenGarage,
            modifier = Modifier
              .weight(1f)
              .height(54.dp)
              .testTag("home_garage_button"),
            shape = RoundedCornerShape(16.dp)
          ) {
            Icon(
              imageVector = Icons.Filled.Build,
              contentDescription = null,
              tint = WarmBrick,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.btn_garage),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        }

        // Records Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          StatSummaryChip(
            label = "بهترین امتیاز",
            value = uiState.profile.highScore.toString(),
            accent = PersianTurquoise,
            modifier = Modifier.weight(1f)
          )
          StatSummaryChip(
            label = "کل لایی‌ها",
            value = uiState.profile.totalNearMisses.toString(),
            accent = SaffronGold,
            modifier = Modifier.weight(1f)
          )
        }

        // Sound & Haptics Settings + Gameplay Tip
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          FilterChip(
            selected = uiState.profile.soundEnabled,
            onClick = onToggleSound,
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("toggle_sound_chip"),
            label = {
              Text(
                text = if (uiState.profile.soundEnabled) "افکت صوتی: روشن" else "افکت صوتی: خاموش",
                style = MaterialTheme.typography.bodyMedium
              )
            },
            leadingIcon = {
              Icon(
                imageVector = if (uiState.profile.soundEnabled) {
                  Icons.AutoMirrored.Filled.VolumeUp
                } else {
                  Icons.AutoMirrored.Filled.VolumeOff
                },
                contentDescription = null,
                modifier = Modifier.size(18.dp)
              )
            }
          )

          FilterChip(
            selected = uiState.profile.hapticsEnabled,
            onClick = onToggleHaptics,
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("toggle_haptics_chip"),
            label = {
              Text(
                text = if (uiState.profile.hapticsEnabled) "لرزش: روشن" else "لرزش: خاموش",
                style = MaterialTheme.typography.bodyMedium
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.Vibration,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
              )
            }
          )
        }

        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
          )
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Text(
              text = "نکته حرفه‌ای لایی‌کشی",
              style = MaterialTheme.typography.titleMedium,
              color = SaffronGold
            )
            Text(
              text = "از فاصله نزدیک کنار پیکان، تاکسی و نیسان آبی با سرعت بالا رد شو تا کومبو بگیری و نوار توربو پر شود! با کشیدن انگشت روی صفحه یا دکمه‌های پایین فرمان بده.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("creator_credit_banner"),
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        ) {
          Text(
            text = "طراحی و ساخت: احمد شمسایی",
            style = MaterialTheme.typography.titleMedium,
            color = PersianTurquoise,
            textAlign = TextAlign.Center,
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 10.dp)
          )
        }
      }
    }
  }
}
