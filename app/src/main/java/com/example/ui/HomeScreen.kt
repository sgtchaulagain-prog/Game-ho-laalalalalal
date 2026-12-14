package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MissionProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.game.GameCatalog
import com.example.ui.theme.BoostMint
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GraffitiGold
import com.example.ui.theme.MidnightMetro
import com.example.ui.theme.RailCardSurface
import com.example.ui.theme.SignalMagenta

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

  Box(modifier = Modifier.fillMaxSize().background(MidnightMetro)) {
    Image(
      painter = painterResource(id = R.drawable.img_metro_hero_1797248520647),
      contentDescription = stringResource(R.string.cd_hero_backdrop),
      modifier = Modifier.fillMaxSize(),
      contentScale = ContentScale.Crop,
      alpha = 0.55f,
    )

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  MidnightMetro.copy(alpha = 0.88f),
                  MidnightMetro.copy(alpha = 0.38f),
                  MidnightMetro.copy(alpha = 0.94f),
                )
            )
          )
    )

    Column(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 20.dp, vertical = 16.dp)
          .widthIn(max = 560.dp)
          .align(Alignment.Center),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top Stats & Toggles Bar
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
            iconTint = GraffitiGold,
            text = "${profile.totalCoins}",
            testTag = "home_coins_pill",
          )
          StatPill(
            icon = Icons.Default.Bolt,
            iconTint = ElectricCyan,
            text = "x${profile.scoreMultiplier}",
            testTag = "home_multiplier_pill",
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onToggleSound,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("sound_toggle_button"),
            colors =
              IconButtonDefaults.iconButtonColors(
                containerColor = RailCardSurface.copy(alpha = 0.85f),
                contentColor = if (profile.soundEnabled) ElectricCyan else Color.Gray,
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
            modifier = Modifier.minimumInteractiveComponentSize().testTag("haptics_toggle_button"),
            colors =
              IconButtonDefaults.iconButtonColors(
                containerColor = RailCardSurface.copy(alpha = 0.85f),
                contentColor = if (profile.hapticsEnabled) BoostMint else Color.Gray,
              ),
          ) {
            Icon(
              imageVector = Icons.Default.Vibration,
              contentDescription = stringResource(R.string.cd_haptics_toggle),
            )
          }
        }
      }

      // Hero Title + Loadout Card
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Surface(
          color = SignalMagenta.copy(alpha = 0.2f),
          shape = CircleShape,
          border = BorderStroke(1.dp, SignalMagenta.copy(alpha = 0.65f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Default.EmojiEvents,
              contentDescription = null,
              tint = GraffitiGold,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "BEST SCORE: ${profile.highScore}",
              style = MaterialTheme.typography.labelLarge,
              color = GraffitiGold,
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = "METRO\nDASH",
          style = MaterialTheme.typography.displayLarge,
          color = Color.White,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = stringResource(R.string.tagline_subtitle),
          style = MaterialTheme.typography.labelMedium,
          color = ElectricCyan,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Active Loadout Card
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = RailCardSurface.copy(alpha = 0.90f)),
          border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                    Modifier.size(38.dp)
                      .clip(CircleShape)
                      .background(activeRunner.jacketColor),
                  contentAlignment = Alignment.Center,
                ) {
                  Box(
                    modifier =
                      Modifier.size(14.dp).clip(CircleShape).background(activeRunner.accentColor)
                  )
                }
                Column {
                  Text(
                    text = activeRunner.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                  )
                  Text(
                    text = "Board: ${activeBoard.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Surface(
                color = ElectricCyan.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "x${profile.hoverboardStock}",
                    style = MaterialTheme.typography.labelLarge,
                    color = ElectricCyan,
                  )
                }
              }
            }

            if (nextMission != null) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = "MISSION: ${nextMission.title}",
                    style = MaterialTheme.typography.labelMedium,
                    color = GraffitiGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "$nextMissionProgress/${nextMission.targetValue}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                  )
                }
                LinearProgressIndicator(
                  progress = {
                    (nextMissionProgress.toFloat() / nextMission.targetValue.toFloat())
                      .coerceIn(0f, 1f)
                  },
                  modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                  color = BoostMint,
                  trackColor = MidnightMetro,
                )
              }
            }
          }
        }
      }

      // Bottom Action Controls
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Button(
          onClick = onStartRun,
          modifier = Modifier.fillMaxWidth().height(62.dp).testTag("start_run_button"),
          shape = MaterialTheme.shapes.large,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = ElectricCyan,
              contentColor = MidnightMetro,
            ),
        ) {
          Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.action_run),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = onOpenGarage,
            modifier = Modifier.weight(1f).height(52.dp).testTag("open_garage_button"),
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.5.dp, GraffitiGold.copy(alpha = 0.7f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = GraffitiGold),
          ) {
            Icon(
              imageVector = Icons.Default.ShoppingBag,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.action_garage),
              style = MaterialTheme.typography.labelLarge,
            )
          }

          OutlinedButton(
            onClick = onOpenRecords,
            modifier = Modifier.weight(1f).height(52.dp).testTag("open_records_button"),
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.5.dp, SignalMagenta.copy(alpha = 0.7f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
          ) {
            Icon(
              imageVector = Icons.Default.Leaderboard,
              contentDescription = null,
              tint = SignalMagenta,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.action_records),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}

@Composable
fun StatPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  iconTint: Color,
  text: String,
  testTag: String,
) {
  Surface(
    modifier = Modifier.testTag(testTag),
    color = RailCardSurface.copy(alpha = 0.88f),
    shape = CircleShape,
    border = BorderStroke(1.dp, iconTint.copy(alpha = 0.4f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = Color.White,
      )
    }
  }
}
