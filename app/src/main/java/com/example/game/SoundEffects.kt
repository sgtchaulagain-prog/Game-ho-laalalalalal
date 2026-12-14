package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SoundEffects {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  @Volatile var enabled: Boolean = true

  fun play(event: GameSoundEvent) {
    if (!enabled) return
    scope.launch {
      when (event) {
        GameSoundEvent.COIN -> playTone(freqStart = 980.0, freqEnd = 1480.0, durationMs = 70, gain = 0.16)
        GameSoundEvent.JUMP -> playTone(freqStart = 280.0, freqEnd = 640.0, durationMs = 110, gain = 0.18)
        GameSoundEvent.SLIDE -> playTone(freqStart = 420.0, freqEnd = 190.0, durationMs = 95, gain = 0.14)
        GameSoundEvent.LANE_SWITCH -> playTone(freqStart = 340.0, freqEnd = 430.0, durationMs = 45, gain = 0.10)
        GameSoundEvent.POWERUP -> playTone(freqStart = 520.0, freqEnd = 1240.0, durationMs = 200, gain = 0.22)
        GameSoundEvent.HOVERBOARD_ON -> playTone(freqStart = 360.0, freqEnd = 960.0, durationMs = 180, gain = 0.20)
        GameSoundEvent.SHIELD_BLAST -> playTone(freqStart = 720.0, freqEnd = 140.0, durationMs = 240, gain = 0.26)
        GameSoundEvent.STUMBLE -> playTone(freqStart = 240.0, freqEnd = 120.0, durationMs = 150, gain = 0.22)
        GameSoundEvent.CRASH -> playTone(freqStart = 210.0, freqEnd = 65.0, durationMs = 280, gain = 0.28)
      }
    }
  }

  private fun playTone(freqStart: Double, freqEnd: Double, durationMs: Int, gain: Double) {
    val sampleRate = 22050
    val numSamples = (sampleRate * durationMs) / 1000
    if (numSamples <= 0) return
    val pcm = ShortArray(numSamples)
    var phase = 0.0
    for (i in 0 until numSamples) {
      val t = i.toDouble() / numSamples
      val freq = freqStart + (freqEnd - freqStart) * t
      val env = (1.0 - t) * (1.0 - t)
      phase += 2.0 * PI * freq / sampleRate
      val sample = sin(phase) * env * gain
      pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }

    var track: AudioTrack? = null
    try {
      val bufferBytes = pcm.size * 2
      track =
        AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_GAME)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(sampleRate)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setTransferMode(AudioTrack.MODE_STATIC)
          .setBufferSizeInBytes(bufferBytes)
          .build()

      if (track.state == AudioTrack.STATE_INITIALIZED) {
        track.write(pcm, 0, pcm.size)
        track.play()
        Thread.sleep(durationMs.toLong() + 20L)
      }
    } catch (_: Throwable) {
      // Ignore audio hardware failures on headless/test devices
    } finally {
      try {
        track?.stop()
        track?.release()
      } catch (_: Throwable) {
      }
    }
  }
}
