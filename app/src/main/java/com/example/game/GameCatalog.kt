package com.example.game

import androidx.compose.ui.graphics.Color

enum class PowerUpType(
  val title: String,
  val shortTag: String,
  val description: String,
  val baseDurationSec: Float,
  val perLevelSec: Float,
  val accentColor: Color,
) {
  MAGNET(
    title = "Coin Magnet",
    shortTag = "MAG",
    description = "Pulls nearby coins across all 3 rails straight to your runner.",
    baseDurationSec = 8.0f,
    perLevelSec = 1.5f,
    accentColor = Color(0xFFFF2A85),
  ),
  MULTIPLIER_2X(
    title = "2x Multiplier",
    shortTag = "2X",
    description = "Doubles your active score multiplier for mega high-score runs.",
    baseDurationSec = 9.0f,
    perLevelSec = 1.8f,
    accentColor = Color(0xFF00E5FF),
  ),
  JETPACK(
    title = "Turbo Jetpack",
    shortTag = "JET",
    description = "Blast above all track dangers to surf an elevated coin stream.",
    baseDurationSec = 5.5f,
    perLevelSec = 1.0f,
    accentColor = Color(0xFFFF9800),
  ),
  SUPER_SNEAKERS(
    title = "Super Sneakers",
    shortTag = "JUMP",
    description = "Boosts jump height to clear barriers and vault onto train roofs.",
    baseDurationSec = 9.0f,
    perLevelSec = 1.5f,
    accentColor = Color(0xFF2EE59D),
  );

  fun durationForLevel(level: Int): Float {
    val clamped = level.coerceIn(1, MAX_UPGRADE_LEVEL)
    return baseDurationSec + (clamped - 1) * perLevelSec
  }

  companion object {
    const val MAX_UPGRADE_LEVEL = 5

    fun upgradeCost(currentLevel: Int): Int? =
      when (currentLevel) {
        1 -> 150
        2 -> 350
        3 -> 700
        4 -> 1200
        else -> null
      }
  }
}

data class RunnerSkin(
  val id: String,
  val name: String,
  val subtitle: String,
  val cost: Int,
  val jacketColor: Color,
  val accentColor: Color,
  val helmetColor: Color,
)

data class HoverboardSkin(
  val id: String,
  val name: String,
  val subtitle: String,
  val cost: Int,
  val deckColor: Color,
  val glowColor: Color,
  val trimColor: Color,
)

data class MissionTemplate(
  val id: String,
  val title: String,
  val targetValue: Int,
  val coinReward: Int,
  val metric: MissionMetric,
)

enum class MissionMetric {
  DISTANCE_SINGLE_RUN,
  COINS_SINGLE_RUN,
  DANGERS_DODGED_TOTAL,
  JUMPS_TOTAL,
  SLIDES_TOTAL,
  POWERUPS_COLLECTED_TOTAL,
}

object GameCatalog {
  const val HOVERBOARD_CHARGE_COST = 75
  const val HOVERBOARD_DURATION_SEC = 10.0f

  val runners =
    listOf(
      RunnerSkin(
        id = "dash",
        name = "Dash",
        subtitle = "Street sprinter in electric cyan",
        cost = 0,
        jacketColor = Color(0xFF00E5FF),
        accentColor = Color(0xFFFFD400),
        helmetColor = Color(0xFF1A2547),
      ),
      RunnerSkin(
        id = "nova",
        name = "Nova",
        subtitle = "Neon graffiti artist with magenta trail",
        cost = 250,
        jacketColor = Color(0xFFFF2A85),
        accentColor = Color(0xFF00E5FF),
        helmetColor = Color(0xFF2B1344),
      ),
      RunnerSkin(
        id = "blaze",
        name = "Blaze",
        subtitle = "Solar-gold metro daredevil",
        cost = 600,
        jacketColor = Color(0xFFFFA800),
        accentColor = Color(0xFFFF3B5C),
        helmetColor = Color(0xFF331B0E),
      ),
      RunnerSkin(
        id = "volt",
        name = "Volt",
        subtitle = "Cyber-mint rail runner",
        cost = 1100,
        jacketColor = Color(0xFF2EE59D),
        accentColor = Color(0xFF8C52FF),
        helmetColor = Color(0xFF102A24),
      ),
    )

  val hoverboards =
    listOf(
      HoverboardSkin(
        id = "classic",
        name = "Metro Classic",
        subtitle = "Balanced cyan rail surfer",
        cost = 0,
        deckColor = Color(0xFF1E325C),
        glowColor = Color(0xFF00E5FF),
        trimColor = Color(0xFFFFD400),
      ),
      HoverboardSkin(
        id = "viper",
        name = "Neon Viper",
        subtitle = "High-voltage magenta plasma edge",
        cost = 300,
        deckColor = Color(0xFF35133B),
        glowColor = Color(0xFFFF2A85),
        trimColor = Color(0xFF00E5FF),
      ),
      HoverboardSkin(
        id = "rocket",
        name = "Gold Rocket",
        subtitle = "Turbo-plated downtown cruiser",
        cost = 750,
        deckColor = Color(0xFF422C08),
        glowColor = Color(0xFFFFD400),
        trimColor = Color(0xFFFF5252),
      ),
      HoverboardSkin(
        id = "cyber",
        name = "Cyber Wave",
        subtitle = "Ultraviolet pulse surfboard",
        cost = 1250,
        deckColor = Color(0xFF181945),
        glowColor = Color(0xFF8C52FF),
        trimColor = Color(0xFF2EE59D),
      ),
    )

  val missions =
    listOf(
      MissionTemplate(
        id = "m_dodge_30",
        title = "Dodge 30 track dangers",
        targetValue = 30,
        coinReward = 120,
        metric = MissionMetric.DANGERS_DODGED_TOTAL,
      ),
      MissionTemplate(
        id = "m_jump_20",
        title = "Leap over 20 barriers",
        targetValue = 20,
        coinReward = 100,
        metric = MissionMetric.JUMPS_TOTAL,
      ),
      MissionTemplate(
        id = "m_slide_15",
        title = "Slide under 15 overhead gates",
        targetValue = 15,
        coinReward = 120,
        metric = MissionMetric.SLIDES_TOTAL,
      ),
      MissionTemplate(
        id = "m_coins_40",
        title = "Collect 40 coins in a single run",
        targetValue = 40,
        coinReward = 150,
        metric = MissionMetric.COINS_SINGLE_RUN,
      ),
      MissionTemplate(
        id = "m_dist_500",
        title = "Surf 500m in a single run",
        targetValue = 500,
        coinReward = 180,
        metric = MissionMetric.DISTANCE_SINGLE_RUN,
      ),
      MissionTemplate(
        id = "m_power_8",
        title = "Grab 8 power-ups across runs",
        targetValue = 8,
        coinReward = 160,
        metric = MissionMetric.POWERUPS_COLLECTED_TOTAL,
      ),
    )

  fun findRunner(id: String): RunnerSkin = runners.firstOrNull { it.id == id } ?: runners.first()

  fun findBoard(id: String): HoverboardSkin =
    hoverboards.firstOrNull { it.id == id } ?: hoverboards.first()
}
