package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MissionProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.RunRecordEntity
import com.example.game.GameCatalog
import com.example.ui.theme.BoostMint
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GraffitiGold
import com.example.ui.theme.MidnightMetro
import com.example.ui.theme.RailCardSurface
import com.example.ui.theme.SignalMagenta

@Composable
fun RecordsScreen(
  profile: PlayerProfileEntity,
  missions: List<MissionProgressEntity>,
  recentRuns: List<RunRecordEntity>,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  Scaffold(
    containerColor = MidnightMetro,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 16.dp, vertical = 12.dp)
          .widthIn(max = 600.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("records_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
            tint = Color.White,
          )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "MISSIONS & RECORDS",
          style = MaterialTheme.typography.headlineLarge,
          color = Color.White,
        )
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Career Stats Summary
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = RailCardSurface),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
          ) {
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
                  tint = GraffitiGold,
                )
                Text(
                  text = "CAREER STATS",
                  style = MaterialTheme.typography.titleMedium,
                  color = GraffitiGold,
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                CareerStatBox("BEST SCORE", "${profile.highScore}", ElectricCyan)
                CareerStatBox("TOTAL METERS", "${profile.totalDistanceMeters}m", Color.White)
                CareerStatBox("DODGED", "${profile.totalDangersDodged}", BoostMint)
                CareerStatBox("MULTIPLIER", "x${profile.scoreMultiplier}", GraffitiGold)
              }
            }
          }
        }

        // Missions Section
        item {
          Text(
            text = "MULTIPLIER MISSIONS (+1x PER MISSION)",
            style = MaterialTheme.typography.labelLarge,
            color = ElectricCyan,
          )
        }

        items(GameCatalog.missions, key = { it.id }) { template ->
          val prog = missions.firstOrNull { it.missionId == template.id }
          val current = prog?.currentProgress ?: 0
          val done = prog?.completed == true
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = RailCardSurface),
            border =
              BorderStroke(
                1.dp,
                if (done) BoostMint.copy(alpha = 0.6f) else SignalMagenta.copy(alpha = 0.35f),
              ),
          ) {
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
                  color = Color.White,
                  modifier = Modifier.weight(1f),
                )
                if (done) {
                  Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Completed",
                    tint = BoostMint,
                    modifier = Modifier.size(20.dp),
                  )
                } else {
                  Text(
                    text = "+${template.coinReward} coins",
                    style = MaterialTheme.typography.labelMedium,
                    color = GraffitiGold,
                  )
                }
              }
              LinearProgressIndicator(
                progress = { (current.toFloat() / template.targetValue.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = if (done) BoostMint else ElectricCyan,
                trackColor = MidnightMetro,
              )
              Text(
                text = "$current / ${template.targetValue}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        // Recent Runs Section
        item {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "RECENT RUNS",
            style = MaterialTheme.typography.labelLarge,
            color = SignalMagenta,
          )
        }

        if (recentRuns.isEmpty()) {
          item {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              color = RailCardSurface,
              shape = MaterialTheme.shapes.medium,
            ) {
              Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.DirectionsRun,
                  contentDescription = null,
                  tint = ElectricCyan,
                  modifier = Modifier.size(32.dp),
                )
                Text(
                  text = "No runs recorded yet. Hit TAP TO RUN to set your first record!",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        } else {
          items(recentRuns, key = { it.id }) { run ->
            val runner = GameCatalog.findRunner(run.runnerId)
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = RailCardSurface),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${run.score} pts • ${runner.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                  )
                  Text(
                    text = "${run.distanceMeters}m • ${run.dangersDodged} dodged • ${run.crashReason}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Text(
                  text = "+${run.coinsCollected}",
                  style = MaterialTheme.typography.labelLarge,
                  color = GraffitiGold,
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
private fun CareerStatBox(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(text = value, style = MaterialTheme.typography.titleLarge, color = color)
  }
}
