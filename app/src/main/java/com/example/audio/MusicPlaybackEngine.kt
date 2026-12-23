package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import com.example.data.TrackEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

data class PlaybackState(
    val currentTrack: TrackEntity? = null,
    val isPlaying: Boolean = false,
    val positionSec: Int = 0,
    val durationSec: Int = 180,
    val shuffleEnabled: Boolean = false,
    val repeatEnabled: Boolean = false,
    val usingLocalAudioUri: Boolean = false
)

/**
 * Plays real user-selected audio URIs via MediaPlayer, and plays gentle ambient synth
 * chords via AudioTrack for built-in catalog previews so every track is genuinely playable.
 */
class MusicPlaybackEngine(private val appContext: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var synthJob: Job? = null
    private var timerJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var audioTrack: AudioTrack? = null

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    var onTrackFinished: (() -> Unit)? = null

    fun playTrack(track: TrackEntity) {
        stopInternal()
        val hasUri = !track.audioUri.isNullOrBlank()
        _state.update {
            it.copy(
                currentTrack = track,
                isPlaying = true,
                positionSec = 0,
                durationSec = track.durationSec.coerceAtLeast(30),
                usingLocalAudioUri = hasUri
            )
        }
        if (hasUri) {
            startMediaPlayer(track)
        } else {
            startAmbientSynth(track.baseFreqHz)
            startProgressTicker()
        }
    }

    fun togglePlayPause() {
        val current = _state.value
        val track = current.currentTrack ?: return
        if (current.isPlaying) {
            _state.update { it.copy(isPlaying = false) }
            try {
                mediaPlayer?.takeIf { it.isPlaying }?.pause()
            } catch (_: Exception) {}
            synthJob?.cancel()
            synthJob = null
            timerJob?.cancel()
            timerJob = null
        } else {
            _state.update { it.copy(isPlaying = true) }
            if (current.usingLocalAudioUri && mediaPlayer != null) {
                try {
                    mediaPlayer?.start()
                    startMediaTicker()
                } catch (_: Exception) {
                    startAmbientSynth(track.baseFreqHz)
                    startProgressTicker()
                }
            } else {
                startAmbientSynth(track.baseFreqHz)
                startProgressTicker()
            }
        }
    }

    fun seekTo(seconds: Int) {
        val clamped = seconds.coerceIn(0, _state.value.durationSec)
        _state.update { it.copy(positionSec = clamped) }
        if (_state.value.usingLocalAudioUri) {
            try {
                mediaPlayer?.seekTo(clamped * 1000)
            } catch (_: Exception) {}
        }
    }

    fun toggleShuffle() {
        _state.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }
    }

    fun toggleRepeat() {
        _state.update { it.copy(repeatEnabled = !it.repeatEnabled) }
    }

    fun stop() {
        stopInternal()
        _state.update { PlaybackState() }
    }

    fun release() {
        stopInternal()
        scope.cancel()
    }

    private fun startMediaPlayer(track: TrackEntity) {
        try {
            val uri = Uri.parse(track.audioUri)
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(appContext, uri)
                prepareAsync()
                setOnPreparedListener { mp ->
                    val realSec = (mp.duration / 1000).coerceAtLeast(1)
                    _state.update { it.copy(durationSec = realSec) }
                    mp.start()
                    startMediaTicker()
                }
                setOnCompletionListener {
                    if (_state.value.repeatEnabled) {
                        it.seekTo(0)
                        it.start()
                    } else {
                        onTrackFinished?.invoke()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    startAmbientSynth(track.baseFreqHz)
                    startProgressTicker()
                    true
                }
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.w("MusicEngine", "Fallback to ambient synth for track ${track.title}", e)
            startAmbientSynth(track.baseFreqHz)
            startProgressTicker()
        }
    }

    private fun startMediaTicker() {
        timerJob?.cancel()
        timerJob = scope.launch {
            while (isActive && _state.value.isPlaying) {
                val mp = mediaPlayer
                if (mp != null) {
                    try {
                        if (mp.isPlaying) {
                            _state.update { it.copy(positionSec = (mp.currentPosition / 1000).coerceAtMost(it.durationSec)) }
                        }
                    } catch (_: Exception) {}
                }
                delay(500)
            }
        }
    }

    private fun startProgressTicker() {
        timerJob?.cancel()
        timerJob = scope.launch {
            while (isActive && _state.value.isPlaying) {
                delay(1000)
                val current = _state.value
                if (!current.isPlaying) break
                val nextPos = current.positionSec + 1
                if (nextPos >= current.durationSec) {
                    if (current.repeatEnabled) {
                        _state.update { it.copy(positionSec = 0) }
                    } else {
                        onTrackFinished?.invoke()
                        break
                    }
                } else {
                    _state.update { it.copy(positionSec = nextPos) }
                }
            }
        }
    }

    private fun startAmbientSynth(baseFreq: Float) {
        synthJob?.cancel()
        synthJob = scope.launch {
            val sampleRate = 22050
            val chunkSamples = 2048
            val minBuf = AudioTrack.getMinBufferSize(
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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Exception) {
                null
            } ?: return@launch

            audioTrack = track
            try {
                track.play()
                val buffer = ShortArray(chunkSamples)
                var sampleIndex = 0L
                val chord = floatArrayOf(baseFreq, baseFreq * 1.1892f, baseFreq * 1.4983f, baseFreq * 1.7818f)
                while (isActive && _state.value.isPlaying) {
                    for (i in 0 until chunkSamples) {
                        val t = sampleIndex.toDouble() / sampleRate.toDouble()
                        val lfo = 0.55 + 0.45 * sin(2.0 * PI * 0.22 * t)
                        val wave = (
                            0.42 * sin(2.0 * PI * chord[0] * t) +
                            0.25 * sin(2.0 * PI * chord[1] * t) +
                            0.20 * sin(2.0 * PI * chord[2] * t) +
                            0.13 * sin(2.0 * PI * chord[3] * t)
                        ) * lfo * 0.14
                        val clamped = (wave * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        buffer[i] = clamped.toShort()
                        sampleIndex++
                    }
                    track.write(buffer, 0, chunkSamples)
                }
            } catch (_: Exception) {
            } finally {
                try {
                    track.pause()
                    track.flush()
                    track.release()
                } catch (_: Exception) {}
                if (audioTrack === track) audioTrack = null
            }
        }
    }

    private fun stopInternal() {
        timerJob?.cancel()
        timerJob = null
        synthJob?.cancel()
        synthJob = null
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {}
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        } catch (_: Exception) {}
        audioTrack = null
    }
}
