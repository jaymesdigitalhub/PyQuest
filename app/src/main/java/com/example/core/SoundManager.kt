package com.example.core

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Selective offline synthesized audio engine.
 * Rules honored strictly:
 * - NO sound for correct answers.
 * - Optional chime when a lesson/level is completed.
 * - Optional chime when an achievement is unlocked.
 * - Optional gentle background music (OFF by default).
 */
class SoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile
    var soundEffectsEnabled: Boolean = true

    fun playLevelComplete() {
        if (!soundEffectsEnabled) return
        scope.launch {
            playToneSequence(listOf(523.25 to 120, 659.25 to 120, 783.99 to 180, 1046.50 to 260), volume = 0.16)
        }
    }

    fun playAchievementUnlocked() {
        if (!soundEffectsEnabled) return
        scope.launch {
            playToneSequence(listOf(587.33 to 110, 739.99 to 110, 880.00 to 130, 1174.66 to 300), volume = 0.18)
        }
    }

    fun setBackgroundMusicEnabled(enabled: Boolean) {
        if (enabled) {
            if (musicJob?.isActive == true) return
            musicJob = scope.launch {
                // Soft calm pentatonic pulse loop
                val notes = listOf(261.63, 329.63, 392.00, 329.63, 293.66, 392.00, 440.00, 392.00)
                var index = 0
                while (isActive) {
                    playTone(notes[index % notes.size], durationMs = 700, volume = 0.035)
                    index++
                    delay(120)
                }
            }
        } else {
            musicJob?.cancel()
            musicJob = null
        }
    }

    private fun playToneSequence(notes: List<Pair<Double, Int>>, volume: Double) {
        notes.forEach { (freq, ms) ->
            playTone(freq, ms, volume)
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int, volume: Double) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val envelope = exp(-4.5 * i / count)
            val sample = sin(2.0 * PI * freqHz * t) * envelope * volume
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(maxOf(minBuf, buffer.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        }.getOrNull() ?: return

        try {
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 20L)
        } catch (_: Throwable) {
            // Audio playback is strictly optional and must never crash the app
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    fun release() {
        musicJob?.cancel()
        musicJob = null
    }
}
