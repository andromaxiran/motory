package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MotoriDao {
  @Query("SELECT * FROM player_profile WHERE id = 1")
  fun observeProfile(): Flow<PlayerProfileEntity?>

  @Query("SELECT * FROM player_profile WHERE id = 1")
  suspend fun getProfileOnce(): PlayerProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProfile(profile: PlayerProfileEntity)

  @Query("SELECT * FROM bike_progress")
  fun observeBikes(): Flow<List<BikeProgressEntity>>

  @Query("SELECT * FROM bike_progress WHERE bikeId = :bikeId")
  suspend fun getBikeOnce(bikeId: String): BikeProgressEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertBike(bike: BikeProgressEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertBikesIfAbsent(bikes: List<BikeProgressEntity>)

  @Query("SELECT * FROM stage_progress ORDER BY stageNumber ASC")
  fun observeStages(): Flow<List<StageProgressEntity>>

  @Query("SELECT * FROM stage_progress WHERE stageNumber = :stageNumber")
  suspend fun getStageOnce(stageNumber: Int): StageProgressEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStage(stage: StageProgressEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertStagesIfAbsent(stages: List<StageProgressEntity>)
}
