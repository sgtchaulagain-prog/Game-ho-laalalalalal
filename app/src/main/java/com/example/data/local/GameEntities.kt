package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
  @PrimaryKey val id: Int = 1,
  val highScore: Long = 0L,
  val totalCoins: Int = 150,
  val totalRuns: Int = 0,
  val totalDistanceMeters: Long = 0L,
  val totalDangersDodged: Int = 0,
  val scoreMultiplier: Int = 1,
  val selectedRunnerId: String = "dash",
  val selectedBoardId: String = "classic",
  val hoverboardStock: Int = 3,
  val magnetLevel: Int = 1,
  val multiplierLevel: Int = 1,
  val jetpackLevel: Int = 1,
  val sneakersLevel: Int = 1,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

@Entity(tableName = "unlockables")
data class UnlockableEntity(
  @PrimaryKey val id: String,
  val category: String,
  val unlocked: Boolean,
)

@Entity(tableName = "run_records")
data class RunRecordEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val score: Long,
  val distanceMeters: Int,
  val coinsCollected: Int,
  val dangersDodged: Int,
  val runnerId: String,
  val boardId: String,
  val crashReason: String,
  val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "mission_progress")
data class MissionProgressEntity(
  @PrimaryKey val missionId: String,
  val currentProgress: Int = 0,
  val completed: Boolean = false,
)
