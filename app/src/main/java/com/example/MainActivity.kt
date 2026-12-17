package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.GarageScreen
import com.example.ui.HomeScreen
import com.example.ui.PlayScreen
import com.example.ui.RecordsScreen
import com.example.ui.theme.InkOutline
import com.example.ui.theme.MetroDashTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MetroDashTheme {
        val gameViewModel: GameViewModel = viewModel()
        val screen by gameViewModel.currentScreen.collectAsStateWithLifecycle()
        val profile by gameViewModel.profile.collectAsStateWithLifecycle()
        val unlockedIds by gameViewModel.unlockedIds.collectAsStateWithLifecycle()
        val recentRuns by gameViewModel.recentRuns.collectAsStateWithLifecycle()
        val missions by gameViewModel.missions.collectAsStateWithLifecycle()
        val hudState by gameViewModel.hudState.collectAsStateWithLifecycle()
        val lastRunResult by gameViewModel.lastRunResult.collectAsStateWithLifecycle()
        val shopMessage by gameViewModel.shopMessage.collectAsStateWithLifecycle()

        Box(modifier = Modifier.fillMaxSize()) {
          AnimatedContent(
            targetState = screen,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screen_transition",
          ) { target ->
            when (target) {
              AppScreen.HOME ->
                HomeScreen(
                  profile = profile,
                  missions = missions,
                  onStartRun = { gameViewModel.startRun() },
                  onOpenGarage = { gameViewModel.navigateTo(AppScreen.GARAGE) },
                  onOpenRecords = { gameViewModel.navigateTo(AppScreen.RECORDS) },
                  onToggleSound = { gameViewModel.toggleSound() },
                  onToggleHaptics = { gameViewModel.toggleHaptics() },
                )

              AppScreen.PLAYING ->
                PlayScreen(
                  engine = gameViewModel.engine,
                  hud = hudState,
                  profile = profile,
                  lastRunResult = lastRunResult,
                  onStepFrame = { dt -> gameViewModel.stepFrame(dt) },
                  onPause = { gameViewModel.pauseGame() },
                  onResume = { gameViewModel.resumeGame() },
                  onRestart = { gameViewModel.startRun() },
                  onQuitHome = { gameViewModel.navigateTo(AppScreen.HOME) },
                  onOpenGarage = { gameViewModel.navigateTo(AppScreen.GARAGE) },
                  onToggleSound = { gameViewModel.toggleSound() },
                )

              AppScreen.GARAGE ->
                GarageScreen(
                  profile = profile,
                  unlockedIds = unlockedIds,
                  shopMessage = shopMessage,
                  onClearMessage = { gameViewModel.clearShopMessage() },
                  onSelectOrBuyRunner = { id -> gameViewModel.selectOrBuyRunner(id) },
                  onSelectOrBuyBoard = { id -> gameViewModel.selectOrBuyBoard(id) },
                  onBuyHoverboardCharge = { gameViewModel.buyHoverboardCharge() },
                  onUpgradePowerUp = { type -> gameViewModel.upgradePowerUp(type) },
                  onBack = { gameViewModel.navigateTo(AppScreen.HOME) },
                )

              AppScreen.RECORDS ->
                RecordsScreen(
                  profile = profile,
                  missions = missions,
                  recentRuns = recentRuns,
                  onBack = { gameViewModel.navigateTo(AppScreen.HOME) },
                )
            }
          }

          GameWatermark(
            modifier =
              Modifier.align(Alignment.TopStart)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 16.dp, top = 2.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun GameWatermark(modifier: Modifier = Modifier) {
  Text(
    text = stringResource(R.string.game_watermark),
    style =
      MaterialTheme.typography.labelMedium.copy(
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.6.sp,
        shadow =
          Shadow(
            color = InkOutline.copy(alpha = 0.65f),
            offset = Offset(1.5f, 1.5f),
            blurRadius = 3f,
          ),
      ),
    color = Color.White.copy(alpha = 0.72f),
    maxLines = 1,
    softWrap = false,
    modifier = modifier.testTag("game_watermark"),
  )
}
