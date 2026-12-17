package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldShadow
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.HazardRed
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkTextDark
import com.example.ui.theme.InkTextMuted
import com.example.ui.theme.MintBoost
import com.example.ui.theme.PlayLime
import com.example.ui.theme.PlayLimeShadow
import com.example.ui.theme.SkyButtonBlue
import com.example.ui.theme.SkyButtonShadow
import com.example.ui.theme.SunnyOrange
import com.example.ui.theme.SunnyOrangeShadow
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
        .background(CobaltDeep)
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
    GameCanvas(
      engine = engine,
      frameTick = frameTick,
      runnerSkin = runnerSkin,
      boardSkin = boardSkin,
      modifier = Modifier.fillMaxSize(),
    )

    // Cartoon Arcade HUD
    Box(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(start = 14.dp, end = 14.dp, top = 28.dp, bottom = 10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        // Chunky Cream Score Badge
        Surface(
          color = CreamCard,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(2.5.dp, InkOutline),
          shadowElevation = 4.dp,
        ) {
          Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = hud.score.toString().padStart(5, '0'),
                style = MaterialTheme.typography.headlineLarge,
                color = InkTextDark,
                modifier = Modifier.testTag("hud_score_text"),
              )
              Surface(
                color = if (hud.multiplier2xRemainingFrac > 0f) PlayLime else CoinGold,
                shape = CircleShape,
                border = BorderStroke(2.dp, InkOutline),
              ) {
                Text(
                  text = "x${hud.activeMultiplier}",
                  style = MaterialTheme.typography.labelLarge,
                  color = InkTextDark,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              text = "${hud.distanceMeters}m • ${hud.dangersDodged} dodged",
              style = MaterialTheme.typography.labelMedium,
              color = InkTextMuted,
            )
          }
        }

        // Right Coin Pill + Sunny Pause Button
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          StatPill(
            icon = Icons.Default.MonetizationOn,
            iconTint = CoinGoldShadow,
            text = "${hud.coinsCollected}",
            testTag = "hud_coins_text",
          )

          IconButton(
            onClick = onPause,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .border(2.5.dp, InkOutline, CircleShape)
                .clip(CircleShape)
                .testTag("pause_button"),
            colors =
              IconButtonDefaults.iconButtonColors(
                containerColor = SunnyOrange,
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

      // Active Power-Up Timer Stickers (Left edge)
      Column(
        modifier = Modifier.align(Alignment.CenterStart).padding(top = 64.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (hud.hoverboardRemainingFrac > 0f) {
          PowerUpTimerChip("SHIELD", SkyButtonBlue, hud.hoverboardRemainingFrac)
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

      // Dynamic Event / Guard Warning Stickers
      Column(
        modifier = Modifier.align(Alignment.TopCenter).padding(top = 86.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        AnimatedVisibility(visible = hud.bannerEventText != null, enter = fadeIn(), exit = fadeOut()) {
          StickerBadge(
            text = hud.bannerEventText ?: "",
            backgroundColor = CoinGold,
            textColor = InkTextDark,
            tiltDegrees = -2f,
          )
        }

        if (
          hud.wardenChaseSec > 0f &&
            hud.wardenChaseSec < GameEngine.WARDEN_DANGER_DURATION - 0.1f &&
            hud.distanceMeters > 20
        ) {
          Surface(
            color = HazardRed,
            shape = CircleShape,
            border = BorderStroke(2.dp, InkOutline),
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

      // Helpful Controls Pill at Start of Run
      AnimatedVisibility(
        visible = hud.phase == GamePhase.RUNNING && hud.distanceMeters < 45,
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 84.dp),
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        Surface(
          color = CreamCard.copy(alpha = 0.94f),
          shape = CircleShape,
          border = BorderStroke(2.dp, InkOutline),
        ) {
          Text(
            text = stringResource(R.string.swipe_hint),
            style = MaterialTheme.typography.labelMedium,
            color = InkTextDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
          )
        }
      }

      // Chunky Hoverboard Shield Button
      if (hud.phase == GamePhase.RUNNING) {
        FloatingActionButton(
          onClick = {
            if (engine.activateHoverboard()) {
              triggerHaptic()
            }
          },
          modifier =
            Modifier.align(Alignment.BottomEnd)
              .size(66.dp)
              .border(2.5.dp, InkOutline, RoundedCornerShape(18.dp))
              .testTag("hoverboard_button"),
          shape = RoundedCornerShape(18.dp),
          containerColor =
            if (hud.hoverboardRemainingFrac > 0f) CoinGold
            else if (hud.hoverboardStock > 0) SkyButtonBlue
            else CreamWarm,
          contentColor = if (hud.hoverboardRemainingFrac > 0f) InkTextDark else Color.White,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Default.Shield,
              contentDescription = stringResource(R.string.cd_activate_board),
              modifier = Modifier.size(22.dp),
            )
            Text(
              text =
                if (hud.hoverboardRemainingFrac > 0f) "ON!" else "x${hud.hoverboardStock}",
              style = MaterialTheme.typography.labelMedium,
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
            .background(InkOutline.copy(alpha = 0.65f))
            .testTag("pause_overlay"),
        contentAlignment = Alignment.Center,
      ) {
        CartoonPanel(modifier = Modifier.padding(24.dp).widthIn(max = 390.dp).fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = stringResource(R.string.pause_title),
              style = MaterialTheme.typography.displayMedium,
              color = InkTextDark,
            )
            Text(
              text = "Score: ${hud.score} • ${hud.distanceMeters}m",
              style = MaterialTheme.typography.titleMedium,
              color = SkyButtonShadow,
            )

            ArcadePushButton(
              onClick = onResume,
              faceColor = PlayLime,
              shadowColor = PlayLimeShadow,
              height = 54.dp,
              contentColor = InkTextDark,
              modifier = Modifier.fillMaxWidth().testTag("resume_button"),
            ) {
              Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.action_resume),
                style = MaterialTheme.typography.titleMedium,
                color = InkTextDark,
              )
            }

            ArcadePushButton(
              onClick = onRestart,
              faceColor = SunnyOrange,
              shadowColor = SunnyOrangeShadow,
              height = 50.dp,
              contentColor = Color.White,
              modifier = Modifier.fillMaxWidth().testTag("pause_restart_button"),
            ) {
              Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.action_restart),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              ArcadePushButton(
                onClick = onToggleSound,
                faceColor = CreamWarm,
                shadowColor = Color(0xFFCBC1A8),
                height = 48.dp,
                contentColor = InkTextDark,
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  imageVector =
                    if (profile.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                    else Icons.AutoMirrored.Filled.VolumeOff,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (profile.soundEnabled) "SFX ON" else "MUTED",
                  style = MaterialTheme.typography.labelLarge,
                  color = InkTextDark,
                )
              }

              ArcadePushButton(
                onClick = onQuitHome,
                faceColor = SkyButtonBlue,
                shadowColor = SkyButtonShadow,
                height = 48.dp,
                contentColor = Color.White,
                modifier = Modifier.weight(1f).testTag("pause_home_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Home,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = stringResource(R.string.action_home),
                  style = MaterialTheme.typography.labelLarge,
                  color = Color.White,
                )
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
            .background(InkOutline.copy(alpha = 0.68f))
            .testTag("game_over_overlay"),
        contentAlignment = Alignment.Center,
      ) {
        CartoonPanel(modifier = Modifier.padding(20.dp).widthIn(max = 410.dp).fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            if (lastRunResult?.isNewHighScore == true) {
              StickerBadge(
                text = stringResource(R.string.new_best_badge),
                backgroundColor = CoinGold,
                textColor = InkTextDark,
                tiltDegrees = -2.5f,
              )
            }

            Text(
              text = stringResource(R.string.game_over_title),
              style = MaterialTheme.typography.displayMedium,
              color = HazardRed,
            )

            Text(
              text = hud.crashReason,
              style = MaterialTheme.typography.bodyMedium,
              color = InkTextMuted,
              textAlign = TextAlign.Center,
            )

            Surface(
              modifier = Modifier.fillMaxWidth(),
              color = CreamWarm,
              shape = MaterialTheme.shapes.medium,
              border = BorderStroke(2.dp, InkOutline),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    "FINAL SCORE",
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyButtonShadow,
                  )
                  Text(
                    text = "${hud.score}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = InkTextDark,
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  RunStatMetric("DISTANCE", "${hud.distanceMeters}m", InkTextDark)
                  RunStatMetric("COINS", "+${hud.coinsCollected}", CoinGoldShadow)
                  RunStatMetric("DODGED", "${hud.dangersDodged}", PlayLimeShadow)
                }
              }
            }

            if (lastRunResult != null && lastRunResult.newlyCompletedMissionTitles.isNotEmpty()) {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MintBoost.copy(alpha = 0.28f),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(2.dp, InkOutline),
              ) {
                Row(
                  modifier = Modifier.padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = SunnyOrangeShadow,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text =
                      "GOAL DONE! +${lastRunResult.bonusCoinsEarned} COINS • x${lastRunResult.updatedMultiplier} MULT",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkTextDark,
                  )
                }
              }
            }

            ArcadePushButton(
              onClick = onRestart,
              faceColor = PlayLime,
              shadowColor = PlayLimeShadow,
              height = 54.dp,
              contentColor = InkTextDark,
              modifier = Modifier.fillMaxWidth().testTag("run_again_button"),
            ) {
              Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.action_restart),
                style = MaterialTheme.typography.titleMedium,
                color = InkTextDark,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              ArcadePushButton(
                onClick = onOpenGarage,
                faceColor = SunnyOrange,
                shadowColor = SunnyOrangeShadow,
                height = 48.dp,
                contentColor = Color.White,
                modifier = Modifier.weight(1f).testTag("gameover_garage_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.ShoppingBag,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = stringResource(R.string.action_garage),
                  style = MaterialTheme.typography.labelLarge,
                  color = Color.White,
                )
              }

              ArcadePushButton(
                onClick = onQuitHome,
                faceColor = SkyButtonBlue,
                shadowColor = SkyButtonShadow,
                height = 48.dp,
                contentColor = Color.White,
                modifier = Modifier.weight(1f).testTag("gameover_home_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Home,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = stringResource(R.string.action_home),
                  style = MaterialTheme.typography.labelLarge,
                  color = Color.White,
                )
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
    color = CreamCard,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(2.dp, InkOutline),
    shadowElevation = 3.dp,
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp).width(78.dp)) {
      Text(text = label, style = MaterialTheme.typography.labelMedium, color = InkTextDark)
      Spacer(modifier = Modifier.height(3.dp))
      LinearProgressIndicator(
        progress = { fraction },
        modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
        color = accent,
        trackColor = CreamWarm,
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
      color = InkTextMuted,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge,
      color = valueColor,
    )
  }
}
