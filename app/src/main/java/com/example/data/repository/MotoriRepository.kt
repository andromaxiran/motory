package com.example.data.repository

import com.example.data.local.BikeProgressEntity
import com.example.data.local.MotoriDao
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.StageProgressEntity
import com.example.domain.model.GameCatalog
import com.example.domain.model.UpgradeStat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class StageOutcomeSummary(
  val stageNumber: Int,
  val won: Boolean,
  val starsEarned: Int,
  val score: Int,
  val coinsEarned: Int,
  val bonusRewardCoins: Int,
  val nearMisses: Int,
  val isNewBestScore: Boolean,
  val unlockedNextStage: Boolean
)

class MotoriRepository(private val dao: MotoriDao) {

  val profileFlow: Flow<PlayerProfileEntity> =
    dao.observeProfile().map { it ?: PlayerProfileEntity() }

  val bikesFlow: Flow<List<BikeProgressEntity>> = dao.observeBikes()

  val stagesFlow: Flow<List<StageProgressEntity>> = dao.observeStages()

  suspend fun ensureSeeded() {
    if (dao.getProfileOnce() == null) {
      dao.upsertProfile(PlayerProfileEntity())
    }
    val initialBikes = GameCatalog.bikes.map { spec ->
      BikeProgressEntity(
        bikeId = spec.id,
        unlocked = spec.priceCoins == 0,
        speedLevel = 1,
        handlingLevel = 1,
        armorLevel = 1,
        turboLevel = 1
      )
    }
    dao.insertBikesIfAbsent(initialBikes)

    val initialStages = GameCatalog.stages.map { spec ->
      StageProgressEntity(
        stageNumber = spec.stageNumber,
        unlocked = spec.stageNumber == 1
      )
    }
    dao.insertStagesIfAbsent(initialStages)
  }

  suspend fun selectBike(bikeId: String) {
    ensureSeeded()
    val bike = dao.getBikeOnce(bikeId) ?: return
    if (!bike.unlocked) return
    val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
    dao.upsertProfile(profile.copy(selectedBikeId = bikeId))
  }

  suspend fun purchaseBike(bikeId: String): Boolean {
    ensureSeeded()
    val spec = GameCatalog.getBike(bikeId)
    val bike = dao.getBikeOnce(bikeId) ?: return false
    if (bike.unlocked) return true
    val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
    if (profile.coins < spec.priceCoins) return false

    dao.upsertProfile(
      profile.copy(
        coins = profile.coins - spec.priceCoins,
        selectedBikeId = bikeId
      )
    )
    dao.upsertBike(bike.copy(unlocked = true))
    return true
  }

  suspend fun upgradeBikeStat(bikeId: String, stat: UpgradeStat): Boolean {
    ensureSeeded()
    val bike = dao.getBikeOnce(bikeId) ?: return false
    if (!bike.unlocked) return false

    val currentLevel = when (stat) {
      UpgradeStat.SPEED -> bike.speedLevel
      UpgradeStat.HANDLING -> bike.handlingLevel
      UpgradeStat.ARMOR -> bike.armorLevel
      UpgradeStat.TURBO -> bike.turboLevel
    }
    if (currentLevel >= stat.maxLevel) return false

    val cost = GameCatalog.upgradeCost(currentLevel)
    val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
    if (profile.coins < cost) return false

    val updatedBike = when (stat) {
      UpgradeStat.SPEED -> bike.copy(speedLevel = currentLevel + 1)
      UpgradeStat.HANDLING -> bike.copy(handlingLevel = currentLevel + 1)
      UpgradeStat.ARMOR -> bike.copy(armorLevel = currentLevel + 1)
      UpgradeStat.TURBO -> bike.copy(turboLevel = currentLevel + 1)
    }

    dao.upsertProfile(profile.copy(coins = profile.coins - cost))
    dao.upsertBike(updatedBike)
    return true
  }

  suspend fun toggleSound() {
    ensureSeeded()
    val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
    dao.upsertProfile(profile.copy(soundEnabled = !profile.soundEnabled))
  }

  suspend fun toggleHaptics() {
    ensureSeeded()
    val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
    dao.upsertProfile(profile.copy(hapticsEnabled = !profile.hapticsEnabled))
  }

  suspend fun recordStageOutcome(
    stageNumber: Int,
    won: Boolean,
    score: Int,
    coinsCollected: Int,
    nearMisses: Int
  ): StageOutcomeSummary {
    ensureSeeded()
    val stageSpec = GameCatalog.getStage(stageNumber)
    val existingStage = dao.getStageOnce(stageNumber)
      ?: StageProgressEntity(stageNumber = stageNumber, unlocked = true)
    val profile = dao.getProfileOnce() ?: PlayerProfileEntity()

    val starsEarned = if (!won) {
      0
    } else {
      when {
        score >= stageSpec.threeStarScore -> 3
        score >= stageSpec.twoStarScore -> 2
        else -> 1
      }
    }

    val bonusCoins = if (won) {
      if (existingStage.stars == 0) stageSpec.completionRewardCoins else stageSpec.completionRewardCoins / 3
    } else {
      0
    }

    val totalCoinsEarned = coinsCollected + bonusCoins
    val isNewBestScore = score > existingStage.bestScore

    dao.upsertStage(
      existingStage.copy(
        unlocked = true,
        stars = maxOf(existingStage.stars, starsEarned),
        bestScore = maxOf(existingStage.bestScore, score),
        bestNearMisses = maxOf(existingStage.bestNearMisses, nearMisses)
      )
    )

    var unlockedNext = false
    if (won && stageNumber < GameCatalog.stages.size) {
      val nextStage = dao.getStageOnce(stageNumber + 1)
      if (nextStage != null && !nextStage.unlocked) {
        dao.upsertStage(nextStage.copy(unlocked = true))
        unlockedNext = true
      }
    }

    dao.upsertProfile(
      profile.copy(
        coins = profile.coins + totalCoinsEarned,
        totalNearMisses = profile.totalNearMisses + nearMisses,
        highScore = maxOf(profile.highScore, score)
      )
    )

    return StageOutcomeSummary(
      stageNumber = stageNumber,
      won = won,
      starsEarned = starsEarned,
      score = score,
      coinsEarned = totalCoinsEarned,
      bonusRewardCoins = bonusCoins,
      nearMisses = nearMisses,
      isNewBestScore = isNewBestScore,
      unlockedNextStage = unlockedNext
    )
  }
}
