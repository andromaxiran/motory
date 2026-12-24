package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.BikeProgressEntity
import com.example.domain.model.BikeSpec
import com.example.domain.model.GameCatalog
import com.example.domain.model.UpgradeStat
import com.example.ui.MotoriUiState
import com.example.ui.components.BikeMiniPreviewCanvas
import com.example.ui.components.CoinBadge
import com.example.ui.components.StatLevelBar
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.WarmBrick

@Composable
fun GarageScreen(
  uiState: MotoriUiState,
  onSelectBike: (String) -> Unit,
  onPurchaseBike: (String) -> Unit,
  onUpgradeStat: (String, UpgradeStat) -> Unit,
  onClearToast: () -> Unit,
  onBack: () -> Unit
) {
  var inspectedBikeId by remember(uiState.profile.selectedBikeId) {
    mutableStateOf(uiState.profile.selectedBikeId)
  }
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.toastMessage) {
    val msg = uiState.toastMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      onClearToast()
    }
  }

  val progressMap = uiState.bikes.associateBy { it.bikeId }
  val inspectedSpec = GameCatalog.getBike(inspectedBikeId)
  val inspectedProgress = progressMap[inspectedSpec.id]
    ?: BikeProgressEntity(bikeId = inspectedSpec.id, unlocked = inspectedSpec.priceCoins == 0)
  val isSelected = uiState.profile.selectedBikeId == inspectedSpec.id

  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_garage_tehran)
  } else null

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    contentWindowInsets = WindowInsets.safeDrawing
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp)
          .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        // Top Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.testTag("garage_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.btn_back),
                modifier = Modifier.size(24.dp)
              )
            }
            Text(
              text = stringResource(R.string.btn_garage),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground
            )
          }
          CoinBadge(coins = uiState.profile.coins)
        }

        // Garage Atmospheric Banner
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(20.dp))
            .aspectRatio(16f / 7.5f)
        ) {
          AsyncImage(
            model = R.drawable.img_garage_tehran,
            contentDescription = stringResource(R.string.garage_banner_desc),
            placeholder = previewPainter,
            error = previewPainter,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.horizontalGradient(
                  colors = listOf(Color(0xDD111827), Color(0x55111827))
                )
              )
          )
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            BikeMiniPreviewCanvas(
              bikeSpec = inspectedSpec,
              modifier = Modifier.size(72.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = inspectedSpec.nameFa,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = inspectedSpec.taglineFa,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE2E8F0)
              )
            }
          }
        }

        // Horizontal Bike Selector
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(GameCatalog.bikes, key = { it.id }) { bike ->
            val progress = progressMap[bike.id]
              ?: BikeProgressEntity(bikeId = bike.id, unlocked = bike.priceCoins == 0)
            BikeSelectorCard(
              spec = bike,
              progress = progress,
              isInspected = bike.id == inspectedBikeId,
              isEquipped = bike.id == uiState.profile.selectedBikeId,
              onClick = { inspectedBikeId = bike.id }
            )
          }
        }

        // Equip or Purchase Action
        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
          if (!inspectedProgress.unlocked) {
            val canAfford = uiState.profile.coins >= inspectedSpec.priceCoins
            Button(
              onClick = { onPurchaseBike(inspectedSpec.id) },
              enabled = canAfford,
              modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("garage_buy_bike_button"),
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = SaffronGold,
                contentColor = MaterialTheme.colorScheme.background
              )
            ) {
              Icon(
                imageVector = Icons.Filled.ShoppingCart,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "خرید موتور (${inspectedSpec.priceCoins} سکه)",
                style = MaterialTheme.typography.titleMedium
              )
            }
          } else if (!isSelected) {
            Button(
              onClick = { onSelectBike(inspectedSpec.id) },
              modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("garage_select_bike_button"),
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = PersianTurquoise,
                contentColor = MaterialTheme.colorScheme.background
              )
            ) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "انتخاب برای مسابقه",
                style = MaterialTheme.typography.titleMedium
              )
            }
          } else {
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = EmeraldSuccess.copy(alpha = 0.18f))
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 13.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = EmeraldSuccess,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "این موتور هم‌اکنون انتخاب شده است",
                  style = MaterialTheme.typography.titleMedium,
                  color = EmeraldSuccess
                )
              }
            }
          }
        }

        // 4 Upgrade Rows
        Column(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Text(
            text = "ارتقای قطعات موتور",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
          )
          UpgradeStat.entries.forEach { stat ->
            val currentLevel = when (stat) {
              UpgradeStat.SPEED -> inspectedProgress.speedLevel
              UpgradeStat.HANDLING -> inspectedProgress.handlingLevel
              UpgradeStat.ARMOR -> inspectedProgress.armorLevel
              UpgradeStat.TURBO -> inspectedProgress.turboLevel
            }
            val accent = when (stat) {
              UpgradeStat.SPEED -> SaffronGold
              UpgradeStat.HANDLING -> PersianTurquoise
              UpgradeStat.ARMOR -> WarmBrick
              UpgradeStat.TURBO -> Color(0xFF38BDF8)
            }
            UpgradeStatRow(
              stat = stat,
              currentLevel = currentLevel,
              unlocked = inspectedProgress.unlocked,
              playerCoins = uiState.profile.coins,
              accentColor = accent,
              onUpgrade = { onUpgradeStat(inspectedSpec.id, stat) }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun BikeSelectorCard(
  spec: BikeSpec,
  progress: BikeProgressEntity,
  isInspected: Boolean,
  isEquipped: Boolean,
  onClick: () -> Unit
) {
  Card(
    modifier = Modifier
      .width(142.dp)
      .testTag("garage_bike_card_${spec.id}")
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isInspected) {
        MaterialTheme.colorScheme.surfaceVariant
      } else {
        MaterialTheme.colorScheme.surface
      }
    ),
    border = if (isInspected) BorderStroke(2.dp, PersianTurquoise) else null
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      BikeMiniPreviewCanvas(
        bikeSpec = spec,
        modifier = Modifier.size(54.dp)
      )
      Text(
        text = spec.nameFa,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1
      )
      if (!progress.unlocked) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = SaffronGold,
            modifier = Modifier.size(14.dp)
          )
          Text(
            text = "${spec.priceCoins} سکه",
            style = MaterialTheme.typography.bodyMedium,
            color = SaffronGold
          )
        }
      } else if (isEquipped) {
        Text(
          text = "فعال",
          style = MaterialTheme.typography.bodyMedium,
          color = EmeraldSuccess
        )
      } else {
        Text(
          text = "باز شده",
          style = MaterialTheme.typography.bodyMedium,
          color = PersianTurquoise
        )
      }
    }
  }
}

@Composable
private fun UpgradeStatRow(
  stat: UpgradeStat,
  currentLevel: Int,
  unlocked: Boolean,
  playerCoins: Int,
  accentColor: Color,
  onUpgrade: () -> Unit
) {
  val isMax = currentLevel >= stat.maxLevel
  val cost = GameCatalog.upgradeCost(currentLevel)
  val canUpgrade = unlocked && !isMax && playerCoins >= cost

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = stat.titleFa,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "سطح $currentLevel/${stat.maxLevel}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        StatLevelBar(
          level = currentLevel,
          maxLevel = stat.maxLevel,
          accentColor = accentColor
        )
      }

      Button(
        onClick = onUpgrade,
        enabled = canUpgrade,
        modifier = Modifier
          .height(48.dp)
          .testTag("upgrade_${stat.name.lowercase()}_button"),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = accentColor,
          contentColor = MaterialTheme.colorScheme.background
        ),
        contentPadding = PaddingValues(horizontal = 12.dp)
      ) {
        if (isMax) {
          Text(text = "حداکثر", style = MaterialTheme.typography.labelLarge)
        } else {
          Icon(
            imageVector = Icons.Filled.ArrowUpward,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = "$cost", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}
