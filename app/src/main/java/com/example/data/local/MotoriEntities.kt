package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
  @PrimaryKey val id: Int = 1,
  val coins: Int = 120,
  val selectedBikeId: String = "honda_125",
  val totalNearMisses: Int = 0,
  val highScore: Int = 0,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true
)

@Entity(tableName = "bike_progress")
data class BikeProgressEntity(
  @PrimaryKey val bikeId: String,
  val unlocked: Boolean,
  val speedLevel: Int = 1,
  val handlingLevel: Int = 1,
  val armorLevel: Int = 1,
  val turboLevel: Int = 1
)

@Entity(tableName = "stage_progress")
data class StageProgressEntity(
  @PrimaryKey val stageNumber: Int,
  val unlocked: Boolean,
  val stars: Int = 0,
  val bestScore: Int = 0,
  val bestNearMisses: Int = 0
)
