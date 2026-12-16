package com.flightfocus.app.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.flightfocus.app.model.Soundscape
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class AmbientSoundPlayer {
    @Volatile
    private var currentSound: Soundscape = Soundscape.NONE
    @Volatile
    private var volume: Float = 0.7f
    @Volatile
    private var isRunning = false

    private var audioTrack: AudioTrack? = null
    private var workerThread: Thread? = null

    fun setSoundscape(soundscape: Soundscape) {
        if (soundscape == Soundscape.NONE) {
            stop()
            return
        }
        val wasRunning = isRunning
        currentSound = soundscape
        if (!wasRunning) {
            startStream()
        }
    }

    fun setVolume(newVolume: Float) {
        volume = newVolume.coerceIn(0f, 1f)
    }

    private fun startStream() {
        if (isRunning) return
        isRunning = true

        val sampleRate = 22050
        val minBufSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBufSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack = track
        track.play()

        workerThread = thread(start = true, isDaemon = true) {
            val buffer = ShortArray(minBufSize / 2)
            var brownOut = 0.0
            var pinkB0 = 0.0
            var pinkB1 = 0.0
            var pinkB2 = 0.0
            var rainEnv = 0.0
            var lfoPhase = 0.0

            while (isRunning) {
                val mode = currentSound
                val vol = volume
                for (i in buffer.indices) {
                    val white = Random.nextDouble(-1.0, 1.0)
                    val rawSample = when (mode) {
                        Soundscape.CABIN -> {
                            brownOut = (brownOut + 0.028 * white) / 1.028
                            brownOut * 14000.0
                        }
                        Soundscape.RAIN -> {
                            pinkB0 = 0.997 * pinkB0 + white * 0.029
                            pinkB1 = 0.985 * pinkB1 + white * 0.032
                            pinkB2 = 0.950 * pinkB2 + white * 0.048
                            val baseRain = (pinkB0 + pinkB1 + pinkB2) * 0.55
                            if (Random.nextDouble() < 0.0018) {
                                rainEnv = 0.45
                            }
                            rainEnv *= 0.992
                            val drop = white * rainEnv * 0.6
                            (baseRain + drop) * 9500.0
                        }
                        Soundscape.TURBULENCE -> {
                            lfoPhase += 2.0 * PI * 0.18 / sampleRate
                            if (lfoPhase > 2.0 * PI) lfoPhase -= 2.0 * PI
                            val gust = 0.65 + 0.35 * sin(lfoPhase)
                            brownOut = (brownOut + 0.06 * white) / 1.06
                            (brownOut * gust + white * 0.04 * gust) * 13000.0
                        }
                        Soundscape.NONE -> 0.0
                    }
                    val scaled = (rawSample * vol).coerceIn(-32767.0, 32767.0)
                    buffer[i] = scaled.toInt().toShort()
                }
                if (isRunning) {
                    runCatching { track.write(buffer, 0, buffer.size) }
                }
            }
        }
    }

    fun stop() {
        isRunning = false
        currentSound = Soundscape.NONE
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        }
        audioTrack = null
        workerThread = null
    }
}
