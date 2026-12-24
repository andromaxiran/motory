package com.example

import com.example.data.local.BikeProgressEntity
import com.example.domain.model.GameCatalog
import com.example.game.GameEngine
import com.example.game.GamePhase
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

  @Test
  fun countdownTransitionsToRunningAndMovesForward() {
    val stage = GameCatalog.getStage(1)
    val bike = GameCatalog.getBike("honda_125")
    val progress = BikeProgressEntity(bikeId = bike.id, unlocked = true)
    val engine = GameEngine(stage, bike, progress, Random(42))

    assertEquals(GamePhase.COUNTDOWN, engine.state.phase)

    // Advance 3.1 seconds in 0.05s steps
    repeat(64) {
      engine.step(dtSeconds = 0.05f, steerDir = 0f, gasPressed = false, brakePressed = false)
    }
    assertEquals(GamePhase.RUNNING, engine.state.phase)

    // Press gas and steer right
    val startX = engine.state.playerXNorm
    val startDist = engine.state.distanceMeters
    repeat(20) {
      engine.step(dtSeconds = 0.04f, steerDir = 1f, gasPressed = true, brakePressed = false)
    }

    assertTrue("Expected bike to steer right", engine.state.playerXNorm > startX)
    assertTrue("Expected distance to increase", engine.state.distanceMeters > startDist)
    assertTrue("Expected speed to accelerate with gas", engine.state.speedKmh > 80f)
  }

  @Test
  fun turboBoostIncreasesSpeedAboveBaseCap() {
    val stage = GameCatalog.getStage(1)
    val bike = GameCatalog.getBike("honda_125")
    val progress = BikeProgressEntity(bikeId = bike.id, unlocked = true)
    val engine = GameEngine(stage, bike, progress, Random(7))

    repeat(65) {
      engine.step(dtSeconds = 0.05f, steerDir = 0f, gasPressed = false, brakePressed = false)
    }
    engine.activateTurbo()
    assertTrue(engine.state.isTurboActive)

    repeat(30) {
      engine.step(dtSeconds = 0.04f, steerDir = 0f, gasPressed = true, brakePressed = false)
    }
    assertTrue(
      "Expected turbo speed above base top speed (${bike.baseTopSpeedKmh})",
      engine.state.speedKmh > bike.baseTopSpeedKmh
    )
  }
}
