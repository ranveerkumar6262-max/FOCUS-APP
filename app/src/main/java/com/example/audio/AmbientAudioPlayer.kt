package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.AmbientSound
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight offline procedural ambient sound generator (zero external audio files or network).
 * Synthesizes soft Rain (low-passed pink-ish noise), gentle White Noise, and warm Lo-Fi harmonic pulse.
 */
class AmbientAudioPlayer(private val scope: CoroutineScope) {
    private var playJob: Job? = null
    private var audioTrack: AudioTrack? = null
    private var activeSound: AmbientSound = AmbientSound.SILENCE

    fun play(sound: AmbientSound) {
        if (sound == activeSound && playJob?.isActive == true) return
        stop()
        activeSound = sound
        if (sound == AmbientSound.SILENCE) return

        val sampleRate = 22050
        val bufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(4096)

        playJob = scope.launch(Dispatchers.Default) {
            val track = runCatching {
                AudioTrack.Builder()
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
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            audioTrack = track
            runCatching { track.play() }

            val chunk = ShortArray(1024)
            var lp1 = 0.0
            var lp2 = 0.0
            var sampleIndex = 0L

            try {
                while (isActive) {
                    when (sound) {
                        AmbientSound.RAIN -> {
                            for (i in chunk.indices) {
                                val white = Random.nextDouble(-1.0, 1.0)
                                // Two-stage warm low-pass filter produces calm soft rain hiss
                                lp1 += 0.09 * (white - lp1)
                                lp2 += 0.04 * (lp1 - lp2)
                                val swell = 0.8 + 0.2 * sin(sampleIndex * 2.0 * PI / (sampleRate * 9.0))
                                val sample = ((lp1 * 0.65 + lp2 * 0.9) * swell * 0.42).coerceIn(-0.9, 0.9)
                                chunk[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                                sampleIndex++
                            }
                        }

                        AmbientSound.WHITE_NOISE -> {
                            for (i in chunk.indices) {
                                val white = Random.nextDouble(-1.0, 1.0)
                                lp1 += 0.22 * (white - lp1)
                                val sample = (lp1 * 0.24).coerceIn(-0.9, 0.9)
                                chunk[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                                sampleIndex++
                            }
                        }

                        AmbientSound.LOFI -> {
                            // Calm cycling minor-7th warm pad with subtle vinyl warmth
                            val chords = arrayOf(
                                doubleArrayOf(220.0, 261.63, 329.63, 392.0), // Am7
                                doubleArrayOf(174.61, 220.0, 261.63, 329.63), // Fmaj7
                                doubleArrayOf(196.0, 246.94, 293.66, 349.23), // G7sus
                                doubleArrayOf(164.81, 196.0, 246.94, 293.66), // Em7
                            )
                            for (i in chunk.indices) {
                                val chordIdx = ((sampleIndex / (sampleRate * 4)) % chords.size).toInt()
                                val chord = chords[chordIdx]
                                val t = sampleIndex.toDouble() / sampleRate
                                val beatPhase = (sampleIndex % (sampleRate * 4)).toDouble() / (sampleRate * 4)
                                val envelope = sin(beatPhase * PI).coerceIn(0.0, 1.0)
                                var wave = 0.0
                                for (freq in chord) {
                                    wave += sin(2.0 * PI * freq * t)
                                }
                                val noise = Random.nextDouble(-1.0, 1.0) * 0.015
                                val sample = ((wave / chord.size) * envelope * 0.20 + noise).coerceIn(-0.9, 0.9)
                                chunk[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                                sampleIndex++
                            }
                        }

                        AmbientSound.SILENCE -> break
                    }
                    track.write(chunk, 0, chunk.size)
                }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
                if (audioTrack === track) audioTrack = null
            }
        }
    }

    fun stop() {
        activeSound = AmbientSound.SILENCE
        playJob?.cancel()
        playJob = null
        audioTrack?.let { track ->
            runCatching {
                track.pause()
                track.flush()
            }
        }
    }
}
