package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities =
    [
      PlayerProfileEntity::class,
      UnlockableEntity::class,
      RunRecordEntity::class,
      MissionProgressEntity::class,
    ],
  version = 1,
  exportSchema = false,
)
abstract class MetroDashDatabase : RoomDatabase() {
  abstract fun gameDao(): GameDao

  companion object {
    @Volatile private var instance: MetroDashDatabase? = null

    fun getInstance(context: Context): MetroDashDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                MetroDashDatabase::class.java,
                "metro_dash.db",
              )
              .build()
              .also { instance = it }
        }
    }
  }
}
