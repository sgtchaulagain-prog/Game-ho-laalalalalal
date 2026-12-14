package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.RunCompletionResult
import com.example.game.GameCatalog
import com.example.game.GameEngine
import com.example.game.GameHudState
import com.example.game.GamePhase
import com.example.game.PowerUpType
import com.example.ui.theme.BoostMint
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GraffitiGold
import com.example.ui.theme.MidnightMetro
import com.example.ui.theme.RailCardSurface
import com.example.ui.theme.SignalMagenta
import kotlin.math.abs

@Composable
fun PlayScreen(
  engine: GameEngine,
  hud: GameHudState,
  profile: PlayerProfileEntity,
  lastRunResult: RunCompletionResult?,
  onStepFrame: (Float) -> Unit,
  onPause: () -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onQuitHome: () -> Unit,
  onOpenGarage: () -> Unit,
  onToggleSound: () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  var frameTick by remember { mutableLongStateOf(0L) }
  var lastTapUptimeMs by remember { mutableLongStateOf(0L) }

  BackHandler {
    when (hud.phase) {
      GamePhase.RUNNING -> onPause()
      GamePhase.PAUSED -> onResume()
      GamePhase.CRASHED,
      GamePhase.READY -> onQuitHome()
    }
  }

  // 60fps simulation loop
  LaunchedEffect(hud.phase) {
    if (hud.phase == GamePhase.RUNNING) {
      var lastNanos = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastNanos = now
        onStepFrame(dt)
        frameTick += 1L
      }
    }
  }

  val runnerSkin = GameCatalog.findRunner(profile.selectedRunnerId)
  val boardSkin = GameCatalog.findBoard(profile.selectedBoardId)

  fun triggerHaptic() {
    if (profile.hapticsEnabled) {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(MidnightMetro)
        .pointerInput(hud.phase) {
          if (hud.phase != GamePhase.RUNNING) return@pointerInput
          val thresholdPx = 36f
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val startPos = down.position
            var triggeredSwipe = false

            while (true) {
              val event = awaitPointerEvent()
              val change = event.changes.firstOrNull { it.id == down.id } ?: break
              if (!change.pressed) {
                if (!triggeredSwipe) {
                  val nowMs = System.currentTimeMillis()
                  if (nowMs - lastTapUptimeMs in 40L..320L) {
                    lastTapUptimeMs = 0L
                    if (engine.activateHoverboard()) {
                      triggerHaptic()
                    }
                  } else {
                    lastTapUptimeMs = nowMs
                  }
                }
                break
              }

              if (!triggeredSwipe) {
                val dx = change.position.x - startPos.x
                val dy = change.position.y - startPos.y
                if (abs(dx) >= thresholdPx || abs(dy) >= thresholdPx) {
                  triggeredSwipe = true
                  change.consume()
                  if (abs(dx) > abs(dy)) {
                    if (dx > 0f) engine.moveRight() else engine.moveLeft()
                  } else {
                    if (dy < 0f) engine.jump() else engine.slide()
                  }
                  triggerHaptic()
                }
              }
            }
          }
        }
  ) {
    // 3D-Perspective Track & Game World
    GameCanvas(
      engine = engine,
      frameTick = frameTick,
      runnerSkin = runnerSkin,
      boardSkin = boardSkin,
      modifier = Modifier.fillMaxSize(),
    )

    // Top & Edge Arcade HUD
    Box(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      // Top HUD Row
      Row(
        modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        // Score & Multiplier card
        Surface(
          color = MidnightMetro.copy(alpha = 0.72f),
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
        ) {
          Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = hud.score.toString().padStart(6, '0'),
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                modifier = Modifier.testTag("hud_score_text"),
              )
              Surface(
                color =
                  if (hud.multiplier2xRemainingFrac > 0f) ElectricCyan
                  else GraffitiGold.copy(alpha = 0.22f),
                shape = CircleShape,
              ) {
                Text(
                  text = "x${hud.activeMultiplier}",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (hud.multiplier2xRemainingFrac > 0f) MidnightMetro else GraffitiGold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              text = "${hud.distanceMeters}m • ${hud.speedKmh} km/h • ${hud.dangersDodged} dodged",
              style = MaterialTheme.typography.labelMedium,
              color = ElectricCyan,
            )
          }
        }

        // Right Coin Pill + Pause Button
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = MidnightMetro.copy(alpha = 0.72f),
            shape = CircleShape,
            border = BorderStroke(1.dp, GraffitiGold.copy(alpha = 0.5f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Default.MonetizationOn,
                contentDescription = null,
                tint = GraffitiGold,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "${hud.coinsCollected}",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                modifier = Modifier.testTag("hud_coins_text"),
              )
            }
          }

          IconButton(
            onClick = onPause,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("pause_button"),
            colors =
              IconButtonDefaults.iconButtonColors(
                containerColor = MidnightMetro.copy(alpha = 0.78f),
                contentColor = Color.White,
              ),
          ) {
            Icon(
              imageVector = Icons.Default.Pause,
              contentDescription = stringResource(R.string.cd_pause_game),
            )
          }
        }
      }

      // Active Power-Up Timers (Left column)
      Column(
        modifier = Modifier.align(Alignment.CenterStart).padding(top = 64.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (hud.hoverboardRemainingFrac > 0f) {
          PowerUpTimerChip("SHIELD", ElectricCyan, hud.hoverboardRemainingFrac)
        }
        if (hud.magnetRemainingFrac > 0f) {
          PowerUpTimerChip(
            PowerUpType.MAGNET.shortTag,
            PowerUpType.MAGNET.accentColor,
            hud.magnetRemainingFrac,
          )
        }
        if (hud.multiplier2xRemainingFrac > 0f) {
          PowerUpTimerChip(
            PowerUpType.MULTIPLIER_2X.shortTag,
            PowerUpType.MULTIPLIER_2X.accentColor,
            hud.multiplier2xRemainingFrac,
          )
        }
        if (hud.jetpackRemainingFrac > 0f) {
          PowerUpTimerChip(
            PowerUpType.JETPACK.shortTag,
            PowerUpType.JETPACK.accentColor,
            hud.jetpackRemainingFrac,
          )
        }
        if (hud.sneakersRemainingFrac > 0f) {
          PowerUpTimerChip(
            PowerUpType.SUPER_SNEAKERS.shortTag,
            PowerUpType.SUPER_SNEAKERS.accentColor,
            hud.sneakersRemainingFrac,
          )
        }
      }

      // Dynamic Event / Warden Alert Banner
      Column(
        modifier = Modifier.align(Alignment.TopCenter).padding(top = 84.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        AnimatedVisibility(visible = hud.bannerEventText != null, enter = fadeIn(), exit = fadeOut()) {
          Surface(
            color = GraffitiGold,
            shape = CircleShape,
          ) {
            Text(
              text = hud.bannerEventText ?: "",
              style = MaterialTheme.typography.labelLarge,
              color = MidnightMetro,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
          }
        }

        if (hud.wardenChaseSec > 0f && hud.wardenChaseSec < GameEngine.WARDEN_DANGER_DURATION - 0.1f && hud.distanceMeters > 20) {
          Surface(
            color = DangerCrimson.copy(alpha = 0.88f),
            shape = CircleShape,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = stringResource(R.string.warden_warning),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
              )
            }
          }
        }
      }

      // Swipe tutorial hint at start of run
      AnimatedVisibility(
        visible = hud.phase == GamePhase.RUNNING && hud.distanceMeters < 45,
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp),
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        Surface(
          color = MidnightMetro.copy(alpha = 0.78f),
          shape = CircleShape,
          border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
        ) {
          Text(
            text = stringResource(R.string.swipe_hint),
            style = MaterialTheme.typography.labelMedium,
            color = ElectricCyan,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
          )
        }
      }

      // Dedicated Hoverboard Shield Button (Bottom Right)
      if (hud.phase == GamePhase.RUNNING) {
        FloatingActionButton(
          onClick = {
            if (engine.activateHoverboard()) {
              triggerHaptic()
            }
          },
          modifier =
            Modifier.align(Alignment.BottomEnd)
              .size(64.dp)
              .testTag("hoverboard_button"),
          containerColor =
            if (hud.hoverboardRemainingFrac > 0f) ElectricCyan
            else if (hud.hoverboardStock > 0) RailCardSurface
            else RailCardSurface.copy(alpha = 0.45f),
          contentColor =
            if (hud.hoverboardRemainingFrac > 0f) MidnightMetro else ElectricCyan,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Default.Shield,
              contentDescription = stringResource(R.string.cd_activate_board),
              modifier = Modifier.size(22.dp),
            )
            Text(
              text =
                if (hud.hoverboardRemainingFrac > 0f) "ON" else "x${hud.hoverboardStock}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }

    // Pause Overlay
    if (hud.phase == GamePhase.PAUSED) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(MidnightMetro.copy(alpha = 0.78f))
            .testTag("pause_overlay"),
        contentAlignment = Alignment.Center,
      ) {
        Card(
          modifier = Modifier.padding(24.dp).widthIn(max = 400.dp).fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = RailCardSurface),
          border = BorderStroke(1.5.dp, ElectricCyan.copy(alpha = 0.6f)),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = stringResource(R.string.pause_title),
              style = MaterialTheme.typography.headlineLarge,
              color = Color.White,
            )
            Text(
              text = "Score: ${hud.score} • ${hud.distanceMeters}m",
              style = MaterialTheme.typography.titleMedium,
              color = ElectricCyan,
            )

            Button(
              onClick = onResume,
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("resume_button"),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = ElectricCyan,
                  contentColor = MidnightMetro,
                ),
            ) {
              Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.action_resume),
                style = MaterialTheme.typography.labelLarge,
              )
            }

            OutlinedButton(
              onClick = onRestart,
              modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pause_restart_button"),
              border = BorderStroke(1.dp, GraffitiGold),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = GraffitiGold),
            ) {
              Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.action_restart),
                style = MaterialTheme.typography.labelLarge,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = onToggleSound,
                modifier = Modifier.weight(1f).height(48.dp),
              ) {
                Icon(
                  imageVector =
                    if (profile.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                    else Icons.AutoMirrored.Filled.VolumeOff,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (profile.soundEnabled) "SFX ON" else "MUTED")
              }

              OutlinedButton(
                onClick = onQuitHome,
                modifier = Modifier.weight(1f).height(48.dp).testTag("pause_home_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Home,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_home))
              }
            }
          }
        }
      }
    }

    // Game Over Summary Overlay
    if (hud.phase == GamePhase.CRASHED) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(MidnightMetro.copy(alpha = 0.84f))
            .testTag("game_over_overlay"),
        contentAlignment = Alignment.Center,
      ) {
        Card(
          modifier = Modifier.padding(20.dp).widthIn(max = 420.dp).fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = RailCardSurface),
          border = BorderStroke(1.5.dp, SignalMagenta.copy(alpha = 0.7f)),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            if (lastRunResult?.isNewHighScore == true) {
              Surface(color = GraffitiGold, shape = CircleShape) {
                Text(
                  text = stringResource(R.string.new_best_badge),
                  style = MaterialTheme.typography.labelLarge,
                  color = MidnightMetro,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                )
              }
            }

            Text(
              text = stringResource(R.string.game_over_title),
              style = MaterialTheme.typography.displayMedium,
              color = DangerCrimson,
            )

            Text(
              text = hud.crashReason,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )

            Surface(
              modifier = Modifier.fillMaxWidth(),
              color = MidnightMetro.copy(alpha = 0.75f),
              shape = MaterialTheme.shapes.medium,
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text("FINAL SCORE", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                  Text(
                    text = "${hud.score}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  RunStatMetric("DISTANCE", "${hud.distanceMeters}m", Color.White)
                  RunStatMetric("COINS", "+${hud.coinsCollected}", GraffitiGold)
                  RunStatMetric("DODGED", "${hud.dangersDodged}", BoostMint)
                }
              }
            }

            if (lastRunResult != null && lastRunResult.newlyCompletedMissionTitles.isNotEmpty()) {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                color = BoostMint.copy(alpha = 0.14f),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, BoostMint.copy(alpha = 0.5f)),
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Default.Bolt,
                      contentDescription = null,
                      tint = BoostMint,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text =
                        "MISSION COMPLETE! +${lastRunResult.bonusCoinsEarned} COINS • x${lastRunResult.updatedMultiplier} MULT",
                      style = MaterialTheme.typography.labelMedium,
                      color = BoostMint,
                    )
                  }
                }
              }
            }

            Button(
              onClick = onRestart,
              modifier = Modifier.fillMaxWidth().height(54.dp).testTag("run_again_button"),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = ElectricCyan,
                  contentColor = MidnightMetro,
                ),
            ) {
              Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.action_restart),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = onOpenGarage,
                modifier = Modifier.weight(1f).height(48.dp).testTag("gameover_garage_button"),
                border = BorderStroke(1.dp, GraffitiGold.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GraffitiGold),
              ) {
                Icon(
                  imageVector = Icons.Default.ShoppingBag,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_garage))
              }

              OutlinedButton(
                onClick = onQuitHome,
                modifier = Modifier.weight(1f).height(48.dp).testTag("gameover_home_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Home,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_home))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PowerUpTimerChip(label: String, accent: Color, fraction: Float) {
  Surface(
    color = MidnightMetro.copy(alpha = 0.78f),
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp).width(78.dp)) {
      Text(text = label, style = MaterialTheme.typography.labelMedium, color = accent)
      Spacer(modifier = Modifier.height(3.dp))
      LinearProgressIndicator(
        progress = { fraction },
        modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
        color = accent,
        trackColor = RailCardSurface,
      )
    }
  }
}

@Composable
private fun RunStatMetric(label: String, value: String, valueColor: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge,
      color = valueColor,
    )
  }
}
