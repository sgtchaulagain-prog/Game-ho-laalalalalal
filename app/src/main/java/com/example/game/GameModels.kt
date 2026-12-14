package com.example.game

enum class GamePhase {
  READY,
  RUNNING,
  PAUSED,
  CRASHED,
}

enum class ObstacleType(val label: String, val lengthZ: Float, val height: Float) {
  LOW_BARRIER("Low Barrier", lengthZ = 1.6f, height = 0.85f),
  OVERHEAD_SIGN("Overhead Sign", lengthZ = 1.5f, height = 2.15f),
  LASER_GATE("Laser Gate", lengthZ = 1.4f, height = 2.15f),
  PARKED_TRAIN("Parked Train", lengthZ = 15.5f, height = 1.45f),
  RAMP_TRAIN("Ramp Train", lengthZ = 17.5f, height = 1.45f),
  EXPRESS_TRAIN("Express Train", lengthZ = 18.0f, height = 1.55f),
}

data class ObstacleEntity(
  val id: Int,
  val type: ObstacleType,
  val lane: Int, // -1, 0, 1
  var z: Float, // Front edge distance from player (0 = player, positive = ahead)
  val speedExtra: Float = 0f, // > 0 for oncoming Express Trains
  var dodgedCounted: Boolean = false,
  var hitIgnored: Boolean = false,
)

data class CoinEntity(
  val id: Int,
  var laneFloat: Float,
  var z: Float,
  var y: Float,
  var collected: Boolean = false,
)

data class PowerUpEntity(
  val id: Int,
  val type: PowerUpType,
  val lane: Int,
  var z: Float,
  var y: Float = 0.55f,
  var collected: Boolean = false,
)

data class ParticleEntity(
  var xNorm: Float, // -2f .. 2f in lane space
  var y: Float,
  var z: Float,
  var vx: Float,
  var vy: Float,
  var life: Float,
  val maxLife: Float,
  val colorHex: Long,
  val sizeDp: Float,
)

data class GameHudState(
  val phase: GamePhase = GamePhase.READY,
  val score: Long = 0L,
  val distanceMeters: Int = 0,
  val coinsCollected: Int = 0,
  val dangersDodged: Int = 0,
  val activeMultiplier: Int = 1,
  val speedKmh: Int = 45,
  val magnetRemainingFrac: Float = 0f,
  val multiplier2xRemainingFrac: Float = 0f,
  val jetpackRemainingFrac: Float = 0f,
  val sneakersRemainingFrac: Float = 0f,
  val hoverboardRemainingFrac: Float = 0f,
  val hoverboardStock: Int = 0,
  val wardenChaseSec: Float = 0f,
  val warningExpressLanes: Set<Int> = emptySet(),
  val crashReason: String = "",
  val bannerEventText: String? = null,
)

enum class GameSoundEvent {
  COIN,
  JUMP,
  SLIDE,
  LANE_SWITCH,
  POWERUP,
  HOVERBOARD_ON,
  SHIELD_BLAST,
  STUMBLE,
  CRASH,
}
