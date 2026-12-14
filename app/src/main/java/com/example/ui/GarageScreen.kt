package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlayerProfileEntity
import com.example.game.GameCatalog
import com.example.game.PowerUpType
import com.example.ui.theme.BoostMint
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GraffitiGold
import com.example.ui.theme.MidnightMetro
import com.example.ui.theme.RailCardSurface

@Composable
fun GarageScreen(
  profile: PlayerProfileEntity,
  unlockedIds: Set<String>,
  shopMessage: String?,
  onClearMessage: () -> Unit,
  onSelectOrBuyRunner: (String) -> Unit,
  onSelectOrBuyBoard: (String) -> Unit,
  onBuyHoverboardCharge: () -> Unit,
  onUpgradePowerUp: (PowerUpType) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  var selectedTab by remember { mutableIntStateOf(0) }
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(shopMessage) {
    if (shopMessage != null) {
      snackbarHostState.showSnackbar(shopMessage)
      onClearMessage()
    }
  }

  Scaffold(
    containerColor = MidnightMetro,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(snackbarHostState) },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 16.dp, vertical = 12.dp)
          .widthIn(max = 600.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("garage_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
              tint = Color.White,
            )
          }
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_garage),
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
          )
        }

        StatPill(
          icon = Icons.Default.MonetizationOn,
          iconTint = GraffitiGold,
          text = "${profile.totalCoins}",
          testTag = "garage_coins_pill",
        )
      }

      // Hoverboard Refill Banner
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = RailCardSurface),
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = Icons.Default.Shield,
              contentDescription = null,
              tint = ElectricCyan,
              modifier = Modifier.size(28.dp),
            )
            Column {
              Text(
                text = "Hoverboard Shields (Owned: ${profile.hoverboardStock})",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
              )
              Text(
                text = "Double-tap mid-run to absorb a crash",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = onBuyHoverboardCharge,
            modifier = Modifier.height(48.dp).testTag("buy_hoverboard_button"),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = ElectricCyan,
                contentColor = MidnightMetro,
              ),
          ) {
            Text("+1 (${GameCatalog.HOVERBOARD_CHARGE_COST})")
          }
        }
      }

      // Section Tabs
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf("Runners", "Hoverboards", "Power-Ups").forEachIndexed { idx, title ->
          FilterChip(
            selected = selectedTab == idx,
            onClick = { selectedTab = idx },
            label = { Text(title) },
            modifier = Modifier.weight(1f).testTag("garage_tab_$idx"),
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = ElectricCyan,
                selectedLabelColor = MidnightMetro,
                containerColor = RailCardSurface,
                labelColor = Color.White,
              ),
          )
        }
      }

      // List Content
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        when (selectedTab) {
          0 -> {
            items(GameCatalog.runners, key = { it.id }) { runner ->
              val isUnlocked = unlockedIds.contains(runner.id) || runner.cost == 0
              val isSelected = profile.selectedRunnerId == runner.id
              ShopItemCard(
                title = runner.name,
                subtitle = runner.subtitle,
                swatchColor = runner.jacketColor,
                accentColor = runner.accentColor,
                isUnlocked = isUnlocked,
                isSelected = isSelected,
                cost = runner.cost,
                canAfford = profile.totalCoins >= runner.cost,
                buttonTag = "runner_action_${runner.id}",
                onAction = { onSelectOrBuyRunner(runner.id) },
              )
            }
          }
          1 -> {
            items(GameCatalog.hoverboards, key = { it.id }) { board ->
              val isUnlocked = unlockedIds.contains(board.id) || board.cost == 0
              val isSelected = profile.selectedBoardId == board.id
              ShopItemCard(
                title = board.name,
                subtitle = board.subtitle,
                swatchColor = board.glowColor,
                accentColor = board.trimColor,
                isUnlocked = isUnlocked,
                isSelected = isSelected,
                cost = board.cost,
                canAfford = profile.totalCoins >= board.cost,
                buttonTag = "board_action_${board.id}",
                onAction = { onSelectOrBuyBoard(board.id) },
              )
            }
          }
          else -> {
            items(PowerUpType.entries, key = { it.name }) { type ->
              val level =
                when (type) {
                  PowerUpType.MAGNET -> profile.magnetLevel
                  PowerUpType.MULTIPLIER_2X -> profile.multiplierLevel
                  PowerUpType.JETPACK -> profile.jetpackLevel
                  PowerUpType.SUPER_SNEAKERS -> profile.sneakersLevel
                }
              val nextCost = PowerUpType.upgradeCost(level)
              Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RailCardSurface),
                border = BorderStroke(1.dp, type.accentColor.copy(alpha = 0.4f)),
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
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = "${type.title} • Lv $level/${PowerUpType.MAX_UPGRADE_LEVEL}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                      )
                      Text(
                        text = type.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                      Text(
                        text = "Duration: ${type.durationForLevel(level)}s",
                        style = MaterialTheme.typography.labelMedium,
                        color = type.accentColor,
                      )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                      onClick = { onUpgradePowerUp(type) },
                      enabled = nextCost != null && profile.totalCoins >= nextCost,
                      modifier = Modifier.height(48.dp).testTag("upgrade_${type.name}"),
                      colors =
                        ButtonDefaults.buttonColors(
                          containerColor = type.accentColor,
                          contentColor = MidnightMetro,
                        ),
                    ) {
                      Icon(
                        imageVector = Icons.Default.Upgrade,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                      )
                      Spacer(modifier = Modifier.width(4.dp))
                      Text(
                        text =
                          if (nextCost != null) "$nextCost"
                          else stringResource(R.string.action_maxed),
                        style = MaterialTheme.typography.labelLarge,
                      )
                    }
                  }

                  LinearProgressIndicator(
                    progress = { level.toFloat() / PowerUpType.MAX_UPGRADE_LEVEL.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = type.accentColor,
                    trackColor = MidnightMetro,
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
private fun ShopItemCard(
  title: String,
  subtitle: String,
  swatchColor: Color,
  accentColor: Color,
  isUnlocked: Boolean,
  isSelected: Boolean,
  cost: Int,
  canAfford: Boolean,
  buttonTag: String,
  onAction: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = RailCardSurface),
    border =
      BorderStroke(
        width = if (isSelected) 2.dp else 1.dp,
        color = if (isSelected) BoostMint else swatchColor.copy(alpha = 0.4f),
      ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier = Modifier.size(46.dp).clip(CircleShape).background(swatchColor),
          contentAlignment = Alignment.Center,
        ) {
          Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(accentColor))
        }
        Column {
          Text(text = title, style = MaterialTheme.typography.titleMedium, color = Color.White)
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.width(8.dp))

      if (isSelected) {
        Surface(
          color = BoostMint.copy(alpha = 0.16f),
          shape = CircleShape,
          border = BorderStroke(1.dp, BoostMint),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = BoostMint,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = stringResource(R.string.action_equipped),
              style = MaterialTheme.typography.labelLarge,
              color = BoostMint,
            )
          }
        }
      } else if (isUnlocked) {
        Button(
          onClick = onAction,
          modifier = Modifier.height(48.dp).testTag(buttonTag),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = ElectricCyan,
              contentColor = MidnightMetro,
            ),
        ) {
          Text(
            text = stringResource(R.string.action_equip),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      } else {
        Button(
          onClick = onAction,
          enabled = canAfford,
          modifier = Modifier.height(48.dp).testTag(buttonTag),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = GraffitiGold,
              contentColor = MidnightMetro,
            ),
        ) {
          Icon(
            imageVector = Icons.Default.MonetizationOn,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = "$cost", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}
