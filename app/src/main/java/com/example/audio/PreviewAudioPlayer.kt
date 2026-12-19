package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.MediaSelection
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

data class PlayerState(
    val activeItem: MediaSelection? = null,
    val isPlaying: Boolean = false,
    val progress: Float = 0f,
    val elapsedSec: Int = 0,
    val maxPreviewSec: Int = 25,
    val isUnlockedFullMode: Boolean = false
)

/**
 * Lightweight on-device Afro-coastal synth groove preview player using Android AudioTrack.
 * Generates pleasant rhythmic previews without relying on unreachable external URLs.
 */
class PreviewAudioPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var playJob: Job? = null
    private var audioTrack: AudioTrack? = null

    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    fun play(item: MediaSelection, isUnlocked: Boolean) {
        val current = _state.value
        if (current.activeItem?.itemId == item.itemId && current.isPlaying) {
            pause()
            return
        }
        stopTrack()
        val maxSec = if (isUnlocked) item.durationSec.toInt().coerceAtMost(180) else 25
        _state.value = PlayerState(
            activeItem = item,
            isPlaying = true,
            progress = 0f,
            elapsedSec = 0,
            maxPreviewSec = maxSec,
            isUnlockedFullMode = isUnlocked
        )
        startSynthesis(item.previewToneHz.toDouble().coerceIn(140.0, 520.0), maxSec)
    }

    fun togglePlayPause() {
        val current = _state.value
        val item = current.activeItem ?: return
        if (current.isPlaying) {
            pause()
        } else {
            _state.value = current.copy(isPlaying = true)
            startSynthesis(item.previewToneHz.toDouble().coerceIn(140.0, 520.0), current.maxPreviewSec, current.elapsedSec)
        }
    }

    fun pause() {
        playJob?.cancel()
        playJob = null
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        } catch (_: Exception) {}
        audioTrack = null
        _state.value = _state.value.copy(isPlaying = false)
    }

    fun seekTo(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        val current = _state.value
        val newSec = (clamped * current.maxPreviewSec).toInt()
        _state.value = current.copy(progress = clamped, elapsedSec = newSec)
    }

    fun dismiss() {
        stopTrack()
        _state.value = PlayerState()
    }

    private fun stopTrack() {
        playJob?.cancel()
        playJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Exception) {}
        audioTrack = null
    }

    private fun startSynthesis(baseHz: Double, maxSec: Int, startSec: Int = 0) {
        playJob = scope.launch {
            val sampleRate = 22050
            val chunkSamples = sampleRate / 10 // 100ms chunks
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(chunkSamples * 2)

            val track = try {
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
            } catch (_: Exception) {
                null
            }
            audioTrack = track
            try { track?.play() } catch (_: Exception) {}

            // Afro-coastal pentatonic chord ratios
            val ratios = doubleArrayOf(1.0, 1.2, 1.333, 1.5, 1.2, 1.0, 1.5, 1.777)
            val samples = ShortArray(chunkSamples)
            var phase = 0.0
            var totalChunks = startSec * 10
            val maxChunks = maxSec * 10

            while (isActive && totalChunks < maxChunks) {
                val beatIndex = (totalChunks / 5) % ratios.size
                val freq = baseHz * ratios[beatIndex]
                val subFreq = baseHz * 0.5
                val beatEnv = 1.0 - ((totalChunks % 5) / 6.0)

                for (i in 0 until chunkSamples) {
                    val t = (totalChunks * chunkSamples + i).toDouble() / sampleRate
                    val kick = if ((totalChunks % 4) == 0 && i < chunkSamples / 2) {
                        sin(2.0 * PI * 68.0 * t) * (1.0 - i.toDouble() / (chunkSamples / 2)) * 0.25
                    } else 0.0
                    phase += 2.0 * PI * freq / sampleRate
                    val lead = sin(phase) * 0.16 * beatEnv
                    val pad = sin(2.0 * PI * subFreq * t) * 0.10
                    val sample = ((lead + pad + kick).coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
                    samples[i] = sample
                }

                try {
                    track?.write(samples, 0, chunkSamples)
                } catch (_: Exception) {
                    break
                }
                totalChunks++
                val elapsed = (totalChunks / 10).coerceAtMost(maxSec)
                val progress = totalChunks.toFloat() / maxChunks.coerceAtLeast(1)
                _state.value = _state.value.copy(progress = progress, elapsedSec = elapsed)
            }

            try {
                track?.stop()
                track?.release()
            } catch (_: Exception) {}
            if (audioTrack === track) audioTrack = null
            if (isActive) {
                _state.value = _state.value.copy(isPlaying = false, progress = 1f, elapsedSec = maxSec)
            }
        }
    }

    fun release() {
        stopTrack()
    }
}
