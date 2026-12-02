package com.example.data.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import com.example.model.AudioPlaybackState
import com.example.model.Ayah
import com.example.model.DefaultReciters
import com.example.model.Reciter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class QuranAudioPlayer {

    private var mediaPlayer: MediaPlayer? = null
    private var currentPlaylist: List<Ayah> = emptyList()

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun setReciter(reciter: Reciter) {
        val wasPlaying = _state.value.isPlaying
        val surah = _state.value.currentSurahNumber
        val ayah = _state.value.currentAyahInSurah
        _state.update { it.copy(reciter = reciter, errorMessage = null) }
        if (wasPlaying && currentPlaylist.isNotEmpty()) {
            playAyah(surah, ayah, currentPlaylist)
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        _state.update { it.copy(playbackSpeed = speed) }
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.playbackParams = PlaybackParams().setSpeed(speed)
                }
            }
        } catch (_: Exception) {
        }
    }

    fun configureRepeat(enabled: Boolean, startAyah: Int, endAyah: Int, loops: Int) {
        val safeStart = minOf(startAyah, endAyah).coerceAtLeast(1)
        val safeEnd = maxOf(startAyah, endAyah).coerceAtLeast(safeStart)
        _state.update {
            it.copy(
                repeatEnabled = enabled,
                repeatStartAyah = safeStart,
                repeatEndAyah = safeEnd,
                repeatIterationsRemaining = loops.coerceIn(1, 20)
            )
        }
        if (enabled && currentPlaylist.isNotEmpty()) {
            playAyah(_state.value.currentSurahNumber, safeStart, currentPlaylist)
        }
    }

    fun togglePlayPause(playlist: List<Ayah>, surahNumber: Int) {
        if (_state.value.isPlaying) {
            pause()
        } else {
            val targetAyah = if (_state.value.currentSurahNumber == surahNumber) {
                _state.value.currentAyahInSurah
            } else {
                playlist.firstOrNull()?.numberInSurah ?: 1
            }
            playAyah(surahNumber, targetAyah, playlist)
        }
    }

    fun playAyah(surahNumber: Int, ayahInSurah: Int, playlist: List<Ayah>) {
        if (playlist.isEmpty()) return
        currentPlaylist = playlist
        val target = playlist.firstOrNull { it.numberInSurah == ayahInSurah } ?: playlist.first()
        val reciter = _state.value.reciter
        val url = "https://cdn.islamic.network/quran/audio/128/${reciter.cdnFolder}/${target.globalNumber}.mp3"

        releasePlayer()
        _state.update {
            it.copy(
                isPlaying = false,
                isBuffering = true,
                currentSurahNumber = surahNumber,
                currentAyahInSurah = target.numberInSurah,
                currentGlobalAyah = target.globalNumber,
                errorMessage = null
            )
        }

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { player ->
                    try {
                        player.playbackParams = PlaybackParams().setSpeed(_state.value.playbackSpeed)
                    } catch (_: Exception) {
                    }
                    player.start()
                    _state.update { it.copy(isPlaying = true, isBuffering = false) }
                }
                setOnCompletionListener {
                    handleTrackCompleted()
                }
                setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            isBuffering = false,
                            errorMessage = "Audio stream unavailable offline"
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = e.localizedMessage ?: "Audio error"
                )
            }
        }
    }

    private fun handleTrackCompleted() {
        val s = _state.value
        val currentIdx = currentPlaylist.indexOfFirst { it.numberInSurah == s.currentAyahInSurah }
        if (currentIdx == -1) {
            stop()
            return
        }

        if (s.repeatEnabled) {
            if (s.currentAyahInSurah < s.repeatEndAyah) {
                val next = currentPlaylist.getOrNull(currentIdx + 1)
                if (next != null) {
                    playAyah(s.currentSurahNumber, next.numberInSurah, currentPlaylist)
                    return
                }
            } else if (s.repeatIterationsRemaining > 1) {
                _state.update { it.copy(repeatIterationsRemaining = it.repeatIterationsRemaining - 1) }
                playAyah(s.currentSurahNumber, s.repeatStartAyah, currentPlaylist)
                return
            } else {
                _state.update { it.copy(repeatEnabled = false) }
                stop()
                return
            }
        }

        val next = currentPlaylist.getOrNull(currentIdx + 1)
        if (next != null) {
            playAyah(s.currentSurahNumber, next.numberInSurah, currentPlaylist)
        } else {
            stop()
        }
    }

    fun pause() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.pause()
            }
        } catch (_: Exception) {
        }
        _state.update { it.copy(isPlaying = false, isBuffering = false) }
    }

    fun stop() {
        releasePlayer()
        _state.update { it.copy(isPlaying = false, isBuffering = false) }
    }

    fun selectReciterById(id: String) {
        val reciter = DefaultReciters.firstOrNull { it.id == id } ?: DefaultReciters.first()
        _state.update { it.copy(reciter = reciter) }
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.reset()
            mediaPlayer?.release()
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }
    }
}
