package com.example.game

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class GameEngine(
  private val random: Random = Random.Default,
  private val onSound: (GameSoundEvent) -> Unit = {},
) {
  companion object {
    const val HORIZON_Z = 108f
    const val DESPAWN_Z = -18f
    const val BASE_SPEED = 27f
    const val MAX_SPEED = 56f
    const val GRAVITY = 27f
    const val NORMAL_JUMP_VELOCITY = 10.1f
    const val SUPER_JUMP_VELOCITY = 12.6f
    const val SLIDE_DURATION = 0.62f
    const val WARDEN_DANGER_DURATION = 6.0f
  }

  var phase: GamePhase = GamePhase.READY
    private set

  // Player state
  var targetLane: Int = 0
    private set
  var previousLane: Int = 0
    private set
  var playerLaneFloat: Float = 0f
    private set
  var playerY: Float = 0f
    private set
  var playerVy: Float = 0f
    private set
  var leanAngle: Float = 0f
    private set
  var slideTimer: Float = 0f
    private set
  var runAnimTime: Float = 0f
    private set
  var invulnerableTimer: Float = 0f
    private set
  var screenShakeTimer: Float = 0f
    private set
  var wardenChaseTimer: Float = 0f
    private set

  // Speed & scoring
  var worldSpeed: Float = BASE_SPEED
    private set
  var distanceMetersFloat: Float = 0f
    private set
  var scoreFloat: Float = 0f
    private set
  var coinsCollected: Int = 0
    private set
  var dangersDodged: Int = 0
    private set
  var jumpsPerformed: Int = 0
    private set
  var slidesPerformed: Int = 0
    private set
  var powerUpsCollected: Int = 0
    private set
  var hoverboardsConsumed: Int = 0
    private set
  var baseMultiplier: Int = 1
    private set

  // Active power-ups
  var magnetTimer: Float = 0f
    private set
  var magnetMaxDuration: Float = 8f
    private set
  var multiplier2xTimer: Float = 0f
    private set
  var multiplier2xMaxDuration: Float = 9f
    private set
  var jetpackTimer: Float = 0f
    private set
  var jetpackMaxDuration: Float = 5.5f
    private set
  var sneakersTimer: Float = 0f
    private set
  var sneakersMaxDuration: Float = 9f
    private set
  var hoverboardTimer: Float = 0f
    private set
  var hoverboardStock: Int = 3
    private set

  private var magnetLevel = 1
  private var multiplierLevel = 1
  private var jetpackLevel = 1
  private var sneakersLevel = 1

  var crashReason: String = ""
    private set
  private var bannerText: String? = null
  private var bannerTimer: Float = 0f

  val obstacles = mutableListOf<ObstacleEntity>()
  val coins = mutableListOf<CoinEntity>()
  val powerUps = mutableListOf<PowerUpEntity>()
  val particles = mutableListOf<ParticleEntity>()

  private var nextEntityId = 1
  private var nextWaveDistance = 32f
  private var waveCounter = 0

  val isSliding: Boolean
    get() = slideTimer > 0f

  val isOnHoverboard: Boolean
    get() = hoverboardTimer > 0f

  val isJetpackActive: Boolean
    get() = jetpackTimer > 0f

  val currentMultiplier: Int
    get() = baseMultiplier * (if (multiplier2xTimer > 0f) 2 else 1)

  fun startNewRun(
    baseMultiplier: Int,
    hoverboardStock: Int,
    magnetLevel: Int,
    multiplierLevel: Int,
    jetpackLevel: Int,
    sneakersLevel: Int,
  ) {
    this.baseMultiplier = max(1, baseMultiplier)
    this.hoverboardStock = max(0, hoverboardStock)
    this.magnetLevel = magnetLevel.coerceIn(1, PowerUpType.MAX_UPGRADE_LEVEL)
    this.multiplierLevel = multiplierLevel.coerceIn(1, PowerUpType.MAX_UPGRADE_LEVEL)
    this.jetpackLevel = jetpackLevel.coerceIn(1, PowerUpType.MAX_UPGRADE_LEVEL)
    this.sneakersLevel = sneakersLevel.coerceIn(1, PowerUpType.MAX_UPGRADE_LEVEL)

    phase = GamePhase.RUNNING
    targetLane = 0
    previousLane = 0
    playerLaneFloat = 0f
    playerY = 0f
    playerVy = 0f
    leanAngle = 0f
    slideTimer = 0f
    runAnimTime = 0f
    invulnerableTimer = 0f
    screenShakeTimer = 0f
    wardenChaseTimer = 2.2f // Warden starts visible behind at launch, then drops back!

    worldSpeed = BASE_SPEED
    distanceMetersFloat = 0f
    scoreFloat = 0f
    coinsCollected = 0
    dangersDodged = 0
    jumpsPerformed = 0
    slidesPerformed = 0
    powerUpsCollected = 0
    hoverboardsConsumed = 0

    magnetTimer = 0f
    multiplier2xTimer = 0f
    jetpackTimer = 0f
    sneakersTimer = 0f
    hoverboardTimer = 0f
    crashReason = ""
    bannerText = null
    bannerTimer = 0f

    obstacles.clear()
    coins.clear()
    powerUps.clear()
    particles.clear()
    nextEntityId = 1
    waveCounter = 0
    nextWaveDistance = 26f
    spawnInitialCoinRunway()
  }

  fun pause() {
    if (phase == GamePhase.RUNNING) {
      phase = GamePhase.PAUSED
    }
  }

  fun resume() {
    if (phase == GamePhase.PAUSED) {
      phase = GamePhase.RUNNING
    }
  }

  fun resetToReady() {
    phase = GamePhase.READY
    obstacles.clear()
    coins.clear()
    powerUps.clear()
    particles.clear()
  }

  fun moveLeft() {
    if (phase != GamePhase.RUNNING) return
    if (targetLane > -1) {
      previousLane = targetLane
      targetLane -= 1
      onSound(GameSoundEvent.LANE_SWITCH)
    }
  }

  fun moveRight() {
    if (phase != GamePhase.RUNNING) return
    if (targetLane < 1) {
      previousLane = targetLane
      targetLane += 1
      onSound(GameSoundEvent.LANE_SWITCH)
    }
  }

  fun jump() {
    if (phase != GamePhase.RUNNING || isJetpackActive) return
    val supportHeight = currentSupportHeightAtPlayer()
    if (playerY <= supportHeight + 0.14f) {
      slideTimer = 0f
      playerVy = if (sneakersTimer > 0f) SUPER_JUMP_VELOCITY else NORMAL_JUMP_VELOCITY
      jumpsPerformed += 1
      spawnDustBurst(playerLaneFloat, playerY, 0xFF00E5FF)
      onSound(GameSoundEvent.JUMP)
    }
  }

  fun slide() {
    if (phase != GamePhase.RUNNING || isJetpackActive) return
    val supportHeight = currentSupportHeightAtPlayer()
    if (playerY > supportHeight + 0.15f) {
      // Fast-fall slam in mid-air, just like Subway Surfers
      playerVy = min(playerVy, -19.5f)
      slideTimer = SLIDE_DURATION
      slidesPerformed += 1
      onSound(GameSoundEvent.SLIDE)
    } else if (slideTimer <= 0.1f) {
      slideTimer = SLIDE_DURATION
      slidesPerformed += 1
      spawnDustBurst(playerLaneFloat, playerY, 0xFFFFD400)
      onSound(GameSoundEvent.SLIDE)
    }
  }

  fun activateHoverboard(): Boolean {
    if (phase != GamePhase.RUNNING) return false
    if (hoverboardTimer > 0f || hoverboardStock <= 0) return false
    hoverboardStock -= 1
    hoverboardsConsumed += 1
    hoverboardTimer = GameCatalog.HOVERBOARD_DURATION_SEC
    showBanner("HOVERBOARD SHIELD ACTIVE!")
    spawnDustBurst(playerLaneFloat, playerY, 0xFF00E5FF, count = 14)
    onSound(GameSoundEvent.HOVERBOARD_ON)
    return true
  }

  fun step(rawDt: Float) {
    if (phase != GamePhase.RUNNING) return
    val dt = rawDt.coerceIn(0.001f, 0.05f)

    // Speed scales smoothly with distance
    val speedTarget = min(MAX_SPEED, BASE_SPEED + (distanceMetersFloat / 65f))
    worldSpeed += (speedTarget - worldSpeed) * min(1f, dt * 3f)
    val dz = worldSpeed * dt

    runAnimTime += dt * (worldSpeed / 14f)
    distanceMetersFloat += dz * 0.48f
    scoreFloat += dz * 0.48f * currentMultiplier

    // Timers
    if (slideTimer > 0f) slideTimer = max(0f, slideTimer - dt)
    if (invulnerableTimer > 0f) invulnerableTimer = max(0f, invulnerableTimer - dt)
    if (screenShakeTimer > 0f) screenShakeTimer = max(0f, screenShakeTimer - dt)
    if (wardenChaseTimer > 0f) wardenChaseTimer = max(0f, wardenChaseTimer - dt)
    if (magnetTimer > 0f) magnetTimer = max(0f, magnetTimer - dt)
    if (multiplier2xTimer > 0f) multiplier2xTimer = max(0f, multiplier2xTimer - dt)
    if (sneakersTimer > 0f) sneakersTimer = max(0f, sneakersTimer - dt)
    if (hoverboardTimer > 0f) hoverboardTimer = max(0f, hoverboardTimer - dt)
    if (bannerTimer > 0f) {
      bannerTimer = max(0f, bannerTimer - dt)
      if (bannerTimer <= 0f) bannerText = null
    }

    // Smooth lane movement & lean
    val laneDelta = targetLane.toFloat() - playerLaneFloat
    val laneStep = 12.5f * dt
    if (abs(laneDelta) <= laneStep) {
      playerLaneFloat = targetLane.toFloat()
      leanAngle += (0f - leanAngle) * min(1f, dt * 14f)
    } else {
      val dir = if (laneDelta > 0f) 1f else -1f
      playerLaneFloat += dir * laneStep
      leanAngle = dir * 18f
    }

    // Vertical physics & jetpack
    if (jetpackTimer > 0f) {
      jetpackTimer = max(0f, jetpackTimer - dt)
      val targetSkyY = 3.05f
      playerY += (targetSkyY - playerY) * min(1f, dt * 7f)
      playerVy = 0f
      slideTimer = 0f
      if (jetpackTimer <= 0f) {
        invulnerableTimer = max(invulnerableTimer, 1.4f)
      }
    } else {
      val supportHeight = currentSupportHeightAtPlayer()
      playerVy -= GRAVITY * dt
      playerY += playerVy * dt
      if (playerY <= supportHeight) {
        playerY = supportHeight
        playerVy = 0f
      }
    }

    // Move obstacles & count dodges
    for (obs in obstacles) {
      obs.z -= (worldSpeed + obs.speedExtra) * dt
      if (!obs.dodgedCounted && !obs.hitIgnored && obs.z + obs.type.lengthZ < -0.6f) {
        obs.dodgedCounted = true
        dangersDodged += 1
      }
    }
    obstacles.removeAll { it.z + it.type.lengthZ < DESPAWN_Z }

    // Move coins & magnet pull
    for (coin in coins) {
      coin.z -= dz
      if (!coin.collected && magnetTimer > 0f && coin.z in -1.2f..18f) {
        coin.laneFloat += (playerLaneFloat - coin.laneFloat) * min(1f, dt * 11f)
        coin.y += ((playerY + 0.55f) - coin.y) * min(1f, dt * 11f)
        coin.z += (0f - coin.z) * min(1f, dt * 7f)
      }
    }
    coins.removeAll { it.collected || it.z < DESPAWN_Z }

    // Move power-ups
    for (pu in powerUps) {
      pu.z -= dz
    }
    powerUps.removeAll { it.collected || it.z < DESPAWN_Z }

    // Update particles
    for (p in particles) {
      p.life -= dt
      p.xNorm += p.vx * dt
      p.y += p.vy * dt
      p.vy -= 9f * dt
    }
    particles.removeAll { it.life <= 0f }

    // Spawn upcoming waves
    nextWaveDistance -= dz
    if (nextWaveDistance <= 0f) {
      spawnNextWave()
      val spacing = max(21f, worldSpeed * 0.64f)
      nextWaveDistance = spacing + random.nextFloat() * 6f
    }

    // Collect coins & power-ups
    checkCollectibles()

    // Check danger collisions
    if (invulnerableTimer <= 0f && !isJetpackActive) {
      checkObstacleCollisions()
    }
  }

  private fun currentSupportHeightAtPlayer(): Float {
    var support = 0f
    for (obs in obstacles) {
      if (obs.hitIgnored) continue
      if (obs.type != ObstacleType.PARKED_TRAIN && obs.type != ObstacleType.RAMP_TRAIN) continue
      if (abs(playerLaneFloat - obs.lane) > 0.48f) continue

      val front = obs.z
      val back = obs.z + obs.type.lengthZ
      if (0f in (front - 0.35f)..(back + 0.25f)) {
        if (obs.type == ObstacleType.RAMP_TRAIN) {
          val rampLength = 4.6f
          val rampEnd = front + rampLength
          if (0f <= rampEnd) {
            val t = ((0f - front) / rampLength).coerceIn(0f, 1f)
            val rampY = obs.type.height * t
            if (playerY >= rampY - 0.45f) {
              support = max(support, rampY)
            }
          } else if (playerY >= obs.type.height - 0.3f) {
            support = max(support, obs.type.height)
          }
        } else {
          if (playerY >= obs.type.height - 0.25f) {
            support = max(support, obs.type.height)
          }
        }
      }
    }
    return support
  }

  private fun checkCollectibles() {
    for (coin in coins) {
      if (coin.collected) continue
      val dz = abs(coin.z)
      val dl = abs(coin.laneFloat - playerLaneFloat)
      val dy = abs(coin.y - (playerY + 0.52f))
      if (dz < 1.15f && dl < 0.56f && dy < 0.95f) {
        coin.collected = true
        coinsCollected += 1
        scoreFloat += 10f * currentMultiplier
        spawnDustBurst(coin.laneFloat, coin.y, 0xFFFFD400, count = 4)
        onSound(GameSoundEvent.COIN)
      }
    }

    for (pu in powerUps) {
      if (pu.collected) continue
      val dz = abs(pu.z)
      val dl = abs(pu.lane - playerLaneFloat)
      val dy = abs(pu.y - (playerY + 0.55f))
      if (dz < 1.35f && dl < 0.58f && dy < 1.05f) {
        pu.collected = true
        powerUpsCollected += 1
        activatePowerUp(pu.type)
      }
    }
  }

  private fun activatePowerUp(type: PowerUpType) {
    when (type) {
      PowerUpType.MAGNET -> {
        magnetMaxDuration = type.durationForLevel(magnetLevel)
        magnetTimer = magnetMaxDuration
        showBanner("COIN MAGNET!")
      }
      PowerUpType.MULTIPLIER_2X -> {
        multiplier2xMaxDuration = type.durationForLevel(multiplierLevel)
        multiplier2xTimer = multiplier2xMaxDuration
        showBanner("2X SCORE MULTIPLIER!")
      }
      PowerUpType.JETPACK -> {
        jetpackMaxDuration = type.durationForLevel(jetpackLevel)
        jetpackTimer = jetpackMaxDuration
        showBanner("TURBO JETPACK!")
        spawnSkyCoinStream()
      }
      PowerUpType.SUPER_SNEAKERS -> {
        sneakersMaxDuration = type.durationForLevel(sneakersLevel)
        sneakersTimer = sneakersMaxDuration
        showBanner("SUPER SNEAKERS!")
      }
    }
    spawnDustBurst(playerLaneFloat, playerY + 0.5f, 0xFF2EE59D, count = 10)
    onSound(GameSoundEvent.POWERUP)
  }

  private fun checkObstacleCollisions() {
    for (obs in obstacles) {
      if (obs.hitIgnored) continue
      val laneDist = abs(playerLaneFloat - obs.lane)
      if (laneDist >= 0.45f) continue

      val front = obs.z
      val back = obs.z + obs.type.lengthZ
      if (0f !in (front - 0.45f)..(back - 0.15f)) continue

      when (obs.type) {
        ObstacleType.LOW_BARRIER -> {
          if (playerY < 0.72f) {
            handleImpact(obs, isSideGraze = false, reason = "Tripped on a track barrier")
            return
          }
        }
        ObstacleType.OVERHEAD_SIGN,
        ObstacleType.LASER_GATE -> {
          if (!isSliding && playerY < 2.02f) {
            val label =
              if (obs.type == ObstacleType.LASER_GATE) "Clipped a laser gate"
              else "Hit an overhead metro sign"
            handleImpact(obs, isSideGraze = false, reason = label)
            return
          }
        }
        ObstacleType.PARKED_TRAIN -> {
          if (playerY < obs.type.height - 0.25f) {
            val isSideGraze = front < -0.75f && targetLane != previousLane
            handleImpact(obs, isSideGraze = isSideGraze, reason = "Crashed into a parked train")
            return
          }
        }
        ObstacleType.RAMP_TRAIN -> {
          val rampLength = 4.6f
          val rampEnd = front + rampLength
          if (0f <= rampEnd) {
            val t = ((0f - front) / rampLength).coerceIn(0f, 1f)
            val rampY = obs.type.height * t
            if (playerY < rampY - 0.5f) {
              val isSideGraze = front < -0.8f && targetLane != previousLane
              handleImpact(obs, isSideGraze = isSideGraze, reason = "Scraped a ramp car")
              return
            }
          } else if (playerY < obs.type.height - 0.25f) {
            val isSideGraze = front < -0.8f && targetLane != previousLane
            handleImpact(obs, isSideGraze = isSideGraze, reason = "Crashed into a train car")
            return
          }
        }
        ObstacleType.EXPRESS_TRAIN -> {
          if (playerY < obs.type.height - 0.2f) {
            val isSideGraze = front < -0.95f && targetLane != previousLane
            handleImpact(obs, isSideGraze = isSideGraze, reason = "Hit an oncoming express train")
            return
          }
        }
      }
    }
  }

  private fun handleImpact(obs: ObstacleEntity, isSideGraze: Boolean, reason: String) {
    if (isOnHoverboard) {
      // Hoverboard shield absorbs the crash and clears nearby hazards!
      hoverboardTimer = 0f
      invulnerableTimer = 1.6f
      screenShakeTimer = 0.35f
      wardenChaseTimer = 0f
      obstacles.forEach { nearby ->
        if (nearby.z in -6f..26f) {
          nearby.hitIgnored = true
        }
      }
      showBanner("SHIELD BLAST! SAFE!")
      spawnDustBurst(playerLaneFloat, playerY + 0.5f, 0xFF00E5FF, count = 20)
      onSound(GameSoundEvent.SHIELD_BLAST)
      return
    }

    if (isSideGraze && wardenChaseTimer <= 0f) {
      // Stumble and bounce back to previous lane, Warden closes in!
      targetLane = previousLane
      playerLaneFloat = previousLane.toFloat()
      invulnerableTimer = 0.75f
      screenShakeTimer = 0.22f
      wardenChaseTimer = WARDEN_DANGER_DURATION
      showBanner("CLOSE CALL! WARDEN CHASING!")
      spawnDustBurst(playerLaneFloat, playerY + 0.4f, 0xFFFF3B5C, count = 12)
      onSound(GameSoundEvent.STUMBLE)
      return
    }

    // Fatal crash
    obs.hitIgnored = true
    screenShakeTimer = 0.45f
    crashReason = if (isSideGraze) "Caught by the Metro Warden!" else reason
    phase = GamePhase.CRASHED
    spawnDustBurst(playerLaneFloat, playerY + 0.6f, 0xFFFF3B5C, count = 24)
    onSound(GameSoundEvent.CRASH)
  }

  private fun spawnInitialCoinRunway() {
    for (i in 0 until 6) {
      coins += CoinEntity(id = nextEntityId++, laneFloat = 0f, z = 14f + i * 3.0f, y = 0.45f)
    }
  }

  private fun spawnSkyCoinStream() {
    val startZ = 18f
    val chosenLane = listOf(-1, 0, 1).random(random)
    for (i in 0 until 14) {
      val laneShift = if (i % 5 == 0) listOf(-1, 0, 1).random(random) else chosenLane
      coins +=
        CoinEntity(
          id = nextEntityId++,
          laneFloat = laneShift.toFloat(),
          z = startZ + i * 3.2f,
          y = 3.15f,
        )
    }
  }

  private fun spawnNextWave() {
    waveCounter += 1
    val spawnZ = HORIZON_Z
    val lanes = listOf(-1, 0, 1).shuffled(random)
    val safeLane = lanes.first()
    val hazardLane1 = lanes[1]
    val hazardLane2 = lanes[2]

    // Guarantee at least one passable lane (safeLane has no blocking train, at most a jump/slide or coins)
    when (waveCounter % 6) {
      1 -> {
        // Low barrier + coin arc over it, plus optional parked train on another lane
        obstacles += ObstacleEntity(nextEntityId++, ObstacleType.LOW_BARRIER, hazardLane1, spawnZ)
        spawnCoinArc(hazardLane1, spawnZ - 2.5f, spawnZ + 3.5f, peakY = 1.65f, count = 5)
        if (random.nextFloat() < 0.65f) {
          obstacles +=
            ObstacleEntity(nextEntityId++, ObstacleType.PARKED_TRAIN, hazardLane2, spawnZ + 1f)
        }
        spawnCoinLine(safeLane, spawnZ, count = 4)
      }
      2 -> {
        // Overhead sign / Laser gate (slide under!) + Express train warning in another lane
        val overheadType =
          if (random.nextBoolean()) ObstacleType.OVERHEAD_SIGN else ObstacleType.LASER_GATE
        obstacles += ObstacleEntity(nextEntityId++, overheadType, hazardLane1, spawnZ)
        spawnCoinLine(hazardLane1, spawnZ - 2f, count = 4, y = 0.38f)
        if (distanceMetersFloat > 60f) {
          obstacles +=
            ObstacleEntity(
              id = nextEntityId++,
              type = ObstacleType.EXPRESS_TRAIN,
              lane = hazardLane2,
              z = spawnZ + 8f,
              speedExtra = 21f,
            )
        }
        spawnCoinLine(safeLane, spawnZ + 2f, count = 4)
      }
      3 -> {
        // Ramp train + parked train -> surf onto the train roof!
        obstacles += ObstacleEntity(nextEntityId++, ObstacleType.RAMP_TRAIN, hazardLane1, spawnZ)
        spawnCoinLine(hazardLane1, spawnZ + 5.5f, count = 5, y = 1.95f)
        if (random.nextFloat() < 0.55f) {
          obstacles +=
            ObstacleEntity(nextEntityId++, ObstacleType.LOW_BARRIER, hazardLane2, spawnZ + 2f)
        }
        spawnCoinLine(safeLane, spawnZ + 1f, count = 5)
      }
      4 -> {
        // Double danger squeeze: Express train + Overhead laser, leaving 1 clear escape lane
        obstacles +=
          ObstacleEntity(
            id = nextEntityId++,
            type = ObstacleType.EXPRESS_TRAIN,
            lane = hazardLane1,
            z = spawnZ + 10f,
            speedExtra = 23f,
          )
        obstacles += ObstacleEntity(nextEntityId++, ObstacleType.LASER_GATE, hazardLane2, spawnZ)
        spawnCoinLine(safeLane, spawnZ, count = 5)
      }
      5 -> {
        // Jumpable & slideable rhythm across lanes
        obstacles += ObstacleEntity(nextEntityId++, ObstacleType.LOW_BARRIER, safeLane, spawnZ)
        spawnCoinArc(safeLane, spawnZ - 2.2f, spawnZ + 2.8f, peakY = 1.55f, count = 5)
        obstacles +=
          ObstacleEntity(nextEntityId++, ObstacleType.OVERHEAD_SIGN, hazardLane1, spawnZ + 1f)
        obstacles +=
          ObstacleEntity(nextEntityId++, ObstacleType.PARKED_TRAIN, hazardLane2, spawnZ)
      }
      else -> {
        // Two parked trains (one with ramp!) leaving safeLane open
        obstacles += ObstacleEntity(nextEntityId++, ObstacleType.PARKED_TRAIN, hazardLane1, spawnZ)
        obstacles += ObstacleEntity(nextEntityId++, ObstacleType.RAMP_TRAIN, hazardLane2, spawnZ)
        spawnCoinLine(hazardLane2, spawnZ + 6f, count = 4, y = 1.95f)
        spawnCoinLine(safeLane, spawnZ + 2f, count = 5)
      }
    }

    // Periodic power-up spawn on the safe path
    if (waveCounter % 4 == 0) {
      val randomPower = PowerUpType.entries.random(random)
      powerUps +=
        PowerUpEntity(
          id = nextEntityId++,
          type = randomPower,
          lane = safeLane,
          z = spawnZ + 6.5f,
          y = 0.65f,
        )
    }
  }

  private fun spawnCoinLine(lane: Int, startZ: Float, count: Int, y: Float = 0.45f) {
    for (i in 0 until count) {
      coins +=
        CoinEntity(
          id = nextEntityId++,
          laneFloat = lane.toFloat(),
          z = startZ + i * 2.6f,
          y = y,
        )
    }
  }

  private fun spawnCoinArc(
    lane: Int,
    startZ: Float,
    endZ: Float,
    peakY: Float,
    count: Int,
  ) {
    for (i in 0 until count) {
      val t = if (count <= 1) 0.5f else i.toFloat() / (count - 1)
      val z = startZ + (endZ - startZ) * t
      val arcY = 0.45f + (peakY - 0.45f) * (4f * t * (1f - t))
      coins += CoinEntity(id = nextEntityId++, laneFloat = lane.toFloat(), z = z, y = arcY)
    }
  }

  private fun spawnDustBurst(laneFloat: Float, y: Float, colorHex: Long, count: Int = 8) {
    for (i in 0 until count) {
      particles +=
        ParticleEntity(
          xNorm = laneFloat + (random.nextFloat() - 0.5f) * 0.35f,
          y = y + random.nextFloat() * 0.3f,
          z = 0.1f,
          vx = (random.nextFloat() - 0.5f) * 2.4f,
          vy = 1.5f + random.nextFloat() * 3.5f,
          life = 0.38f + random.nextFloat() * 0.22f,
          maxLife = 0.60f,
          colorHex = colorHex,
          sizeDp = 4f + random.nextFloat() * 4f,
        )
    }
  }

  fun showBanner(text: String) {
    bannerText = text
    bannerTimer = 1.6f
  }

  fun snapshotHudState(): GameHudState {
    val expressWarningLanes =
      obstacles
        .filter { it.type == ObstacleType.EXPRESS_TRAIN && it.z in 24f..106f }
        .map { it.lane }
        .toSet()

    return GameHudState(
      phase = phase,
      score = scoreFloat.toLong(),
      distanceMeters = distanceMetersFloat.toInt(),
      coinsCollected = coinsCollected,
      dangersDodged = dangersDodged,
      activeMultiplier = currentMultiplier,
      speedKmh = (worldSpeed * 2.1f).toInt(),
      magnetRemainingFrac = (magnetTimer / magnetMaxDuration).coerceIn(0f, 1f),
      multiplier2xRemainingFrac = (multiplier2xTimer / multiplier2xMaxDuration).coerceIn(0f, 1f),
      jetpackRemainingFrac = (jetpackTimer / jetpackMaxDuration).coerceIn(0f, 1f),
      sneakersRemainingFrac = (sneakersTimer / sneakersMaxDuration).coerceIn(0f, 1f),
      hoverboardRemainingFrac =
        (hoverboardTimer / GameCatalog.HOVERBOARD_DURATION_SEC).coerceIn(0f, 1f),
      hoverboardStock = hoverboardStock,
      wardenChaseSec = wardenChaseTimer,
      warningExpressLanes = expressWarningLanes,
      crashReason = crashReason,
      bannerEventText = bannerText,
    )
  }
}
