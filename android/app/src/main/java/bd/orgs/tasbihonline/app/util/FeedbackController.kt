package bd.orgs.tasbihonline.app.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin

/**
 * Provides subtle offline tactile haptics and synthesized sine audio clicks
 * on a dedicated single background thread without external audio assets.
 */
class FeedbackController(context: Context) {

    private val appContext = context.applicationContext
    private val audioExecutor = Executors.newSingleThreadExecutor()

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun triggerCountFeedback(vibrationEnabled: Boolean, soundEnabled: Boolean, roundCompleted: Boolean) {
        if (vibrationEnabled) {
            vibratePulse(durationMs = if (roundCompleted) 36L else 14L, amplitude = if (roundCompleted) 180 else 95)
        }
        if (soundEnabled) {
            val freqHz = if (roundCompleted) 1046.5 else 784.0
            val durationMs = if (roundCompleted) 55 else 22
            audioExecutor.execute { playSoftTone(freqHz, durationMs) }
        }
    }

    private fun vibratePulse(durationMs: Long, amplitude: Int) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        }
    }

    private fun playSoftTone(frequencyHz: Double, durationMs: Int) {
        runCatching {
            val sampleRate = 22050
            val totalSamples = (sampleRate * durationMs) / 1000
            if (totalSamples <= 0) return@runCatching
            val samples = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val env = if (i < totalSamples / 4) {
                    i.toDouble() / (totalSamples / 4.0)
                } else {
                    1.0 - ((i - totalSamples / 4.0) / (totalSamples * 0.75))
                }
                val angle = 2.0 * PI * i * frequencyHz / sampleRate
                samples[i] = (sin(angle) * env * 0.18 * Short.MAX_VALUE).toInt().toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep((durationMs + 20).toLong())
            track.stop()
            track.release()
        }
    }

    fun release() {
        audioExecutor.shutdown()
    }
}
