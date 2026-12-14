package com.example

import com.example.game.GameEngine
import com.example.game.GamePhase
import com.example.game.ObstacleEntity
import com.example.game.ObstacleType
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

  private fun newStartedEngine(hoverboards: Int = 3): GameEngine {
    val engine = GameEngine(random = Random(42))
    engine.startNewRun(
      baseMultiplier = 1,
      hoverboardStock = hoverboards,
      magnetLevel = 1,
      multiplierLevel = 1,
      jetpackLevel = 1,
      sneakersLevel = 1,
    )
    return engine
  }

  @Test
  fun laneSwitching_staysWithinThreeLanes() {
    val engine = newStartedEngine()
    assertEquals(0, engine.targetLane)

    engine.moveLeft()
    assertEquals(-1, engine.targetLane)
    engine.moveLeft()
    assertEquals(-1, engine.targetLane)

    engine.moveRight()
    engine.moveRight()
    assertEquals(1, engine.targetLane)
    engine.moveRight()
    assertEquals(1, engine.targetLane)
  }

  @Test
  fun jumping_clearsLowBarrier() {
    val engine = newStartedEngine()
    engine.obstacles.clear()
    engine.obstacles += ObstacleEntity(id = 999, type = ObstacleType.LOW_BARRIER, lane = 0, z = 6.5f)

    engine.jump()
    repeat(30) { engine.step(0.016f) }

    assertEquals(GamePhase.RUNNING, engine.phase)
    assertTrue(engine.dangersDodged >= 1)
  }

  @Test
  fun standingStill_crashesIntoLowBarrier() {
    val engine = newStartedEngine()
    engine.obstacles.clear()
    engine.obstacles += ObstacleEntity(id = 999, type = ObstacleType.LOW_BARRIER, lane = 0, z = 4.0f)

    repeat(20) { engine.step(0.016f) }

    assertEquals(GamePhase.CRASHED, engine.phase)
  }

  @Test
  fun sliding_clearsOverheadLaserGate() {
    val engine = newStartedEngine()
    engine.obstacles.clear()
    engine.obstacles += ObstacleEntity(id = 999, type = ObstacleType.LASER_GATE, lane = 0, z = 5.0f)

    engine.slide()
    repeat(25) { engine.step(0.016f) }

    assertEquals(GamePhase.RUNNING, engine.phase)
  }

  @Test
  fun hoverboard_absorbsFatalImpactAndKeepsRunAlive() {
    val engine = newStartedEngine(hoverboards = 2)
    assertTrue(engine.activateHoverboard())
    assertTrue(engine.isOnHoverboard)
    assertEquals(1, engine.hoverboardStock)

    engine.obstacles.clear()
    engine.obstacles +=
      ObstacleEntity(id = 999, type = ObstacleType.EXPRESS_TRAIN, lane = 0, z = 1.5f, speedExtra = 20f)

    repeat(10) { engine.step(0.016f) }

    assertEquals(GamePhase.RUNNING, engine.phase)
    assertFalse(engine.isOnHoverboard)
  }

  @Test
  fun spawnedWaves_alwaysLeavePassablePath() {
    val engine = newStartedEngine()
    // Advance through 25 seconds of waves while dodging everything by checking each wave slice
    repeat(400) {
      engine.step(0.016f)
      if (engine.phase == GamePhase.CRASHED) {
        // Reset phase only if we didn't steer; what matters is checking obstacle groupings by z
      }
      val farObstacles = engine.obstacles.filter { it.z > 80f }
      val blockingFullHeightLanes =
        farObstacles
          .filter {
            it.type == ObstacleType.PARKED_TRAIN || it.type == ObstacleType.EXPRESS_TRAIN
          }
          .map { it.lane }
          .toSet()
      assertTrue(
        "All 3 lanes should never be blocked simultaneously by full-height un-rampable trains",
        blockingFullHeightLanes.size < 3,
      )
    }
  }
}
