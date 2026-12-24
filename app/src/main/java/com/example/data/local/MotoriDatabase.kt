package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
  entities = [
    PlayerProfileEntity::class,
    BikeProgressEntity::class,
    StageProgressEntity::class
  ],
  version = 1,
  exportSchema = false
)
abstract class MotoriDatabase : RoomDatabase() {
  abstract fun motoriDao(): MotoriDao
}
