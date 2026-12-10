package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Self-contained celestial ambient soundscape generator for "The Price of Addiction" stories.
 * Uses soft warm harmonics via AudioTrack with zero external URL dependency, and degrades cleanly
 * on JVM / Robolectric environments or muted playback.
 */
class AmbientStoryAudioPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playbackJob: Job? = null
    private var audioTrack: AudioTrack? = null

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    @Volatile
    private var mutedFlag: Boolean = false

    fun toggleMute() {
        val next = !_isMuted.value
        mutedFlag = next
        _isMuted.value = next
    }

    fun start() {
        if (playbackJob?.isActive == true) return
        playbackJob = scope.launch {
            runCatching {
                val sampleRate = 22050
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                if (minBuf <= 0) return@runCatching
                val bufferSamples = (minBuf / 2).coerceAtLeast(1024)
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
                    .setBufferSizeInBytes(bufferSamples * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack = track
                track.play()

                val pcm = ShortArray(bufferSamples)
                var phase1 = 0.0
                var phase2 = 0.0
                var phase3 = 0.0
                var lfoPhase = 0.0
                val step1 = 2.0 * PI * 110.0 / sampleRate // Warm A2 drone
                val step2 = 2.0 * PI * 164.81 / sampleRate // Fifth E3
                val step3 = 2.0 * PI * 220.0 / sampleRate // Octave A3
                val lfoStep = 2.0 * PI * 0.14 / sampleRate // Slow breathing envelope

                while (isActive) {
                    val gain = if (mutedFlag) 0.0 else 950.0
                    for (i in pcm.indices) {
                        val breath = 0.65 + 0.35 * sin(lfoPhase)
                        val wave = (0.55 * sin(phase1) + 0.30 * sin(phase2) + 0.15 * sin(phase3)) * breath
                        pcm[i] = (wave * gain).toInt().coerceIn(-32000, 32000).toShort()
                        phase1 = (phase1 + step1) % (2.0 * PI)
                        phase2 = (phase2 + step2) % (2.0 * PI)
                        phase3 = (phase3 + step3) % (2.0 * PI)
                        lfoPhase = (lfoPhase + lfoStep) % (2.0 * PI)
                    }
                    track.write(pcm, 0, pcm.size)
                }
            }
        }
    }

    fun stop() {
        playbackJob?.cancel()
        playbackJob = null
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        }
        audioTrack = null
    }
}
