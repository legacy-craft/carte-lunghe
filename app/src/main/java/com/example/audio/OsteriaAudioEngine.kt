package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * 100% offline warm acoustic PCM sound synthesizer (adapted from Oh! Well's ClubAudioEngine).
 * Uses cascaded 2-pole low-pass filtering on noise and rounded harmonic envelopes
 * tuned for a walnut osteria wood table (zero external audio files required).
 */
class OsteriaAudioEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var isMuted: Boolean = false

    /** Soft muted tap when dealing cards around the wooden table. */
    fun playDealTick() {
        if (isMuted) return
        scope.launch {
            val durationMs = 55
            val count = (sampleRate * durationMs) / 1000
            val buffer = ShortArray(count)
            val alpha = 0.08
            var lp1 = 0.0
            var lp2 = 0.0
            val bodyFreq = 122.0 + Random.nextDouble() * 24.0

            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val white = Random.nextDouble() * 2.0 - 1.0
                lp1 += alpha * (white - lp1)
                lp2 += alpha * (lp1 - lp2)
                val attack = (t / 0.006).coerceAtMost(1.0)
                val env = attack * exp(-t * 55.0)
                val body = sin(2.0 * PI * bodyFreq * t) * 0.25 * exp(-t * 60.0)
                val sample = (lp2 * env * 1.1 + body) * 0.50
                buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
            }
            playPcm(buffer)
        }
    }

    /** Warm cushioned thump simulating a carta lunga landing on walnut wood (deeper for Trionfi). */
    fun playCardLay(isTrump: Boolean) {
        if (isMuted) return
        scope.launch {
            val durationMs = if (isTrump) 115 else 85
            val count = (sampleRate * durationMs) / 1000
            val buffer = ShortArray(count)
            val pitchScale = 0.92 + Random.nextDouble() * 0.16
            val baseFreq = (if (isTrump) 108.0 else 136.0) * pitchScale
            val alpha = if (isTrump) 0.07 else 0.095
            var lp1 = 0.0
            var lp2 = 0.0

            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val attack = (t / 0.007).coerceAtMost(1.0)
                val white = Random.nextDouble() * 2.0 - 1.0
                lp1 += alpha * (white - lp1)
                lp2 += alpha * (lp1 - lp2)
                val noiseEnv = attack * exp(-t * if (isTrump) 32.0 else 44.0)
                val bodyFreq = baseFreq * exp(-t * 10.0)
                val body = sin(2.0 * PI * bodyFreq * t) * attack * exp(-t * if (isTrump) 22.0 else 30.0)
                val sample = lp2 * noiseEnv * 0.95 + body * (if (isTrump) 0.44 else 0.28)
                buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.56).toInt().toShort()
            }
            playPcm(buffer)
        }
    }

    /** Gentle sweep when gathering the 4 trick cards to the winning team pile. */
    fun playTrickSweep() {
        if (isMuted) return
        scope.launch {
            val durationMs = 240
            val count = (sampleRate * durationMs) / 1000
            val buffer = ShortArray(count)
            var lp1 = 0.0
            var lp2 = 0.0
            for (i in 0 until count) {
                val p = i.toDouble() / count
                val env = sin(PI * p) * sin(PI * p)
                val alpha = 0.045 + 0.06 * sin(PI * p)
                val white = Random.nextDouble() * 2.0 - 1.0
                lp1 += alpha * (white - lp1)
                lp2 += alpha * (lp1 - lp2)
                buffer[i] = ((lp2 * env * 1.4).coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.46).toInt().toShort()
            }
            playPcm(buffer)
        }
    }

    /** Soft two-stage deck split and cushioned re-stack thud. */
    fun playDeckCut() {
        if (isMuted) return
        scope.launch {
            val durationMs = 300
            val count = (sampleRate * durationMs) / 1000
            val buffer = ShortArray(count)
            var lp1 = 0.0
            var lp2 = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val white = Random.nextDouble() * 2.0 - 1.0
                val alpha = if (t < 0.15) 0.07 else 0.055
                lp1 += alpha * (white - lp1)
                lp2 += alpha * (lp1 - lp2)
                val slideEnv = if (t < 0.14) sin(PI * (t / 0.14)) * 0.95 else 0.0
                val stackT = (t - 0.17).coerceAtLeast(0.0)
                val stackNoise = if (t >= 0.17) lp2 * exp(-stackT * 30.0) * 1.1 else 0.0
                val stackThud = if (t >= 0.17) {
                    val atk = (stackT / 0.008).coerceAtMost(1.0)
                    sin(2.0 * PI * 102.0 * exp(-stackT * 8.0) * stackT) * atk * exp(-stackT * 26.0) * 0.34
                } else 0.0
                val sample = lp2 * slideEnv + stackNoise + stackThud
                buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.56).toInt().toShort()
            }
            playPcm(buffer)
        }
    }

    /** Warm mellow acoustic chord when Noi wins a deal or match. */
    fun playDealWonChord() {
        if (isMuted) return
        scope.launch {
            val durationMs = 820
            val count = (sampleRate * durationMs) / 1000
            val buffer = ShortArray(count)
            val freqs = doubleArrayOf(146.83, 220.0, 293.66, 369.99) // D3, A3, D4, F#4
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val attack = (t / 0.06).coerceAtMost(1.0)
                val decay = exp(-t * 2.9)
                var sum = 0.0
                for (f in freqs) {
                    sum += sin(2.0 * PI * f * t)
                }
                val sample = (sum / freqs.size) * attack * decay
                buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.36).toInt().toShort()
            }
            playPcm(buffer)
        }
    }

    /** Gentle descending motif when Loro leads/wins a deal or match. */
    fun playDealLostMotif() {
        if (isMuted) return
        scope.launch {
            val notes = doubleArrayOf(293.66, 261.63, 220.0) // D4 -> C4 -> A3
            val noteMs = 190
            val totalSamples = (sampleRate * noteMs * notes.size) / 1000
            val buffer = ShortArray(totalSamples)
            var idx = 0
            for (freq in notes) {
                val nCount = (sampleRate * noteMs) / 1000
                for (i in 0 until nCount) {
                    if (idx >= totalSamples) break
                    val t = i.toDouble() / sampleRate
                    val attack = (t / 0.025).coerceAtMost(1.0)
                    val release = (1.0 - (i.toDouble() / nCount)).coerceAtLeast(0.0)
                    val env = attack * release * exp(-t * 4.2)
                    val tone = sin(2.0 * PI * freq * t) * 0.88 + sin(2.0 * PI * freq * 0.5 * t) * 0.12
                    buffer[idx++] = (tone * env * 0.34 * Short.MAX_VALUE).toInt().toShort()
                }
            }
            playPcm(buffer)
        }
    }

    private fun playPcm(pcm: ShortArray) {
        try {
            val byteSize = pcm.size * 2
            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(byteSize.coerceAtLeast(2048))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = ((pcm.size.toLong() * 1000L) / sampleRate) + 120L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        } catch (_: Exception) {
            // AudioTrack may fail silently on headless/muted containers
        }
    }
}
