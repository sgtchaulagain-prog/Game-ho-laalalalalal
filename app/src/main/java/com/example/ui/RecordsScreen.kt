package com.example.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MissionProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.RunRecordEntity
import com.example.game.GameCatalog
import com.example.ui.theme.CobaltPanel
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
import com.example.ui.theme.SkyHorizonCyan
import com.example.ui.theme.SkyTopBlue
import com.example.ui.theme.SunnyOrangeShadow

@Composable
fun RecordsScreen(
  profile: PlayerProfileEntity,
  missions: List<MissionProgressEntity>,
  recentRuns: List<RunRecordEntity>,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(Brush.verticalGradient(listOf(SkyTopBlue, SkyHorizonCyan, CobaltPanel)))
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .padding(innerPadding)
            .padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 12.dp)
            .widthIn(max = 600.dp)
            .align(Alignment.Center),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onBack,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .border(2.5.dp, InkOutline, CircleShape)
                .clip(CircleShape)
                .testTag("records_back_button"),
            colors =
              IconButtonDefaults.iconButtonColors(
                containerColor = CreamCard,
                contentColor = InkTextDark,
              ),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "GOALS & TROPHIES",
            style = MaterialTheme.typography.displayMedium,
            color = Color.White,
          )
        }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Trophy Stats Card
          item {
            CartoonPanel(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = CoinGoldShadow,
                  )
                  Text(
                    text = "TROPHY CABINET",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkTextDark,
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  CareerStatBox("BEST SCORE", "${profile.highScore}", SkyButtonShadow)
                  CareerStatBox("METERS", "${profile.totalDistanceMeters}m", InkTextDark)
                  CareerStatBox("DODGED", "${profile.totalDangersDodged}", PlayLimeShadow)
                  CareerStatBox("STAR MULT", "x${profile.scoreMultiplier}", SunnyOrangeShadow)
                }
              }
            }
          }

          item {
            StickerBadge(
              text = "GOALS (+1x SCORE PER GOAL!)",
              backgroundColor = CoinGold,
              textColor = InkTextDark,
              tiltDegrees = -1f,
            )
          }

          items(GameCatalog.missions, key = { it.id }) { template ->
            val prog = missions.firstOrNull { it.missionId == template.id }
            val current = prog?.currentProgress ?: 0
            val done = prog?.completed == true
            CartoonPanel(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = template.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkTextDark,
                    modifier = Modifier.weight(1f),
                  )
                  if (done) {
                    Icon(
                      imageVector = Icons.Default.CheckCircle,
                      contentDescription = "Completed",
                      tint = PlayLimeShadow,
                      modifier = Modifier.size(22.dp),
                    )
                  } else {
                    Text(
                      text = "+${template.coinReward} coins",
                      style = MaterialTheme.typography.labelLarge,
                      color = SunnyOrangeShadow,
                    )
                  }
                }
                LinearProgressIndicator(
                  progress = { (current.toFloat() / template.targetValue.toFloat()).coerceIn(0f, 1f) },
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(8.dp)
                      .clip(CircleShape)
                      .border(1.5.dp, InkOutline, CircleShape),
                  color = if (done) PlayLime else SkyButtonBlue,
                  trackColor = CreamWarm,
                )
                Text(
                  text = "$current / ${template.targetValue}",
                  style = MaterialTheme.typography.labelMedium,
                  color = InkTextMuted,
                )
              }
            }
          }

          item {
            Spacer(modifier = Modifier.height(4.dp))
            StickerBadge(
              text = "RECENT RUNS",
              backgroundColor = CreamCard,
              textColor = InkTextDark,
              tiltDegrees = 1f,
            )
          }

          if (recentRuns.isEmpty()) {
            item {
              CartoonPanel(modifier = Modifier.fillMaxWidth()) {
                Column(
                  modifier = Modifier.padding(24.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.DirectionsRun,
                    contentDescription = null,
                    tint = SkyButtonShadow,
                    modifier = Modifier.size(34.dp),
                  )
                  Text(
                    text = "No runs yet! Tap PLAY to dash down the tracks!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkTextMuted,
                  )
                }
              }
            }
          } else {
            items(recentRuns, key = { it.id }) { run ->
              val runner = GameCatalog.findRunner(run.runnerId)
              CartoonPanel(modifier = Modifier.fillMaxWidth()) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "${run.score} pts • ${runner.name}",
                      style = MaterialTheme.typography.titleMedium,
                      color = InkTextDark,
                    )
                    Text(
                      text = "${run.distanceMeters}m • ${run.dangersDodged} dodged • ${run.crashReason}",
                      style = MaterialTheme.typography.bodyMedium,
                      color = InkTextMuted,
                    )
                  }
                  Text(
                    text = "+${run.coinsCollected}",
                    style = MaterialTheme.typography.labelLarge,
                    color = CoinGoldShadow,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CareerStatBox(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = InkTextMuted,
    )
    Text(text = value, style = MaterialTheme.typography.titleLarge, color = color)
  }
}
