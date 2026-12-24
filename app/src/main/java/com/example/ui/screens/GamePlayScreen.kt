package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BikeProgressEntity
import com.example.data.repository.StageOutcomeSummary
import com.example.domain.model.GameCatalog
import com.example.game.GameAudioFeedback
import com.example.game.GameEngine
import com.example.game.GameHudState
import com.example.game.GamePhase
import com.example.game.GameSoundCue
import com.example.game.StreetCanvasRenderer
import com.example.ui.MotoriUiState
import com.example.ui.components.StarRow
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.WarmBrick
import kotlinx.coroutines.isActive

@Composable
fun GamePlayScreen(
  stageNumber: Int,
  uiState: MotoriUiState,
  onRecordOutcome: suspend (stage: Int, won: Boolean, score: Int, coins: Int, nearMisses: Int) -> StageOutcomeSummary,
  onNextStage: (Int) -> Unit,
  onOpenGarage: () -> Unit,
  onExitToMenu: () -> Unit
) {
  val stageSpec = remember(stageNumber) { GameCatalog.getStage(stageNumber) }
  val bikeSpec = remember(uiState.profile.selectedBikeId) {
    GameCatalog.getBike(uiState.profile.selectedBikeId)
  }
  val bikeProgress = remember(uiState.bikes, bikeSpec.id) {
    uiState.bikes.firstOrNull { it.bikeId == bikeSpec.id }
      ?: BikeProgressEntity(bikeId = bikeSpec.id, unlocked = true)
  }

  val engine = remember(stageNumber, bikeSpec.id) {
    GameEngine(stage = stageSpec, bikeSpec = bikeSpec, bikeProgress = bikeProgress)
  }
  var hudState by remember(engine) { mutableStateOf(engine.state) }
  var outcomeSummary by remember(engine) { mutableStateOf<StageOutcomeSummary?>(null) }

  var steerLeftHeld by remember { mutableStateOf(false) }
  var steerRightHeld by remember { mutableStateOf(false) }
  var gasHeld by remember { mutableStateOf(false) }
  var brakeHeld by remember { mutableStateOf(false) }
  var canvasWidthPx by remember { mutableFloatStateOf(1000f) }

  val haptics = LocalHapticFeedback.current
  val audio = remember { GameAudioFeedback() }
  DisposableEffect(Unit) {
    onDispose { audio.release() }
  }

  BackHandler {
    when (hudState.phase) {
      GamePhase.RUNNING, GamePhase.COUNTDOWN -> {
        engine.setPaused(true)
        hudState = engine.state
      }
      GamePhase.PAUSED -> {
        engine.setPaused(false)
        hudState = engine.state
      }
      GamePhase.VICTORY, GamePhase.CRASHED -> onExitToMenu()
    }
  }

  // Record stage outcome once upon victory or crash
  LaunchedEffect(hudState.phase) {
    if ((hudState.phase == GamePhase.VICTORY || hudState.phase == GamePhase.CRASHED) &&
      outcomeSummary == null
    ) {
      outcomeSummary = onRecordOutcome(
        stageNumber,
        hudState.phase == GamePhase.VICTORY,
        hudState.score,
        hudState.coinsCollected,
        hudState.nearMissCount
      )
    }
  }

  // 60fps real-time frame loop
  LaunchedEffect(engine) {
    var lastNanos = 0L
    while (isActive) {
      withFrameNanos { frameNanos ->
        if (lastNanos == 0L) {
          lastNanos = frameNanos
          return@withFrameNanos
        }
        val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastNanos = frameNanos

        val steerDir = when {
          steerLeftHeld && !steerRightHeld -> -1f
          steerRightHeld && !steerLeftHeld -> 1f
          else -> 0f
        }
        val result = engine.step(
          dtSeconds = dt,
          steerDir = steerDir,
          gasPressed = gasHeld,
          brakePressed = brakeHeld
        )
        hudState = result.hudState

        if (uiState.profile.soundEnabled) {
          when (result.soundCue) {
            GameSoundCue.COIN -> audio.playCoin(true)
            GameSoundCue.NEAR_MISS -> audio.playNearMiss(true)
            GameSoundCue.POWER_UP -> audio.playPowerUp(true)
            GameSoundCue.CRASH -> audio.playCrash(true)
            GameSoundCue.VICTORY -> audio.playVictory(true)
            GameSoundCue.NONE -> Unit
          }
        }
        if (uiState.profile.hapticsEnabled) {
          if (result.triggerHapticHeavy) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          } else if (result.triggerHapticLight) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          }
        }
      }
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .onSizeChanged { size -> if (size.width > 0) canvasWidthPx = size.width.toFloat() }
      .pointerInput(engine) {
        detectHorizontalDragGestures { _, dragAmount ->
          val roadWidthPx = canvasWidthPx * 0.68f
          if (roadWidthPx > 0f) {
            engine.applyDragSteer(dragAmount / roadWidthPx)
            hudState = engine.state
          }
        }
      }
  ) {
    // 2D Game World Canvas
    StreetCanvasRenderer(
      hudState = hudState,
      stage = stageSpec,
      bikeSpec = bikeSpec,
      modifier = Modifier.fillMaxSize()
    )

    // Top HUD
    TopGameHud(
      hudState = hudState,
      stageTitle = stageSpec.titleFa,
      onPause = {
        engine.setPaused(true)
        hudState = engine.state
      },
      modifier = Modifier
        .align(Alignment.TopCenter)
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(horizontal = 12.dp, vertical = 8.dp)
    )

    // Bottom Touch Pedals & Steering Controls (Ltr wrapped so Left is always Left)
    if (hudState.phase == GamePhase.RUNNING || hudState.phase == GamePhase.COUNTDOWN) {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BottomArcadeControls(
          turboCharge = hudState.turboCharge,
          isTurboActive = hudState.isTurboActive,
          onSteerLeftChanged = { steerLeftHeld = it },
          onSteerRightChanged = { steerRightHeld = it },
          onGasChanged = { gasHeld = it },
          onBrakeChanged = { brakeHeld = it },
          onTurboTap = {
            engine.activateTurbo()
            hudState = engine.state
          },
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 14.dp)
        )
      }
    }

    // Countdown Overlay
    if (hudState.phase == GamePhase.COUNTDOWN) {
      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
      ) {
        Surface(
          shape = CircleShape,
          color = Color(0xCC111827),
          modifier = Modifier.size(124.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = hudState.countdownSeconds.coerceAtLeast(1).toString(),
              style = MaterialTheme.typography.displayMedium,
              color = SaffronGold
            )
          }
        }
      }
    }

    // Pause Overlay
    if (hudState.phase == GamePhase.PAUSED) {
      GameOverlayDialog(
        title = "توقف بازی",
        subtitle = "مرحله ${stageSpec.stageNumber}: ${stageSpec.titleFa}"
      ) {
        Button(
          onClick = {
            engine.setPaused(false)
            hudState = engine.state
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("pause_resume_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = PersianTurquoise,
            contentColor = MaterialTheme.colorScheme.background
          )
        ) {
          Icon(Icons.Filled.PlayArrow, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.btn_resume), style = MaterialTheme.typography.titleMedium)
        }
        OutlinedButton(
          onClick = {
            outcomeSummary = null
            hudState = engine.restart()
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("pause_restart_button"),
          shape = RoundedCornerShape(14.dp)
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.btn_restart), style = MaterialTheme.typography.titleMedium)
        }
        OutlinedButton(
          onClick = onExitToMenu,
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("pause_home_button"),
          shape = RoundedCornerShape(14.dp)
        ) {
          Icon(Icons.Filled.Home, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.btn_home), style = MaterialTheme.typography.titleMedium)
        }
      }
    }

    // Victory Overlay
    if (hudState.phase == GamePhase.VICTORY) {
      val summary = outcomeSummary
      val stars = summary?.starsEarned ?: 1
      GameOverlayDialog(
        title = "مرحله با موفقیت تمام شد!",
        subtitle = stageSpec.titleFa
      ) {
        StarRow(stars = stars, starSize = 36.dp)
        Spacer(modifier = Modifier.height(6.dp))
        OutcomeStatsBox(
          score = hudState.score,
          nearMisses = hudState.nearMissCount,
          coinsEarned = summary?.coinsEarned ?: hudState.coinsCollected,
          distanceMeters = hudState.distanceMeters.toInt()
        )
        if (stageNumber < GameCatalog.stages.size) {
          Button(
            onClick = { onNextStage(stageNumber + 1) },
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("victory_next_stage_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = SaffronGold,
              contentColor = MaterialTheme.colorScheme.background
            )
          ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.btn_next_stage), style = MaterialTheme.typography.titleMedium)
          }
        }
        OutlinedButton(
          onClick = {
            outcomeSummary = null
            hudState = engine.restart()
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("victory_restart_button"),
          shape = RoundedCornerShape(14.dp)
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.btn_restart), style = MaterialTheme.typography.titleMedium)
        }
        OutlinedButton(
          onClick = onExitToMenu,
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("victory_home_button"),
          shape = RoundedCornerShape(14.dp)
        ) {
          Icon(Icons.Filled.Home, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.btn_home), style = MaterialTheme.typography.titleMedium)
        }
      }
    }

    // Crash Overlay
    if (hudState.phase == GamePhase.CRASHED) {
      val summary = outcomeSummary
      GameOverlayDialog(
        title = "تصادف در خیابان!",
        subtitle = "سکه جمع‌آوری‌شده ذخیره شد؛ موتور را ارتقا بده یا دوباره تلاش کن!"
      ) {
        OutcomeStatsBox(
          score = hudState.score,
          nearMisses = hudState.nearMissCount,
          coinsEarned = summary?.coinsEarned ?: hudState.coinsCollected,
          distanceMeters = hudState.distanceMeters.toInt()
        )
        Button(
          onClick = {
            outcomeSummary = null
            hudState = engine.restart()
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("crash_restart_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = SaffronGold,
            contentColor = MaterialTheme.colorScheme.background
          )
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.btn_restart), style = MaterialTheme.typography.titleMedium)
        }
        OutlinedButton(
          onClick = onOpenGarage,
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("crash_garage_button"),
          shape = RoundedCornerShape(14.dp)
        ) {
          Icon(Icons.Filled.Build, contentDescription = null, tint = WarmBrick)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.btn_garage), style = MaterialTheme.typography.titleMedium)
        }
        OutlinedButton(
          onClick = onExitToMenu,
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("crash_home_button"),
          shape = RoundedCornerShape(14.dp)
        ) {
          Icon(Icons.Filled.Home, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.btn_home), style = MaterialTheme.typography.titleMedium)
        }
      }
    }
  }
}

@Composable
private fun TopGameHud(
  hudState: GameHudState,
  stageTitle: String,
  onPause: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Hearts + Pause
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Surface(
          shape = CircleShape,
          color = Color(0xCC111827)
        ) {
          IconButton(
            onClick = onPause,
            modifier = Modifier.testTag("hud_pause_button")
          ) {
            Icon(
              imageVector = Icons.Filled.Pause,
              contentDescription = stringResource(R.string.btn_pause),
              tint = Color.White,
              modifier = Modifier.size(22.dp)
            )
          }
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = Color(0xCC111827)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
          ) {
            for (i in 1..hudState.maxHearts) {
              Icon(
                imageVector = if (i <= hudState.hearts) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = null,
                tint = if (i <= hudState.hearts) DangerCrimson else Color(0xFF64748B),
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }

      // Score & Coins Pill
      Surface(
        shape = RoundedCornerShape(50),
        color = Color(0xCC111827)
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "${hudState.score} امتیاز",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
          ) {
            Icon(
              imageVector = Icons.Filled.MonetizationOn,
              contentDescription = null,
              tint = SaffronGold,
              modifier = Modifier.size(16.dp)
            )
            Text(
              text = hudState.coinsCollected.toString(),
              style = MaterialTheme.typography.titleMedium,
              color = SaffronGold
            )
          }
        }
      }
    }

    // Progress Bar & Speedometer
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = Color(0xBF111827),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = stageTitle,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFE2E8F0)
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "${hudState.distanceMeters.toInt()}/${hudState.targetDistanceMeters} متر",
              style = MaterialTheme.typography.bodyMedium,
              color = PersianTurquoise
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
              Icon(
                imageVector = Icons.Filled.Speed,
                contentDescription = null,
                tint = SaffronGold,
                modifier = Modifier.size(15.dp)
              )
              Text(
                text = "${hudState.speedKmh.toInt()} کم/س",
                style = MaterialTheme.typography.bodyMedium,
                color = SaffronGold
              )
            }
          }
        }
        LinearProgressIndicator(
          progress = { (hudState.distanceMeters / hudState.targetDistanceMeters.toFloat()).coerceIn(0f, 1f) },
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp)),
          color = PersianTurquoise,
          trackColor = Color.White.copy(alpha = 0.18f)
        )
      }
    }

    // Active Combo / Shield / Magnet Badges
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      if (hudState.comboMultiplier > 1) {
        Surface(
          shape = RoundedCornerShape(50),
          color = SaffronGold
        ) {
          Text(
            text = "لایی کومبو ×${hudState.comboMultiplier}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
          )
        }
      }
      if (hudState.shieldTimer > 0f) {
        Surface(
          shape = RoundedCornerShape(50),
          color = PersianTurquoise
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Icon(Icons.Filled.Shield, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
            Text(
              text = "سپر ${hudState.shieldTimer.toInt() + 1}ث",
              style = MaterialTheme.typography.labelLarge,
              color = Color.Black
            )
          }
        }
      }
      if (hudState.magnetTimer > 0f) {
        Surface(
          shape = RoundedCornerShape(50),
          color = Color(0xFFA855F7)
        ) {
          Text(
            text = "آهنربا ${hudState.magnetTimer.toInt() + 1}ث",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun BottomArcadeControls(
  turboCharge: Float,
  isTurboActive: Boolean,
  onSteerLeftChanged: (Boolean) -> Unit,
  onSteerRightChanged: (Boolean) -> Unit,
  onGasChanged: (Boolean) -> Unit,
  onBrakeChanged: (Boolean) -> Unit,
  onTurboTap: () -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Bottom
  ) {
    // Physical Left & Right Steering
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      HoldableControlButton(
        color = Color(0xCC1E293B),
        onHoldChanged = onSteerLeftChanged,
        modifier = Modifier
          .size(64.dp)
          .testTag("control_steer_left")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
          contentDescription = "چپ",
          tint = Color.White,
          modifier = Modifier.size(34.dp)
        )
      }
      HoldableControlButton(
        color = Color(0xCC1E293B),
        onHoldChanged = onSteerRightChanged,
        modifier = Modifier
          .size(64.dp)
          .testTag("control_steer_right")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = "راست",
          tint = Color.White,
          modifier = Modifier.size(34.dp)
        )
      }
    }

    // Turbo + Brake + Gas Pedals
    Row(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Bottom
    ) {
      // Turbo Button
      val turboReady = turboCharge >= 0.35f && !isTurboActive
      Surface(
        onClick = onTurboTap,
        enabled = turboReady,
        shape = CircleShape,
        color = when {
          isTurboActive -> Color(0xFF38BDF8)
          turboReady -> PersianTurquoise
          else -> Color(0xAA1E293B)
        },
        modifier = Modifier
          .size(58.dp)
          .testTag("control_turbo")
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Icon(
            imageVector = Icons.Filled.Bolt,
            contentDescription = "توربو",
            tint = if (turboReady || isTurboActive) Color.Black else Color.White.copy(alpha = 0.55f),
            modifier = Modifier.size(22.dp)
          )
          Text(
            text = "${(turboCharge * 100).toInt()}%",
            style = MaterialTheme.typography.bodyMedium,
            color = if (turboReady || isTurboActive) Color.Black else Color.White.copy(alpha = 0.7f)
          )
        }
      }

      HoldableControlButton(
        color = DangerCrimson.copy(alpha = 0.85f),
        onHoldChanged = onBrakeChanged,
        modifier = Modifier
          .size(58.dp)
          .testTag("control_brake")
      ) {
        Text(
          text = "ترمز",
          style = MaterialTheme.typography.labelLarge,
          color = Color.White
        )
      }

      HoldableControlButton(
        color = SaffronGold.copy(alpha = 0.92f),
        onHoldChanged = onGasChanged,
        modifier = Modifier
          .width(72.dp)
          .height(68.dp)
          .testTag("control_gas")
      ) {
        Text(
          text = "گاز",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.background
        )
      }
    }
  }
}

@Composable
private fun HoldableControlButton(
  color: Color,
  onHoldChanged: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit
) {
  Surface(
    modifier = modifier
      .pointerInput(Unit) {
        awaitEachGesture {
          awaitFirstDown(requireUnconsumed = false)
          onHoldChanged(true)
          waitForUpOrCancellation()
          onHoldChanged(false)
        }
      },
    shape = RoundedCornerShape(18.dp),
    color = color,
    shadowElevation = 6.dp
  ) {
    Box(contentAlignment = Alignment.Center) {
      content()
    }
  }
}

@Composable
private fun GameOverlayDialog(
  title: String,
  subtitle: String,
  content: @Composable () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xB30B101B))
      .padding(20.dp),
    contentAlignment = Alignment.Center
  ) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 420.dp),
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        content()
      }
    }
  }
}

@Composable
private fun OutcomeStatsBox(
  score: Int,
  nearMisses: Int,
  coinsEarned: Int,
  distanceMeters: Int
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      OutcomeStatRow("امتیاز کل", score.toString(), Color.White)
      OutcomeStatRow("مسافت پیموده‌شده", "$distanceMeters متر", PersianTurquoise)
      OutcomeStatRow("تعداد لایی‌ها", nearMisses.toString(), SaffronGold)
      OutcomeStatRow("سکه دریافتی", "+$coinsEarned", EmeraldSuccess)
    }
  }
}

@Composable
private fun OutcomeStatRow(label: String, value: String, valueColor: Color) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      color = valueColor
    )
  }
}
