package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.MotoriDatabase
import com.example.data.repository.MotoriRepository

class AppContainer(context: Context) {
  private val database: MotoriDatabase =
    Room.databaseBuilder(
      context.applicationContext,
      MotoriDatabase::class.java,
      "motori_offline.db"
    ).build()

  val repository: MotoriRepository = MotoriRepository(database.motoriDao())
}
