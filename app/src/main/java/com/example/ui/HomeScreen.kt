package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.MissionProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.game.GameCatalog
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldShadow
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkTextDark
import com.example.ui.theme.InkTextMuted
import com.example.ui.theme.PlayLime
import com.example.ui.theme.PlayLimeShadow
import com.example.ui.theme.SkyButtonBlue
import com.example.ui.theme.SkyButtonShadow
import com.example.ui.theme.SunnyOrange
import com.example.ui.theme.SunnyOrangeShadow

@Composable
fun HomeScreen(
  profile: PlayerProfileEntity,
  missions: List<MissionProgressEntity>,
  onStartRun: () -> Unit,
  onOpenGarage: () -> Unit,
  onOpenRecords: () -> Unit,
  onToggleSound: () -> Unit,
  onToggleHaptics: () -> Unit,
) {
  val activeRunner = GameCatalog.findRunner(profile.selectedRunnerId)
  val activeBoard = GameCatalog.findBoard(profile.selectedBoardId)
  val nextMission =
    GameCatalog.missions.firstOrNull { tmpl ->
      missions.firstOrNull { it.missionId == tmpl.id }?.completed != true
    }
  val nextMissionProgress =
    nextMission?.let { tmpl ->
      missions.firstOrNull { it.missionId == tmpl.id }?.currentProgress ?: 0
    } ?: 0

  Box(modifier = Modifier.fillMaxSize()) {
    // Live hand-crafted animated cartoon subway yard with the equipped runner & board!
    HomeSceneBackdrop(runner = activeRunner, board = activeBoard)

    Column(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(start = 18.dp, end = 18.dp, top = 28.dp, bottom = 14.dp)
          .widthIn(max = 560.dp)
          .align(Alignment.Center),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top Stats & Audio/Haptics Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          StatPill(
            icon = Icons.Default.MonetizationOn,
            iconTint = CoinGoldShadow,
            text = "${profile.totalCoins}",
            testTag = "home_coins_pill",
          )
          StatPill(
            icon = Icons.Default.Star,
            iconTint = SunnyOrange,
            text = "x${profile.scoreMultiplier}",
            testTag = "home_multiplier_pill",
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onToggleSound,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .border(2.dp, InkOutline, CircleShape)
                .clip(CircleShape)
                .testTag("sound_toggle_button"),
            colors =
              IconButtonDefaults.iconButtonColors(
                containerColor = CreamCard,
                contentColor = if (profile.soundEnabled) SkyButtonShadow else InkTextMuted,
              ),
          ) {
            Icon(
              imageVector =
                if (profile.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                else Icons.AutoMirrored.Filled.VolumeOff,
              contentDescription = stringResource(R.string.cd_sound_toggle),
            )
          }

          IconButton(
            onClick = onToggleHaptics,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .border(2.dp, InkOutline, CircleShape)
                .clip(CircleShape)
                .testTag("haptics_toggle_button"),
            colors =
              IconButtonDefaults.iconButtonColors(
                containerColor = CreamCard,
                contentColor = if (profile.hapticsEnabled) PlayLimeShadow else InkTextMuted,
              ),
          ) {
            Icon(
              imageVector = Icons.Default.Vibration,
              contentDescription = stringResource(R.string.cd_haptics_toggle),
            )
          }
        }
      }

      // Playful Tilted Cartoon Title Logo at Top-Center (leaves center open for animated character!)
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
      ) {
        Box(
          modifier = Modifier.graphicsLayer { rotationZ = -2.5f },
          contentAlignment = Alignment.Center,
        ) {
          // Comic drop shadow
          Text(
            text = "METRO\nDASH",
            style = MaterialTheme.typography.displayLarge.copy(lineHeight = 46.sp),
            color = InkOutline,
            textAlign = TextAlign.Center,
            modifier = Modifier.offset(x = 4.dp, y = 5.dp),
          )
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "METRO",
              style = MaterialTheme.typography.displayLarge.copy(lineHeight = 46.sp),
              color = Color.White,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "DASH",
              style = MaterialTheme.typography.displayLarge.copy(lineHeight = 46.sp),
              color = CoinGold,
              textAlign = TextAlign.Center,
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        StickerBadge(
          text = "BEST SCORE: ${profile.highScore}",
          backgroundColor = CreamCard,
          textColor = InkTextDark,
          tiltDegrees = 2f,
        )
      }

      // Spacer lets the animated cartoon character shine right in the center!
      Spacer(modifier = Modifier.weight(1f))

      // Bottom Compact Loadout + Chunky 3D Arcade Action Buttons
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        CartoonPanel(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(36.dp)
                      .clip(CircleShape)
                      .background(activeRunner.jacketColor)
                      .border(2.dp, InkOutline, CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Box(
                    modifier =
                      Modifier.size(12.dp).clip(CircleShape).background(activeRunner.accentColor)
                  )
                }
                Column {
                  Text(
                    text = "${activeRunner.name} • ${activeBoard.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkTextDark,
                  )
                  Text(
                    text = stringResource(R.string.tagline_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = InkTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }

              Surface(
                color = SkyButtonBlue.copy(alpha = 0.2f),
                shape = CircleShape,
                border = BorderStroke(2.dp, InkOutline),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = SkyButtonShadow,
                    modifier = Modifier.size(15.dp),
                  )
                  Text(
                    text = "x${profile.hoverboardStock}",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkTextDark,
                  )
                }
              }
            }

            if (nextMission != null) {
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = "GOAL: ${nextMission.title}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SunnyOrangeShadow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "$nextMissionProgress/${nextMission.targetValue}",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkTextDark,
                  )
                }
                LinearProgressIndicator(
                  progress = {
                    (nextMissionProgress.toFloat() / nextMission.targetValue.toFloat())
                      .coerceIn(0f, 1f)
                  },
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(8.dp)
                      .clip(CircleShape)
                      .border(1.5.dp, InkOutline, CircleShape),
                  color = PlayLime,
                  trackColor = CreamWarm,
                )
              }
            }
          }
        }

        // Big Chunky Lime PLAY Button
        ArcadePushButton(
          onClick = onStartRun,
          faceColor = PlayLime,
          shadowColor = PlayLimeShadow,
          height = 62.dp,
          cornerRadius = 24.dp,
          contentColor = InkTextDark,
          modifier = Modifier.fillMaxWidth().testTag("start_run_button"),
        ) {
          Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(32.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_run),
            style = MaterialTheme.typography.headlineLarge,
            color = InkTextDark,
          )
        }

        // Row of Sunny SHOP & Sky GOALS Buttons
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          ArcadePushButton(
            onClick = onOpenGarage,
            faceColor = SunnyOrange,
            shadowColor = SunnyOrangeShadow,
            height = 52.dp,
            cornerRadius = 20.dp,
            contentColor = Color.White,
            modifier = Modifier.weight(1f).testTag("open_garage_button"),
          ) {
            Icon(
              imageVector = Icons.Default.ShoppingBag,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.action_garage),
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
            )
          }

          ArcadePushButton(
            onClick = onOpenRecords,
            faceColor = SkyButtonBlue,
            shadowColor = SkyButtonShadow,
            height = 52.dp,
            cornerRadius = 20.dp,
            contentColor = Color.White,
            modifier = Modifier.weight(1f).testTag("open_records_button"),
          ) {
            Icon(
              imageVector = Icons.Default.EmojiEvents,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.action_records),
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
            )
          }
        }
      }
    }
  }
}
