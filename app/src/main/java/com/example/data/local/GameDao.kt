package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
  @Query("SELECT * FROM player_profile WHERE id = 1")
  fun observeProfile(): Flow<PlayerProfileEntity?>

  @Query("SELECT * FROM player_profile WHERE id = 1")
  suspend fun getProfileOnce(): PlayerProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProfile(profile: PlayerProfileEntity)

  @Query("SELECT * FROM unlockables")
  fun observeUnlockables(): Flow<List<UnlockableEntity>>

  @Query("SELECT * FROM unlockables")
  suspend fun getUnlockablesOnce(): List<UnlockableEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertUnlockables(items: List<UnlockableEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertUnlockable(item: UnlockableEntity)

  @Query("SELECT * FROM run_records ORDER BY score DESC LIMIT 15")
  fun observeTopRuns(): Flow<List<RunRecordEntity>>

  @Query("SELECT * FROM run_records ORDER BY timestampMillis DESC LIMIT 15")
  fun observeRecentRuns(): Flow<List<RunRecordEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRunRecord(record: RunRecordEntity)

  @Query("SELECT * FROM mission_progress")
  fun observeMissions(): Flow<List<MissionProgressEntity>>

  @Query("SELECT * FROM mission_progress")
  suspend fun getMissionsOnce(): List<MissionProgressEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMissions(missions: List<MissionProgressEntity>)
}
