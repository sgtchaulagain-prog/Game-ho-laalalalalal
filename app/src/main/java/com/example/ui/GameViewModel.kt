package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GameRepository
import com.example.data.local.MetroDashDatabase
import com.example.data.local.MissionProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.RunCompletionInput
import com.example.data.local.RunCompletionResult
import com.example.data.local.RunRecordEntity
import com.example.game.GameEngine
import com.example.game.GameHudState
import com.example.game.GamePhase
import com.example.game.PowerUpType
import com.example.game.SoundEffects
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
  HOME,
  PLAYING,
  GARAGE,
  RECORDS,
}

class GameViewModel @JvmOverloads constructor(application: Application) :
  AndroidViewModel(application) {
  private val repository =
    GameRepository(MetroDashDatabase.getInstance(application).gameDao())
  private val soundEffects = SoundEffects()

  val engine = GameEngine(onSound = { soundEffects.play(it) })

  val profile: StateFlow<PlayerProfileEntity> =
    repository.profileFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = PlayerProfileEntity(),
    )

  val unlockedIds: StateFlow<Set<String>> =
    repository.unlockedIdsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = setOf("dash", "classic"),
    )

  val recentRuns: StateFlow<List<RunRecordEntity>> =
    repository.recentRunsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val missions: StateFlow<List<MissionProgressEntity>> =
    repository.missionsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val _currentScreen = MutableStateFlow(AppScreen.HOME)
  val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

  private val _hudState = MutableStateFlow(GameHudState())
  val hudState: StateFlow<GameHudState> = _hudState.asStateFlow()

  private val _lastRunResult = MutableStateFlow<RunCompletionResult?>(null)
  val lastRunResult: StateFlow<RunCompletionResult?> = _lastRunResult.asStateFlow()

  private val _shopMessage = MutableStateFlow<String?>(null)
  val shopMessage: StateFlow<String?> = _shopMessage.asStateFlow()

  private var runRecordedForCurrentCrash = false
  private var highScoreCelebratedThisRun = false

  init {
    viewModelScope.launch {
      repository.ensureInitialized()
      repository.profileFlow.collect { p -> soundEffects.enabled = p.soundEnabled }
    }
  }

  fun navigateTo(screen: AppScreen) {
    if (_currentScreen.value == AppScreen.PLAYING && screen != AppScreen.PLAYING) {
      engine.resetToReady()
    }
    _currentScreen.value = screen
  }

  fun startRun() {
    val p = profile.value
    soundEffects.enabled = p.soundEnabled
    _lastRunResult.value = null
    runRecordedForCurrentCrash = false
    highScoreCelebratedThisRun = false
    engine.startNewRun(
      baseMultiplier = p.scoreMultiplier,
      hoverboardStock = p.hoverboardStock,
      magnetLevel = p.magnetLevel,
      multiplierLevel = p.multiplierLevel,
      jetpackLevel = p.jetpackLevel,
      sneakersLevel = p.sneakersLevel,
    )
    _hudState.value = engine.snapshotHudState()
    _currentScreen.value = AppScreen.PLAYING
  }

  fun stepFrame(dtSeconds: Float) {
    if (engine.phase != GamePhase.RUNNING) return
    engine.step(dtSeconds)

    val prevHigh = profile.value.highScore
    if (!highScoreCelebratedThisRun && prevHigh > 0L && engine.scoreFloat.toLong() > prevHigh) {
      highScoreCelebratedThisRun = true
      engine.showBanner("NEW HIGH SCORE!")
    }

    val snapshot = engine.snapshotHudState()
    _hudState.value = snapshot

    if (snapshot.phase == GamePhase.CRASHED && !runRecordedForCurrentCrash) {
      runRecordedForCurrentCrash = true
      val p = profile.value
      viewModelScope.launch {
        val result =
          repository.recordCompletedRun(
            RunCompletionInput(
              score = snapshot.score,
              distanceMeters = snapshot.distanceMeters,
              coinsCollected = snapshot.coinsCollected,
              dangersDodged = snapshot.dangersDodged,
              jumpsPerformed = engine.jumpsPerformed,
              slidesPerformed = engine.slidesPerformed,
              powerUpsCollected = engine.powerUpsCollected,
              hoverboardsConsumed = engine.hoverboardsConsumed,
              runnerId = p.selectedRunnerId,
              boardId = p.selectedBoardId,
              crashReason = snapshot.crashReason,
            )
          )
        _lastRunResult.value = result
      }
    }
  }

  fun pauseGame() {
    engine.pause()
    _hudState.value = engine.snapshotHudState()
  }

  fun resumeGame() {
    engine.resume()
    _hudState.value = engine.snapshotHudState()
  }

  fun selectOrBuyRunner(runnerId: String) {
    viewModelScope.launch {
      val ok = repository.selectOrBuyRunner(runnerId)
      _shopMessage.value = if (ok) null else "Not enough coins for this runner!"
    }
  }

  fun selectOrBuyBoard(boardId: String) {
    viewModelScope.launch {
      val ok = repository.selectOrBuyBoard(boardId)
      _shopMessage.value = if (ok) null else "Not enough coins for this hoverboard!"
    }
  }

  fun buyHoverboardCharge() {
    viewModelScope.launch {
      val ok = repository.buyHoverboardCharge()
      _shopMessage.value = if (ok) "+1 Hoverboard Shield added!" else "Not enough coins!"
    }
  }

  fun upgradePowerUp(type: PowerUpType) {
    viewModelScope.launch {
      val ok = repository.upgradePowerUp(type)
      _shopMessage.value = if (ok) "${type.title} upgraded!" else "Not enough coins to upgrade!"
    }
  }

  fun clearShopMessage() {
    _shopMessage.value = null
  }

  fun toggleSound() {
    val next = !profile.value.soundEnabled
    soundEffects.enabled = next
    viewModelScope.launch { repository.setSoundEnabled(next) }
  }

  fun toggleHaptics() {
    val next = !profile.value.hapticsEnabled
    viewModelScope.launch { repository.setHapticsEnabled(next) }
  }
}
