package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * ระบบเสียง 8-bit สังเคราะห์สดในเครื่อง (ไม่ต้องใช้ไฟล์เสียงแยก)
 * และระบบสั่นแจ้งเตือน (Haptic Feedback)
 */
class SoundAndHaptic(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var hapticEnabled: Boolean = true

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Exception) {
        null
    }

    fun playTap() {
        if (soundEnabled) playToneSequence(listOf(Tone(680.0, 35, 0.20, Wave.SQUARE)))
        vibrateLight()
    }

    fun playCorrect() {
        if (soundEnabled) {
            playToneSequence(
                listOf(
                    Tone(587.33, 55, 0.22, Wave.SQUARE),
                    Tone(880.0, 90, 0.24, Wave.SQUARE)
                )
            )
        }
        vibrateLight()
    }

    fun playCombo(combo: Int) {
        if (soundEnabled) {
            val base = 520.0 + (combo.coerceAtMost(12) * 55.0)
            playToneSequence(
                listOf(
                    Tone(base, 45, 0.20, Wave.SQUARE),
                    Tone(base * 1.25, 70, 0.22, Wave.TRIANGLE)
                )
            )
        }
        vibrateLight()
    }

    fun playWrong() {
        if (soundEnabled) {
            playToneSequence(
                listOf(
                    Tone(220.0, 90, 0.25, Wave.SQUARE),
                    Tone(155.0, 140, 0.25, Wave.SQUARE)
                )
            )
        }
        vibrateHeavy()
    }

    fun playHeartLost() {
        if (soundEnabled) {
            playToneSequence(
                listOf(
                    Tone(320.0, 80, 0.26, Wave.SQUARE),
                    Tone(210.0, 90, 0.26, Wave.SQUARE),
                    Tone(130.0, 160, 0.28, Wave.SQUARE)
                )
            )
        }
        vibrateDouble()
    }

    fun playLevelClear() {
        if (soundEnabled) {
            playToneSequence(
                listOf(
                    Tone(523.25, 75, 0.22, Wave.SQUARE),
                    Tone(659.25, 75, 0.22, Wave.SQUARE),
                    Tone(783.99, 75, 0.22, Wave.SQUARE),
                    Tone(1046.5, 190, 0.26, Wave.SQUARE)
                )
            )
        }
        vibrateLight()
    }

    fun playUnlock() {
        if (soundEnabled) {
            playToneSequence(
                listOf(
                    Tone(784.0, 60, 0.20, Wave.TRIANGLE),
                    Tone(987.7, 60, 0.20, Wave.TRIANGLE),
                    Tone(1318.5, 140, 0.24, Wave.SQUARE)
                )
            )
        }
        vibrateLight()
    }

    fun playShieldSave() {
        if (soundEnabled) {
            playToneSequence(
                listOf(
                    Tone(440.0, 50, 0.22, Wave.TRIANGLE),
                    Tone(660.0, 50, 0.22, Wave.TRIANGLE),
                    Tone(990.0, 120, 0.24, Wave.TRIANGLE)
                )
            )
        }
        vibrateLight()
    }

    private enum class Wave { SQUARE, TRIANGLE }
    private data class Tone(val freqHz: Double, val durationMs: Int, val volume: Double, val wave: Wave)

    private fun playToneSequence(tones: List<Tone>) {
        scope.launch {
            try {
                val sampleRate = 22050
                val totalSamples = tones.sumOf { (sampleRate * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@launch
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for (tone in tones) {
                    val count = (sampleRate * tone.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val phase = (tone.freqHz * t) % 1.0
                        val raw = when (tone.wave) {
                            Wave.SQUARE -> if (phase < 0.5) 1.0 else -1.0
                            Wave.TRIANGLE -> 2.0 * kotlin.math.abs(2.0 * (phase - 0.5)) - 1.0
                        }
                        // Envelope กันเสียงแตกปลาย
                        val env = when {
                            i < 60 -> i / 60.0
                            i > count - 120 -> (count - i).coerceAtLeast(0) / 120.0
                            else -> 1.0
                        }
                        val sample = (raw * tone.volume * env * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        pcm[offset + i] = sample.toShort()
                    }
                    offset += count
                }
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
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = tones.sumOf { it.durationMs }.toLong() + 120L
                kotlinx.coroutines.delay(sleepMs)
                track.stop()
                track.release()
            } catch (_: Exception) {
                // เลี่ยงการแครชในกรณีเครื่องไม่มี AudioTrack ว่าง
            }
        }
    }

    private fun vibrateLight() {
        if (!hapticEnabled) return
        triggerVibration(18L, 120)
    }

    private fun vibrateHeavy() {
        if (!hapticEnabled) return
        triggerVibration(70L, 220)
    }

    private fun vibrateDouble() {
        if (!hapticEnabled) return
        try {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 50, 45, 90), -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(longArrayOf(0, 50, 45, 90), -1)
            }
        } catch (_: Exception) {
        }
    }

    private fun triggerVibration(durationMs: Long, amplitude: Int) {
        try {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        } catch (_: Exception) {
        }
    }
}
