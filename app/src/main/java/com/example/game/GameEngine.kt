package com.example.game

import com.example.data.local.BikeProgressEntity
import com.example.domain.model.BikeSpec
import com.example.domain.model.StageSpec
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class GameSoundCue {
  NONE,
  COIN,
  NEAR_MISS,
  POWER_UP,
  CRASH,
  VICTORY
}

data class EngineStepResult(
  val hudState: GameHudState,
  val soundCue: GameSoundCue,
  val triggerHapticLight: Boolean,
  val triggerHapticHeavy: Boolean
)

class GameEngine(
  private val stage: StageSpec,
  private val bikeSpec: BikeSpec,
  private val bikeProgress: BikeProgressEntity,
  private val random: Random = Random.Default
) {
  private val effectiveMaxSpeed =
    bikeSpec.baseTopSpeedKmh + (bikeProgress.speedLevel - 1) * 10f
  private val effectiveHandling =
    bikeSpec.baseHandling + (bikeProgress.handlingLevel - 1) * 0.12f
  private val effectiveMaxHearts =
    bikeSpec.baseHearts + ((bikeProgress.armorLevel - 1) / 2)
  private val effectiveTurboDuration =
    bikeSpec.baseTurboDurationSec + (bikeProgress.turboLevel - 1) * 0.45f
  private val effectiveMagnetDuration =
    6.5f + (bikeProgress.turboLevel - 1) * 1.1f

  private val playerWidthNorm = 0.088f
  private val playerHeightNorm = 0.115f

  private var nextEntityId = 1
  private var countdownAccumulator = 0f
  private var spawnTimer = 0.45f
  private var collectibleTimer = 0.7f
  private var turboRemaining = 0f
  private var horizontalVelocity = 0f
  private var finishSpawned = false

  var state: GameHudState = createInitialState()
    private set

  private fun createInitialState(): GameHudState {
    val startLane = stage.laneCount / 2
    val startX = laneCenter(startLane)
    return GameHudState(
      phase = GamePhase.COUNTDOWN,
      countdownSeconds = 3,
      targetDistanceMeters = stage.distanceMeters,
      speedKmh = 60f,
      maxSpeedKmh = effectiveMaxSpeed,
      hearts = effectiveMaxHearts,
      maxHearts = effectiveMaxHearts,
      turboCharge = 0.5f,
      playerXNorm = startX,
      playerYNorm = 0.78f
    )
  }

  fun laneCenter(laneIndex: Int): Float =
    (laneIndex.coerceIn(0, stage.laneCount - 1) + 0.5f) / stage.laneCount.toFloat()

  fun setPaused(paused: Boolean) {
    if (paused && state.phase == GamePhase.RUNNING) {
      state = state.copy(phase = GamePhase.PAUSED)
    } else if (!paused && state.phase == GamePhase.PAUSED) {
      state = state.copy(phase = GamePhase.RUNNING)
    }
  }

  fun restart(): GameHudState {
    nextEntityId = 1
    countdownAccumulator = 0f
    spawnTimer = 0.45f
    collectibleTimer = 0.7f
    turboRemaining = 0f
    horizontalVelocity = 0f
    finishSpawned = false
    state = createInitialState()
    return state
  }

  fun activateTurbo() {
    if (state.phase != GamePhase.RUNNING) return
    if (state.isTurboActive || state.turboCharge < 0.35f) return
    turboRemaining = effectiveTurboDuration * state.turboCharge
    state = state.copy(isTurboActive = true)
  }

  fun applyDragSteer(deltaXNorm: Float) {
    if (state.phase != GamePhase.RUNNING) return
    val margin = playerWidthNorm * 0.55f
    val clampedX = (state.playerXNorm + deltaXNorm).coerceIn(margin, 1f - margin)
    val lean = (deltaXNorm * 1400f).coerceIn(-24f, 24f)
    state = state.copy(
      playerXNorm = clampedX,
      playerLeanDegrees = lean
    )
  }

  fun step(
    dtSeconds: Float,
    steerDir: Float, // -1f left, 0f neutral, +1f right
    gasPressed: Boolean,
    brakePressed: Boolean
  ): EngineStepResult {
    val dt = dtSeconds.coerceIn(0.001f, 0.05f)

    if (state.phase == GamePhase.PAUSED ||
      state.phase == GamePhase.VICTORY ||
      state.phase == GamePhase.CRASHED
    ) {
      return EngineStepResult(state, GameSoundCue.NONE, false, false)
    }

    if (state.phase == GamePhase.COUNTDOWN) {
      countdownAccumulator += dt
      val remaining = 3 - countdownAccumulator.toInt()
      if (remaining <= 0) {
        state = state.copy(phase = GamePhase.RUNNING, countdownSeconds = 0)
        return EngineStepResult(state, GameSoundCue.POWER_UP, true, false)
      }
      if (remaining != state.countdownSeconds) {
        state = state.copy(countdownSeconds = remaining)
      }
      return EngineStepResult(state, GameSoundCue.NONE, false, false)
    }

    var soundCue = GameSoundCue.NONE
    var hapticLight = false
    var hapticHeavy = false

    // Update timers
    var isTurbo = state.isTurboActive
    var turboCharge = state.turboCharge
    if (isTurbo) {
      turboRemaining -= dt
      turboCharge = (turboRemaining / effectiveTurboDuration).coerceIn(0f, 1f)
      if (turboRemaining <= 0f) {
        isTurbo = false
        turboCharge = 0f
      }
    } else {
      turboCharge = (turboCharge + dt * 0.045f).coerceAtMost(1f)
    }

    val shieldTimer = max(0f, state.shieldTimer - dt)
    val magnetTimer = max(0f, state.magnetTimer - dt)
    val invulnTimer = max(0f, state.invulnerableTimer - dt)
    val shake = max(0f, state.screenShake - dt * 2.5f)

    var combo = state.comboMultiplier
    var comboTimer = max(0f, state.comboTimer - dt)
    if (comboTimer <= 0f) combo = 1

    // Speed control
    val targetSpeed = when {
      isTurbo -> effectiveMaxSpeed * 1.38f
      brakePressed -> 48f
      gasPressed -> effectiveMaxSpeed
      else -> effectiveMaxSpeed * 0.72f
    }
    val accelRate = if (targetSpeed > state.speedKmh) 95f else 145f
    val newSpeed = if (state.speedKmh < targetSpeed) {
      min(targetSpeed, state.speedKmh + accelRate * dt)
    } else {
      max(targetSpeed, state.speedKmh - accelRate * dt)
    }

    // Horizontal steering
    val targetVx = steerDir * (0.72f * effectiveHandling)
    val steerBlend = (dt * 12f).coerceIn(0f, 1f)
    horizontalVelocity += (targetVx - horizontalVelocity) * steerBlend
    val margin = playerWidthNorm * 0.55f
    val newPlayerX = (state.playerXNorm + horizontalVelocity * dt).coerceIn(margin, 1f - margin)

    val targetLean = if (abs(steerDir) > 0.05f) steerDir * 20f else 0f
    val newLean = state.playerLeanDegrees + (targetLean - state.playerLeanDegrees) * (dt * 10f).coerceIn(0f, 1f)

    // Distance & scroll progression (meters per second proportional to km/h)
    val metersPerSec = newSpeed * 0.31f
    val newDistance = state.distanceMeters + metersPerSec * dt
    val scrollDelta = (newSpeed / 110f) * 0.75f * dt
    val newScrollOffset = (state.roadScrollOffset + scrollDelta) % 1f

    // Base distance score
    val isInOncomingLane = stage.hasOncomingLane && newPlayerX < (1f / stage.laneCount)
    val oncomingBonusMult = if (isInOncomingLane) 1.5f else 1f
    var newScore = state.score + (metersPerSec * dt * 0.65f * oncomingBonusMult).toInt()
    if (isInOncomingLane) {
      turboCharge = (turboCharge + dt * 0.06f).coerceAtMost(1f)
    }

    // Spawn traffic if finish line not close yet
    val distanceLeft = stage.distanceMeters - newDistance
    val updatedVehicles = mutableListOf<TrafficVehicle>()
    val newParticles = state.particles.mapNotNull { p ->
      val rem = p.life - dt
      if (rem <= 0f) null
      else p.copy(
        xNorm = p.xNorm + p.vx * dt,
        yNorm = p.yNorm + p.vy * dt,
        life = rem
      )
    }.toMutableList()

    val newCallouts = state.callouts.mapNotNull { c ->
      val rem = c.life - dt
      if (rem <= 0f) null
      else c.copy(yNorm = c.yNorm - 0.12f * dt, life = rem)
    }.toMutableList()

    // Exhaust / Turbo trail particles
    if (isTurbo || random.nextFloat() < 0.35f) {
      newParticles.add(
        ParticleEffect(
          xNorm = newPlayerX + (random.nextFloat() - 0.5f) * 0.015f,
          yNorm = state.playerYNorm + playerHeightNorm * 0.48f,
          vx = (random.nextFloat() - 0.5f) * 0.06f,
          vy = 0.25f + random.nextFloat() * 0.15f,
          life = if (isTurbo) 0.28f else 0.20f,
          maxLife = if (isTurbo) 0.28f else 0.20f,
          radiusDp = if (isTurbo) 6f else 3.5f,
          colorHex = if (isTurbo) 0xFF38BDF8 else 0xFFD6D3D1
        )
      )
    }

    // Move existing vehicles & check lane changes / near-miss / collisions
    var hearts = state.hearts
    var nextInvuln = invulnTimer
    var nextShield = shieldTimer
    var nextShake = shake
    var nearMissCount = state.nearMissCount
    var crashed = false

    for (v in state.vehicles) {
      var vehicle = v

      // Handle lane changing telegraph
      if (vehicle.blinkerDir != 0) {
        val nextBlinkerTimer = vehicle.blinkerTimer - dt
        if (nextBlinkerTimer <= 0f) {
          val destX = laneCenter(vehicle.targetLaneIndex)
          val dx = destX - vehicle.xNorm
          val stepX = dx.coerceIn(-0.28f * dt, 0.28f * dt)
          val arrived = abs(dx) < 0.01f
          vehicle = vehicle.copy(
            xNorm = if (arrived) destX else vehicle.xNorm + stepX,
            laneIndex = if (arrived) vehicle.targetLaneIndex else vehicle.laneIndex,
            blinkerDir = if (arrived) 0 else vehicle.blinkerDir,
            blinkerTimer = 0f
          )
        } else {
          vehicle = vehicle.copy(blinkerTimer = nextBlinkerTimer)
        }
      } else if (stage.allowLaneChangers && vehicle.type.canChangeLane && !vehicle.isOncoming &&
        vehicle.yNorm in 0.05f..0.42f && random.nextFloat() < 0.18f * dt
      ) {
        val minSameDirLane = if (stage.hasOncomingLane) 1 else 0
        val dir = if (random.nextBoolean()) 1 else -1
        val candidate = vehicle.laneIndex + dir
        if (candidate in minSameDirLane until stage.laneCount) {
          // Ensure destination lane isn't immediately blocked nearby
          val blocked = state.vehicles.any { other ->
            other.id != vehicle.id &&
              (other.laneIndex == candidate || other.targetLaneIndex == candidate) &&
              abs(other.yNorm - vehicle.yNorm) < 0.24f
          }
          if (!blocked) {
            vehicle = vehicle.copy(
              targetLaneIndex = candidate,
              blinkerDir = dir,
              blinkerTimer = 0.75f
            )
          }
        }
      }

      // Relative vertical speed on screen
      val relSpeedNorm = if (vehicle.type == IranianCarType.ROAD_CONE) {
        newSpeed / 145f
      } else if (vehicle.isOncoming) {
        (newSpeed + vehicle.speedKmh) / 145f
      } else {
        (newSpeed - vehicle.speedKmh * 0.62f) / 145f
      }

      val nextY = vehicle.yNorm + relSpeedNorm * dt
      vehicle = vehicle.copy(yNorm = nextY)

      if (nextY > 1.25f || nextY < -0.35f) continue

      // Collision & Near-Miss box checks
      val hitW = (playerWidthNorm + vehicle.type.widthNorm) * 0.41f
      val hitH = (playerHeightNorm + vehicle.type.heightNorm) * 0.42f
      val dx = abs(newPlayerX - vehicle.xNorm)
      val dy = abs(state.playerYNorm - vehicle.yNorm)

      if (dx < hitW && dy < hitH) {
        if (nextShield > 0f) {
          nextShield = 0f
          nextInvuln = 1.0f
          nextShake = 0.4f
          soundCue = GameSoundCue.CRASH
          hapticHeavy = true
          newCallouts.add(
            FloatingCallout(
              id = nextEntityId++,
              textFa = "سپر نجاتت داد!",
              xNorm = newPlayerX,
              yNorm = state.playerYNorm - 0.08f,
              life = 1.0f,
              maxLife = 1.0f,
              colorHex = 0xFF38BDF8
            )
          )
          repeat(14) {
            newParticles.add(
              ParticleEffect(
                xNorm = newPlayerX,
                yNorm = state.playerYNorm,
                vx = (random.nextFloat() - 0.5f) * 0.65f,
                vy = (random.nextFloat() - 0.5f) * 0.65f,
                life = 0.45f,
                maxLife = 0.45f,
                radiusDp = 5f,
                colorHex = 0xFF38BDF8
              )
            )
          }
          // Push car away safely
          continue
        } else if (nextInvuln <= 0f) {
          hearts -= 1
          nextInvuln = 1.35f
          nextShake = 0.65f
          combo = 1
          comboTimer = 0f
          soundCue = GameSoundCue.CRASH
          hapticHeavy = true
          repeat(18) {
            newParticles.add(
              ParticleEffect(
                xNorm = newPlayerX,
                yNorm = state.playerYNorm,
                vx = (random.nextFloat() - 0.5f) * 0.85f,
                vy = (random.nextFloat() - 0.5f) * 0.85f,
                life = 0.55f,
                maxLife = 0.55f,
                radiusDp = 5.5f,
                colorHex = if (it % 2 == 0) 0xFFFF6B35 else 0xFFFFD166
              )
            )
          }
          if (hearts <= 0) {
            crashed = true
            newCallouts.add(
              FloatingCallout(
                id = nextEntityId++,
                textFa = "تصادف!",
                xNorm = newPlayerX,
                yNorm = state.playerYNorm - 0.08f,
                life = 1.2f,
                maxLife = 1.2f,
                colorHex = 0xFFEF4444
              )
            )
          } else {
            newCallouts.add(
              FloatingCallout(
                id = nextEntityId++,
                textFa = "برخورد! احتیاط!",
                xNorm = newPlayerX,
                yNorm = state.playerYNorm - 0.08f,
                life = 0.9f,
                maxLife = 0.9f,
                colorHex = 0xFFF97316
              )
            )
          }
        }
      } else if (!vehicle.nearMissAwarded &&
        vehicle.type != IranianCarType.ROAD_CONE &&
        dy < hitH * 1.15f &&
        dx < hitW + 0.095f &&
        newSpeed >= 68f
      ) {
        vehicle = vehicle.copy(nearMissAwarded = true)
        nearMissCount += 1
        combo = min(8, combo + 1)
        comboTimer = 3.0f
        val pts = (55 * combo * if (vehicle.isOncoming) 1.5f else 1f).toInt()
        newScore += pts
        turboCharge = (turboCharge + 0.16f).coerceAtMost(1f)
        soundCue = GameSoundCue.NEAR_MISS
        hapticLight = true
        val label = if (combo >= 2) "لایی ×$combo! +$pts" else "لایی! +$pts"
        newCallouts.add(
          FloatingCallout(
            id = nextEntityId++,
            textFa = label,
            xNorm = newPlayerX.coerceIn(0.18f, 0.82f),
            yNorm = state.playerYNorm - 0.09f,
            life = 0.95f,
            maxLife = 0.95f,
            colorHex = 0xFFFFD166
          )
        )
        repeat(8) {
          newParticles.add(
            ParticleEffect(
              xNorm = (newPlayerX + vehicle.xNorm) * 0.5f,
              yNorm = state.playerYNorm,
              vx = (random.nextFloat() - 0.5f) * 0.45f,
              vy = 0.25f + random.nextFloat() * 0.35f,
              life = 0.32f,
              maxLife = 0.32f,
              radiusDp = 4f,
              colorHex = 0xFFFFD166
            )
          )
        }
      }

      updatedVehicles.add(vehicle)
    }

    // Spawn new traffic cleanly with guaranteed open lane
    spawnTimer -= dt * (newSpeed / 90f)
    if (spawnTimer <= 0f && distanceLeft > 65f) {
      val spawned = trySpawnVehicle(updatedVehicles)
      if (spawned != null) {
        updatedVehicles.add(spawned)
      }
      val baseInterval = (1.12f / stage.trafficDensity).coerceIn(0.42f, 1.45f)
      spawnTimer = baseInterval * (0.75f + random.nextFloat() * 0.5f)
    }

    // Move & collect collectibles
    var coinsCollected = state.coinsCollected
    var nextMagnet = magnetTimer
    val updatedCollectibles = mutableListOf<CollectibleItem>()
    for (item in state.collectibles) {
      var ix = item.xNorm
      var iy = item.yNorm + (newSpeed / 145f) * dt
      if (item.kind == CollectibleKind.COIN && nextMagnet > 0f) {
        val dx = newPlayerX - ix
        val dy = state.playerYNorm - iy
        val distSq = dx * dx + dy * dy
        if (distSq < 0.22f) {
          ix += dx * min(1f, dt * 8.5f)
          iy += dy * min(1f, dt * 8.5f)
        }
      }
      if (iy > 1.15f) continue

      val hitDistX = abs(ix - newPlayerX)
      val hitDistY = abs(iy - state.playerYNorm)
      if (hitDistX < 0.085f && hitDistY < 0.095f) {
        when (item.kind) {
          CollectibleKind.COIN -> {
            coinsCollected += 1
            newScore += 25
            if (soundCue == GameSoundCue.NONE) soundCue = GameSoundCue.COIN
            hapticLight = true
            repeat(5) {
              newParticles.add(
                ParticleEffect(
                  xNorm = ix,
                  yNorm = iy,
                  vx = (random.nextFloat() - 0.5f) * 0.35f,
                  vy = (random.nextFloat() - 0.5f) * 0.35f,
                  life = 0.28f,
                  maxLife = 0.28f,
                  radiusDp = 4f,
                  colorHex = 0xFFFACC15
                )
              )
            }
          }
          CollectibleKind.TURBO_CAN -> {
            turboCharge = 1f
            turboRemaining = effectiveTurboDuration
            isTurbo = true
            soundCue = GameSoundCue.POWER_UP
            hapticLight = true
            newCallouts.add(
              FloatingCallout(
                id = nextEntityId++,
                textFa = "توربو کامل!",
                xNorm = newPlayerX,
                yNorm = state.playerYNorm - 0.09f,
                life = 0.9f,
                maxLife = 0.9f,
                colorHex = 0xFF38BDF8
              )
            )
          }
          CollectibleKind.SHIELD_HELMET -> {
            nextShield = 9f
            soundCue = GameSoundCue.POWER_UP
            hapticLight = true
            newCallouts.add(
              FloatingCallout(
                id = nextEntityId++,
                textFa = "کلاه محافظ فعال!",
                xNorm = newPlayerX,
                yNorm = state.playerYNorm - 0.09f,
                life = 0.9f,
                maxLife = 0.9f,
                colorHex = 0xFF2EC4B6
              )
            )
          }
          CollectibleKind.MAGNET -> {
            nextMagnet = effectiveMagnetDuration
            soundCue = GameSoundCue.POWER_UP
            hapticLight = true
            newCallouts.add(
              FloatingCallout(
                id = nextEntityId++,
                textFa = "آهنربای سکه!",
                xNorm = newPlayerX,
                yNorm = state.playerYNorm - 0.09f,
                life = 0.9f,
                maxLife = 0.9f,
                colorHex = 0xFFA855F7
              )
            )
          }
        }
        continue
      }
      updatedCollectibles.add(item.copy(xNorm = ix, yNorm = iy, pulsePhase = item.pulsePhase + dt * 5f))
    }

    // Spawn coins or powerups
    collectibleTimer -= dt * (newSpeed / 95f)
    if (collectibleTimer <= 0f && distanceLeft > 40f) {
      val lane = random.nextInt(stage.laneCount)
      val x = laneCenter(lane)
      val roll = random.nextFloat()
      if (roll < 0.11f) {
        val powerKind = when (random.nextInt(3)) {
          0 -> CollectibleKind.TURBO_CAN
          1 -> CollectibleKind.SHIELD_HELMET
          else -> CollectibleKind.MAGNET
        }
        updatedCollectibles.add(CollectibleItem(nextEntityId++, powerKind, x, -0.08f))
      } else {
        // Line of 3 coins
        repeat(3) { idx ->
          updatedCollectibles.add(
            CollectibleItem(nextEntityId++, CollectibleKind.COIN, x, -0.08f - idx * 0.085f)
          )
        }
      }
      collectibleTimer = 1.35f + random.nextFloat() * 0.9f
    }

    // Determine victory / crash phase
    val nextPhase = when {
      crashed -> GamePhase.CRASHED
      newDistance >= stage.distanceMeters -> {
        soundCue = GameSoundCue.VICTORY
        hapticHeavy = true
        GamePhase.VICTORY
      }
      else -> GamePhase.RUNNING
    }

    val finalScore = if (nextPhase == GamePhase.VICTORY) {
      newScore + hearts * 150
    } else {
      newScore
    }

    state = state.copy(
      phase = nextPhase,
      distanceMeters = min(newDistance, stage.distanceMeters.toFloat()),
      speedKmh = if (crashed) 0f else newSpeed,
      score = finalScore,
      coinsCollected = coinsCollected,
      nearMissCount = nearMissCount,
      comboMultiplier = combo,
      comboTimer = comboTimer,
      hearts = max(0, hearts),
      turboCharge = turboCharge,
      isTurboActive = isTurbo,
      shieldTimer = nextShield,
      magnetTimer = nextMagnet,
      invulnerableTimer = nextInvuln,
      playerXNorm = newPlayerX,
      playerLeanDegrees = newLean,
      roadScrollOffset = newScrollOffset,
      vehicles = updatedVehicles,
      collectibles = updatedCollectibles,
      particles = newParticles,
      callouts = newCallouts,
      screenShake = nextShake
    )

    return EngineStepResult(state, soundCue, hapticLight, hapticHeavy)
  }

  private fun trySpawnVehicle(existing: List<TrafficVehicle>): TrafficVehicle? {
    val lane = random.nextInt(stage.laneCount)
    val isOncoming = stage.hasOncomingLane && lane == 0

    // Do not overlap with another vehicle near the spawn line
    val laneBusy = existing.any {
      (it.laneIndex == lane || it.targetLaneIndex == lane) && it.yNorm < 0.22f
    }
    if (laneBusy) return null

    // Guarantee at least one passable lane across the top band
    val occupiedTopLanes = existing
      .filter { it.yNorm < 0.26f }
      .map { it.laneIndex }
      .toSet()
    if (occupiedTopLanes.size >= stage.laneCount - 1) return null

    val type = pickVehicleType(isOncoming)
    val bodyColor = pickCarColor(type)
    val speedKmh = if (type == IranianCarType.ROAD_CONE) {
      0f
    } else {
      (stage.trafficBaseSpeed * 0.36f * type.baseSpeedFactor) + random.nextFloat() * 14f
    }

    return TrafficVehicle(
      id = nextEntityId++,
      type = type,
      laneIndex = lane,
      targetLaneIndex = lane,
      xNorm = laneCenter(lane),
      yNorm = -0.22f,
      speedKmh = speedKmh,
      isOncoming = isOncoming,
      bodyColorHex = bodyColor
    )
  }

  private fun pickVehicleType(isOncoming: Boolean): IranianCarType {
    if (!isOncoming && stage.allowRoadCones && random.nextFloat() < 0.11f) {
      return IranianCarType.ROAD_CONE
    }
    val roll = random.nextFloat()
    return when {
      roll < 0.22f -> IranianCarType.PAYKAN_WHITE
      roll < 0.42f -> IranianCarType.PAYKAN_TAXI
      roll < 0.60f -> IranianCarType.PRIDE_131
      roll < 0.78f -> IranianCarType.PEUGEOT_405
      roll < 0.91f -> IranianCarType.NISSAN_BLUE
      else -> IranianCarType.KHAVAR_TRUCK
    }
  }

  private fun pickCarColor(type: IranianCarType): Long = when (type) {
    IranianCarType.PAYKAN_WHITE -> listOf(0xFFF8FAFC, 0xFFEDE9D5, 0xFFE2E8F0).random(random)
    IranianCarType.PAYKAN_TAXI -> 0xFFFACC15
    IranianCarType.PRIDE_131 -> listOf(0xFFF1F5F9, 0xFFCBD5E1, 0xFF93C5FD, 0xFFFDE68A).random(random)
    IranianCarType.PEUGEOT_405 -> listOf(0xFF94A3B8, 0xFF475569, 0xFFD6B98C, 0xFF1E3A8A).random(random)
    IranianCarType.NISSAN_BLUE -> 0xFF1D4ED8
    IranianCarType.KHAVAR_TRUCK -> listOf(0xFFEA580C, 0xFF0F766E, 0xFFD97706).random(random)
    IranianCarType.ROAD_CONE -> 0xFFF97316
  }
}
