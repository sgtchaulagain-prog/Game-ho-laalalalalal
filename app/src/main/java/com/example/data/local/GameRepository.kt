package com.example.data.local

import com.example.game.GameCatalog
import com.example.game.MissionMetric
import com.example.game.PowerUpType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class RunCompletionInput(
  val score: Long,
  val distanceMeters: Int,
  val coinsCollected: Int,
  val dangersDodged: Int,
  val jumpsPerformed: Int,
  val slidesPerformed: Int,
  val powerUpsCollected: Int,
  val hoverboardsConsumed: Int,
  val runnerId: String,
  val boardId: String,
  val crashReason: String,
)

data class RunCompletionResult(
  val isNewHighScore: Boolean,
  val newlyCompletedMissionTitles: List<String>,
  val bonusCoinsEarned: Int,
  val updatedMultiplier: Int,
)

class GameRepository(private val dao: GameDao) {
  val profileFlow: Flow<PlayerProfileEntity> =
    dao.observeProfile().map { it ?: PlayerProfileEntity() }

  val unlockedIdsFlow: Flow<Set<String>> =
    dao.observeUnlockables().map { list ->
      list.filter { it.unlocked }.map { it.id }.toSet()
    }

  val recentRunsFlow: Flow<List<RunRecordEntity>> = dao.observeRecentRuns()
  val topRunsFlow: Flow<List<RunRecordEntity>> = dao.observeTopRuns()
  val missionsFlow: Flow<List<MissionProgressEntity>> = dao.observeMissions()

  suspend fun ensureInitialized() {
    if (dao.getProfileOnce() == null) {
      dao.upsertProfile(PlayerProfileEntity())
    }
    if (dao.getUnlockablesOnce().isEmpty()) {
      val defaults =
        GameCatalog.runners.map { r ->
          UnlockableEntity(id = r.id, category = "RUNNER", unlocked = r.cost == 0)
        } +
          GameCatalog.hoverboards.map { b ->
            UnlockableEntity(id = b.id, category = "BOARD", unlocked = b.cost == 0)
          }
      dao.upsertUnlockables(defaults)
    }
    if (dao.getMissionsOnce().isEmpty()) {
      dao.upsertMissions(GameCatalog.missions.map { MissionProgressEntity(missionId = it.id) })
    }
  }

  suspend fun selectOrBuyRunner(runnerId: String): Boolean {
    ensureInitialized()
    val runner = GameCatalog.findRunner(runnerId)
    val profile = dao.getProfileOnce() ?: return false
    val unlocked = dao.getUnlockablesOnce().firstOrNull { it.id == runner.id }?.unlocked == true
    if (unlocked) {
      dao.upsertProfile(profile.copy(selectedRunnerId = runner.id))
      return true
    }
    if (profile.totalCoins < runner.cost) return false
    dao.upsertUnlockable(UnlockableEntity(id = runner.id, category = "RUNNER", unlocked = true))
    dao.upsertProfile(
      profile.copy(
        totalCoins = profile.totalCoins - runner.cost,
        selectedRunnerId = runner.id,
      )
    )
    return true
  }

  suspend fun selectOrBuyBoard(boardId: String): Boolean {
    ensureInitialized()
    val board = GameCatalog.findBoard(boardId)
    val profile = dao.getProfileOnce() ?: return false
    val unlocked = dao.getUnlockablesOnce().firstOrNull { it.id == board.id }?.unlocked == true
    if (unlocked) {
      dao.upsertProfile(profile.copy(selectedBoardId = board.id))
      return true
    }
    if (profile.totalCoins < board.cost) return false
    dao.upsertUnlockable(UnlockableEntity(id = board.id, category = "BOARD", unlocked = true))
    dao.upsertProfile(
      profile.copy(
        totalCoins = profile.totalCoins - board.cost,
        selectedBoardId = board.id,
      )
    )
    return true
  }

  suspend fun buyHoverboardCharge(): Boolean {
    ensureInitialized()
    val profile = dao.getProfileOnce() ?: return false
    if (profile.totalCoins < GameCatalog.HOVERBOARD_CHARGE_COST) return false
    dao.upsertProfile(
      profile.copy(
        totalCoins = profile.totalCoins - GameCatalog.HOVERBOARD_CHARGE_COST,
        hoverboardStock = (profile.hoverboardStock + 1).coerceAtMost(99),
      )
    )
    return true
  }

  suspend fun upgradePowerUp(type: PowerUpType): Boolean {
    ensureInitialized()
    val profile = dao.getProfileOnce() ?: return false
    val currentLevel =
      when (type) {
        PowerUpType.MAGNET -> profile.magnetLevel
        PowerUpType.MULTIPLIER_2X -> profile.multiplierLevel
        PowerUpType.JETPACK -> profile.jetpackLevel
        PowerUpType.SUPER_SNEAKERS -> profile.sneakersLevel
      }
    val cost = PowerUpType.upgradeCost(currentLevel) ?: return false
    if (profile.totalCoins < cost) return false
    val updated =
      when (type) {
        PowerUpType.MAGNET -> profile.copy(magnetLevel = currentLevel + 1)
        PowerUpType.MULTIPLIER_2X -> profile.copy(multiplierLevel = currentLevel + 1)
        PowerUpType.JETPACK -> profile.copy(jetpackLevel = currentLevel + 1)
        PowerUpType.SUPER_SNEAKERS -> profile.copy(sneakersLevel = currentLevel + 1)
      }.copy(totalCoins = profile.totalCoins - cost)
    dao.upsertProfile(updated)
    return true
  }

  suspend fun setSoundEnabled(enabled: Boolean) {
    ensureInitialized()
    val profile = dao.getProfileOnce() ?: return
    dao.upsertProfile(profile.copy(soundEnabled = enabled))
  }

  suspend fun setHapticsEnabled(enabled: Boolean) {
    ensureInitialized()
    val profile = dao.getProfileOnce() ?: return
    dao.upsertProfile(profile.copy(hapticsEnabled = enabled))
  }

  suspend fun recordCompletedRun(input: RunCompletionInput): RunCompletionResult {
    ensureInitialized()
    val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
    val currentMissions = dao.getMissionsOnce().associateBy { it.missionId }.toMutableMap()
    val completedTitles = mutableListOf<String>()
    var bonusCoins = 0

    val updatedMissions =
      GameCatalog.missions.map { template ->
        val existing = currentMissions[template.id] ?: MissionProgressEntity(template.id)
        if (existing.completed) {
          existing
        } else {
          val nextProgress =
            when (template.metric) {
              MissionMetric.DISTANCE_SINGLE_RUN ->
                maxOf(existing.currentProgress, input.distanceMeters)
              MissionMetric.COINS_SINGLE_RUN ->
                maxOf(existing.currentProgress, input.coinsCollected)
              MissionMetric.DANGERS_DODGED_TOTAL -> existing.currentProgress + input.dangersDodged
              MissionMetric.JUMPS_TOTAL -> existing.currentProgress + input.jumpsPerformed
              MissionMetric.SLIDES_TOTAL -> existing.currentProgress + input.slidesPerformed
              MissionMetric.POWERUPS_COLLECTED_TOTAL ->
                existing.currentProgress + input.powerUpsCollected
            }.coerceAtMost(template.targetValue)

          val justCompleted = nextProgress >= template.targetValue
          if (justCompleted) {
            completedTitles += template.title
            bonusCoins += template.coinReward
          }
          existing.copy(currentProgress = nextProgress, completed = justCompleted)
        }
      }
    dao.upsertMissions(updatedMissions)

    val completedCount = updatedMissions.count { it.completed }
    val newMultiplier = 1 + completedCount
    val isNewHigh = input.score > profile.highScore
    val newHoverboardStock = (profile.hoverboardStock - input.hoverboardsConsumed).coerceAtLeast(0)

    dao.upsertProfile(
      profile.copy(
        highScore = maxOf(profile.highScore, input.score),
        totalCoins = profile.totalCoins + input.coinsCollected + bonusCoins,
        totalRuns = profile.totalRuns + 1,
        totalDistanceMeters = profile.totalDistanceMeters + input.distanceMeters,
        totalDangersDodged = profile.totalDangersDodged + input.dangersDodged,
        scoreMultiplier = newMultiplier,
        hoverboardStock = newHoverboardStock,
      )
    )

    dao.insertRunRecord(
      RunRecordEntity(
        score = input.score,
        distanceMeters = input.distanceMeters,
        coinsCollected = input.coinsCollected,
        dangersDodged = input.dangersDodged,
        runnerId = input.runnerId,
        boardId = input.boardId,
        crashReason = input.crashReason,
      )
    )

    return RunCompletionResult(
      isNewHighScore = isNewHigh,
      newlyCompletedMissionTitles = completedTitles,
      bonusCoinsEarned = bonusCoins,
      updatedMultiplier = newMultiplier,
    )
  }
}
