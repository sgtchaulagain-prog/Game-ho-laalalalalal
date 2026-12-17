package com.example.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlayerProfileEntity
import com.example.game.GameCatalog
import com.example.game.PowerUpType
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
import com.example.ui.theme.SunnyOrange
import com.example.ui.theme.SunnyOrangeShadow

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
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(snackbarHostState) },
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
        // Top Bar
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onBack,
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .border(2.5.dp, InkOutline, CircleShape)
                  .clip(CircleShape)
                  .testTag("garage_back_button"),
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
              text = stringResource(R.string.action_garage),
              style = MaterialTheme.typography.displayMedium,
              color = Color.White,
            )
          }

          StatPill(
            icon = Icons.Default.MonetizationOn,
            iconTint = CoinGoldShadow,
            text = "${profile.totalCoins}",
            testTag = "garage_coins_pill",
          )
        }

        // Hoverboard Refill Banner
        CartoonPanel(modifier = Modifier.fillMaxWidth()) {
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
              Box(
                modifier =
                  Modifier.size(44.dp)
                    .clip(CircleShape)
                    .background(SkyButtonBlue)
                    .border(2.dp, InkOutline, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Default.Shield,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(24.dp),
                )
              }
              Column {
                Text(
                  text = "Shield Boards (Owned: ${profile.hoverboardStock})",
                  style = MaterialTheme.typography.titleMedium,
                  color = InkTextDark,
                )
                Text(
                  text = "Double-tap mid-run to survive a crash!",
                  style = MaterialTheme.typography.bodyMedium,
                  color = InkTextMuted,
                )
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            ArcadePushButton(
              onClick = onBuyHoverboardCharge,
              faceColor = CoinGold,
              shadowColor = CoinGoldShadow,
              height = 46.dp,
              contentColor = InkTextDark,
              modifier = Modifier.width(104.dp).testTag("buy_hoverboard_button"),
            ) {
              Text(
                text = "+1 (${GameCatalog.HOVERBOARD_CHARGE_COST})",
                style = MaterialTheme.typography.labelLarge,
                color = InkTextDark,
              )
            }
          }
        }

        // Chunky Section Tabs
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf("Runners", "Boards", "Boosts").forEachIndexed { idx, title ->
            val selected = selectedTab == idx
            ArcadePushButton(
              onClick = { selectedTab = idx },
              faceColor = if (selected) SunnyOrange else CreamCard,
              shadowColor = if (selected) SunnyOrangeShadow else Color(0xFFCBC1A8),
              height = 44.dp,
              cornerRadius = 16.dp,
              contentColor = if (selected) Color.White else InkTextDark,
              modifier = Modifier.weight(1f).testTag("garage_tab_$idx"),
            ) {
              Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else InkTextDark,
              )
            }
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
                CartoonPanel(modifier = Modifier.fillMaxWidth()) {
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
                          color = InkTextDark,
                        )
                        Text(
                          text = type.description,
                          style = MaterialTheme.typography.bodyMedium,
                          color = InkTextMuted,
                        )
                        Text(
                          text = "Lasts ${type.durationForLevel(level)}s",
                          style = MaterialTheme.typography.labelMedium,
                          color = SkyButtonShadow,
                        )
                      }
                      Spacer(modifier = Modifier.width(8.dp))
                      ArcadePushButton(
                        onClick = { onUpgradePowerUp(type) },
                        enabled = nextCost != null && profile.totalCoins >= nextCost,
                        faceColor = PlayLime,
                        shadowColor = PlayLimeShadow,
                        height = 46.dp,
                        contentColor = InkTextDark,
                        modifier = Modifier.width(108.dp).testTag("upgrade_${type.name}"),
                      ) {
                        Icon(
                          imageVector = Icons.Default.Upgrade,
                          contentDescription = null,
                          modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                          text =
                            if (nextCost != null) "$nextCost"
                            else stringResource(R.string.action_maxed),
                          style = MaterialTheme.typography.labelLarge,
                          color = InkTextDark,
                        )
                      }
                    }

                    LinearProgressIndicator(
                      progress = { level.toFloat() / PowerUpType.MAX_UPGRADE_LEVEL.toFloat() },
                      modifier =
                        Modifier.fillMaxWidth()
                          .height(8.dp)
                          .clip(CircleShape)
                          .border(1.5.dp, InkOutline, CircleShape),
                      color = type.accentColor,
                      trackColor = CreamWarm,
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
  CartoonPanel(modifier = Modifier.fillMaxWidth()) {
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
          modifier =
            Modifier.size(48.dp)
              .clip(CircleShape)
              .background(swatchColor)
              .border(2.5.dp, InkOutline, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.size(18.dp)
                .clip(CircleShape)
                .background(accentColor)
                .border(1.5.dp, InkOutline, CircleShape)
          )
        }
        Column {
          Text(text = title, style = MaterialTheme.typography.titleMedium, color = InkTextDark)
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = InkTextMuted,
          )
        }
      }

      Spacer(modifier = Modifier.width(8.dp))

      if (isSelected) {
        Surface(
          color = PlayLime.copy(alpha = 0.25f),
          shape = CircleShape,
          border = BorderStroke(2.dp, InkOutline),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = PlayLimeShadow,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.action_equipped),
              style = MaterialTheme.typography.labelLarge,
              color = InkTextDark,
            )
          }
        }
      } else if (isUnlocked) {
        ArcadePushButton(
          onClick = onAction,
          faceColor = SkyButtonBlue,
          shadowColor = SkyButtonShadow,
          height = 46.dp,
          contentColor = Color.White,
          modifier = Modifier.width(114.dp).testTag(buttonTag),
        ) {
          Text(
            text = stringResource(R.string.action_equip),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
          )
        }
      } else {
        ArcadePushButton(
          onClick = onAction,
          enabled = canAfford,
          faceColor = CoinGold,
          shadowColor = CoinGoldShadow,
          height = 46.dp,
          contentColor = InkTextDark,
          modifier = Modifier.width(114.dp).testTag(buttonTag),
        ) {
          Icon(
            imageVector = Icons.Default.MonetizationOn,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = "$cost", style = MaterialTheme.typography.labelLarge, color = InkTextDark)
        }
      }
    }
  }
}
