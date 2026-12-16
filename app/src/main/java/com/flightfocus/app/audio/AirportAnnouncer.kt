package com.flightfocus.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import java.util.Locale
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class AirportAnnouncer(context: Context) {
    private var tts: TextToSpeech? = null
    @Volatile
    private var isReady = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale.SIMPLIFIED_CHINESE)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale.CHINESE)
                }
                tts?.setSpeechRate(0.95f)
                tts?.setPitch(1.0f)
                isReady = true
            }
        }
    }

    fun announce(message: String, enabled: Boolean = true) {
        if (!enabled) return
        thread(start = true, isDaemon = true) {
            playCabinChime()
            if (isReady) {
                tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "pa_${System.currentTimeMillis()}")
            }
        }
    }

    private fun playCabinChime() {
        runCatching {
            val sampleRate = 22050
            val note1Samples = (sampleRate * 0.22).toInt()
            val note2Samples = (sampleRate * 0.35).toInt()
            val total = note1Samples + note2Samples
            val buffer = ShortArray(total)

            // Airport PA "Ding-Dong" (B5 -> G#5)
            for (i in 0 until note1Samples) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 8.0)
                buffer[i] = (sin(2.0 * PI * 987.77 * t) * env * 14000.0).toInt().toShort()
            }
            for (i in 0 until note2Samples) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 6.5)
                buffer[note1Samples + i] = (sin(2.0 * PI * 830.61 * t) * env * 14000.0).toInt().toShort()
            }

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
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(600)
            track.stop()
            track.release()
        }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
