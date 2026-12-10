package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentTrackIndex: Int = 0,
    val totalTracks: Int = 0,
    val activeTag: String = "",
    val playbackSpeed: Float = 1.0f,
    val repeatCurrentTrack: Boolean = false,
    val currentTrackLabel: String = "",
    val completedTag: String = "",
    val completionSeq: Long = 0L,
    val error: String? = null
)

/**
 * Single-active-voice Quran & translation audio engine.
 * Pre-buffers the next track silently and starts it ONLY after the currently active
 * track finishes and is released, ensuring zero overlapping voices across all modes.
 */
class QuranAudioPlayer {
    private val lock = Any()
    private val trackedPlayers = mutableSetOf<MediaPlayer>()

    private var mediaPlayer: MediaPlayer? = null
    private var nextMediaPlayer: MediaPlayer? = null
    private var nextPrepared: Boolean = false
    private var nextPreparedIndex: Int = -1
    private var startNextImmediatelyOnPrepared: Boolean = false

    private var playlist: List<String> = emptyList()
    private var trackLabels: List<String> = emptyList()
    private var currentIndex: Int = 0
    private var loopPlaylist: Boolean = false
    private var repeatCurrentTrack: Boolean = false
    private var currentSpeed: Float = 1.0f
    private var completionCounter: Long = 0L
    private var playGeneration: Long = 0L
    private var consecutiveErrors: Int = 0

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun setRepeatCurrentTrack(enabled: Boolean) {
        synchronized(lock) {
            repeatCurrentTrack = enabled
            _state.value = _state.value.copy(repeatCurrentTrack = enabled)
            val activeTag = _state.value.activeTag
            if (activeTag.isNotBlank() && (_state.value.isPlaying || _state.value.isBuffering)) {
                prebufferUpcomingTrackLocked(currentIndex, activeTag, playGeneration)
            }
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.5f)
        synchronized(lock) {
            currentSpeed = clamped
            val mp = mediaPlayer
            if (mp != null) {
                runCatching {
                    if (mp.isPlaying) {
                        mp.playbackParams = mp.playbackParams.setSpeed(clamped)
                    }
                }
            }
            _state.value = _state.value.copy(playbackSpeed = clamped)
        }
    }

    fun playUrls(
        urls: List<String>,
        tag: String,
        loop: Boolean = false,
        labels: List<String> = emptyList()
    ) {
        synchronized(lock) {
            if (urls.isEmpty()) {
                releaseAllPlayersLocked()
                _state.value = AudioPlaybackState(
                    playbackSpeed = currentSpeed,
                    repeatCurrentTrack = repeatCurrentTrack,
                    completedTag = _state.value.completedTag,
                    completionSeq = completionCounter,
                    error = "Qari audio stream ke liye internet connection check karein."
                )
                return
            }
            playGeneration += 1L
            val generation = playGeneration
            releaseAllPlayersLocked()
            playlist = urls
            trackLabels = labels
            currentIndex = 0
            loopPlaylist = loop
            consecutiveErrors = 0
            _state.value = AudioPlaybackState(
                isBuffering = true,
                currentTrackIndex = 0,
                totalTracks = urls.size,
                activeTag = tag,
                playbackSpeed = currentSpeed,
                repeatCurrentTrack = repeatCurrentTrack,
                currentTrackLabel = trackLabels.getOrNull(0).orEmpty(),
                completedTag = "",
                completionSeq = completionCounter
            )
            startTrackLocked(urls[0], trackIdx = 0, tag = tag, generation = generation)
        }
    }

    private fun resolveNextIndexLocked(fromIndex: Int): Int? {
        if (repeatCurrentTrack && playlist.isNotEmpty() && fromIndex in playlist.indices) {
            return fromIndex
        }
        val next = fromIndex + 1
        return when {
            next < playlist.size -> next
            loopPlaylist && playlist.isNotEmpty() -> 0
            else -> null
        }
    }

    private fun buildAudioAttributes(): AudioAttributes =
        AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build()

    private fun applyActiveSpeedLocked(mp: MediaPlayer) {
        if (currentSpeed == 1.0f) return
        runCatching {
            if (mp.isPlaying) {
                mp.playbackParams = mp.playbackParams.setSpeed(currentSpeed)
            }
        }
    }

    private fun attachListenersToActivePlayerLocked(
        player: MediaPlayer,
        tag: String,
        generation: Long
    ) {
        player.setOnCompletionListener { completedPlayer ->
            synchronized(lock) {
                if (generation != playGeneration || completedPlayer !== mediaPlayer) {
                    releaseSinglePlayerLocked(completedPlayer)
                    return@setOnCompletionListener
                }
                releaseSinglePlayerLocked(completedPlayer)
                mediaPlayer = null

                val upcomingIdx = resolveNextIndexLocked(currentIndex)
                if (upcomingIdx == null) {
                    completionCounter += 1
                    releaseAllPlayersLocked()
                    _state.value = AudioPlaybackState(
                        isPlaying = false,
                        isBuffering = false,
                        currentTrackIndex = 0,
                        totalTracks = playlist.size,
                        activeTag = "",
                        playbackSpeed = currentSpeed,
                        repeatCurrentTrack = repeatCurrentTrack,
                        currentTrackLabel = "",
                        completedTag = tag,
                        completionSeq = completionCounter
                    )
                    return@setOnCompletionListener
                }

                currentIndex = upcomingIdx
                val label = trackLabels.getOrNull(upcomingIdx).orEmpty()
                val preparedNext = nextMediaPlayer
                if (preparedNext != null && nextPrepared && nextPreparedIndex == upcomingIdx) {
                    mediaPlayer = preparedNext
                    nextMediaPlayer = null
                    nextPrepared = false
                    nextPreparedIndex = -1
                    startNextImmediatelyOnPrepared = false

                    attachListenersToActivePlayerLocked(preparedNext, tag, generation)
                    runCatching {
                        if (!preparedNext.isPlaying) preparedNext.start()
                        applyActiveSpeedLocked(preparedNext)
                    }
                    consecutiveErrors = 0
                    _state.value = _state.value.copy(
                        isPlaying = true,
                        isBuffering = false,
                        currentTrackIndex = upcomingIdx,
                        totalTracks = playlist.size,
                        activeTag = tag,
                        playbackSpeed = currentSpeed,
                        repeatCurrentTrack = repeatCurrentTrack,
                        currentTrackLabel = label,
                        error = null
                    )
                    prebufferUpcomingTrackLocked(upcomingIdx, tag, generation)
                } else if (preparedNext != null && nextPreparedIndex == upcomingIdx) {
                    mediaPlayer = preparedNext
                    nextMediaPlayer = null
                    nextPrepared = false
                    nextPreparedIndex = -1
                    startNextImmediatelyOnPrepared = true
                    attachListenersToActivePlayerLocked(preparedNext, tag, generation)
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        isBuffering = true,
                        currentTrackIndex = upcomingIdx,
                        totalTracks = playlist.size,
                        activeTag = tag,
                        repeatCurrentTrack = repeatCurrentTrack,
                        currentTrackLabel = label
                    )
                } else {
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        isBuffering = true,
                        currentTrackIndex = upcomingIdx,
                        totalTracks = playlist.size,
                        activeTag = tag,
                        repeatCurrentTrack = repeatCurrentTrack,
                        currentTrackLabel = label
                    )
                    startTrackLocked(playlist[upcomingIdx], upcomingIdx, tag, generation)
                }
            }
        }

        player.setOnErrorListener { errorPlayer, _, _ ->
            synchronized(lock) {
                if (generation != playGeneration || errorPlayer !== mediaPlayer) {
                    releaseSinglePlayerLocked(errorPlayer)
                    return@setOnErrorListener true
                }
                consecutiveErrors += 1
                val fallbackIdx = if (!repeatCurrentTrack && consecutiveErrors < playlist.size) {
                    resolveNextIndexLocked(currentIndex)
                } else null

                if (fallbackIdx != null) {
                    releaseSinglePlayerLocked(errorPlayer)
                    mediaPlayer = null
                    currentIndex = fallbackIdx
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        isBuffering = true,
                        currentTrackIndex = fallbackIdx,
                        currentTrackLabel = trackLabels.getOrNull(fallbackIdx).orEmpty()
                    )
                    startTrackLocked(playlist[fallbackIdx], fallbackIdx, tag, generation)
                    return@setOnErrorListener true
                }

                releaseAllPlayersLocked()
                _state.value = AudioPlaybackState(
                    isPlaying = false,
                    isBuffering = false,
                    activeTag = "",
                    playbackSpeed = currentSpeed,
                    repeatCurrentTrack = repeatCurrentTrack,
                    completionSeq = completionCounter,
                    error = "Audio stream load nahi ho saka. Internet check karein."
                )
                true
            }
        }
    }

    private fun startTrackLocked(url: String, trackIdx: Int, tag: String, generation: Long) {
        releaseAllPlayersLocked()
        val label = trackLabels.getOrNull(trackIdx).orEmpty()
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(buildAudioAttributes())
                setDataSource(url)
                setOnPreparedListener { mp ->
                    synchronized(lock) {
                        if (generation != playGeneration || mp !== mediaPlayer) {
                            releaseSinglePlayerLocked(mp)
                            return@setOnPreparedListener
                        }
                        consecutiveErrors = 0
                        runCatching {
                            if (!mp.isPlaying) mp.start()
                            applyActiveSpeedLocked(mp)
                        }
                        _state.value = _state.value.copy(
                            isPlaying = true,
                            isBuffering = false,
                            currentTrackIndex = trackIdx,
                            totalTracks = playlist.size,
                            activeTag = tag,
                            playbackSpeed = currentSpeed,
                            repeatCurrentTrack = repeatCurrentTrack,
                            currentTrackLabel = label,
                            error = null
                        )
                        prebufferUpcomingTrackLocked(trackIdx, tag, generation)
                    }
                }
                prepareAsync()
            }
            trackedPlayers.add(player)
            attachListenersToActivePlayerLocked(player, tag, generation)
            mediaPlayer = player
        } catch (e: Exception) {
            releaseAllPlayersLocked()
            _state.value = AudioPlaybackState(
                activeTag = "",
                playbackSpeed = currentSpeed,
                repeatCurrentTrack = repeatCurrentTrack,
                completionSeq = completionCounter,
                error = e.localizedMessage ?: "Audio play error"
            )
        }
    }

    private fun prebufferUpcomingTrackLocked(fromIndex: Int, tag: String, generation: Long) {
        val upcomingIdx = resolveNextIndexLocked(fromIndex) ?: return
        if (playlist.size <= 1) return
        releaseNextPlayerOnlyLocked()
        val nextUrl = playlist.getOrNull(upcomingIdx) ?: return
        nextPreparedIndex = upcomingIdx
        nextPrepared = false
        startNextImmediatelyOnPrepared = false
        try {
            val standby = MediaPlayer().apply {
                setAudioAttributes(buildAudioAttributes())
                setDataSource(nextUrl)
                setOnPreparedListener { nmp ->
                    synchronized(lock) {
                        if (generation != playGeneration) {
                            releaseSinglePlayerLocked(nmp)
                            return@setOnPreparedListener
                        }
                        if (startNextImmediatelyOnPrepared && mediaPlayer === nmp) {
                            startNextImmediatelyOnPrepared = false
                            runCatching {
                                if (!nmp.isPlaying) nmp.start()
                                applyActiveSpeedLocked(nmp)
                            }
                            _state.value = _state.value.copy(
                                isPlaying = true,
                                isBuffering = false,
                                currentTrackIndex = upcomingIdx,
                                totalTracks = playlist.size,
                                activeTag = tag,
                                playbackSpeed = currentSpeed,
                                error = null
                            )
                            prebufferUpcomingTrackLocked(upcomingIdx, tag, generation)
                            return@setOnPreparedListener
                        }
                        if (nextMediaPlayer === nmp) {
                            // Remain completely silent in Prepared state until active player finishes.
                            nextPrepared = true
                        } else {
                            releaseSinglePlayerLocked(nmp)
                        }
                    }
                }
                setOnErrorListener { nmp, _, _ ->
                    synchronized(lock) {
                        if (nextMediaPlayer === nmp) {
                            releaseNextPlayerOnlyLocked()
                        } else {
                            releaseSinglePlayerLocked(nmp)
                        }
                        true
                    }
                }
                prepareAsync()
            }
            trackedPlayers.add(standby)
            nextMediaPlayer = standby
        } catch (_: Exception) {
            releaseNextPlayerOnlyLocked()
        }
    }

    fun stop() {
        synchronized(lock) {
            playGeneration += 1L
            playlist = emptyList()
            trackLabels = emptyList()
            currentIndex = 0
            loopPlaylist = false
            consecutiveErrors = 0
            releaseAllPlayersLocked()
            _state.value = AudioPlaybackState(
                playbackSpeed = currentSpeed,
                repeatCurrentTrack = repeatCurrentTrack,
                completedTag = _state.value.completedTag,
                completionSeq = completionCounter
            )
        }
    }

    private fun releaseSinglePlayerLocked(mp: MediaPlayer?) {
        if (mp == null) return
        trackedPlayers.remove(mp)
        runCatching { mp.setOnPreparedListener(null) }
        runCatching { mp.setOnCompletionListener(null) }
        runCatching { mp.setOnErrorListener(null) }
        runCatching { if (mp.isPlaying) mp.stop() }
        runCatching { mp.reset() }
        runCatching { mp.release() }
    }

    private fun releaseNextPlayerOnlyLocked() {
        releaseSinglePlayerLocked(nextMediaPlayer)
        nextMediaPlayer = null
        nextPrepared = false
        nextPreparedIndex = -1
        startNextImmediatelyOnPrepared = false
    }

    private fun releaseAllPlayersLocked() {
        releaseNextPlayerOnlyLocked()
        releaseSinglePlayerLocked(mediaPlayer)
        mediaPlayer = null
        val leftovers = trackedPlayers.toList()
        leftovers.forEach { releaseSinglePlayerLocked(it) }
        trackedPlayers.clear()
    }
}
