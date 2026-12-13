package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri

data class LofiTrack(
    val title: String,
    val artist: String,
    val url: String,
    val durationLabel: String
)

object LofiMusicLibrary {
    val tracks = listOf(
        LofiTrack(
            title = "Starlight Lofi Chill",
            artist = "VitalPet Soundscape",
            url = "https://cdn.pixabay.com/download/audio/2022/05/27/audio_1808fbf756.mp3?filename=lofi-study-112191.mp3",
            durationLabel = "2:45"
        ),
        LofiTrack(
            title = "Cosmic Sleep & Calm",
            artist = "Mochi & Nebula",
            url = "https://cdn.pixabay.com/download/audio/2022/01/18/audio_d0a13f69d2.mp3?filename=Lofi-Chิลล์-108253.mp3",
            durationLabel = "3:10"
        ),
        LofiTrack(
            title = "Morning Vitality Waves",
            artist = "Wellness Synth",
            url = "https://cdn.pixabay.com/download/audio/2022/03/15/audio_c8c3653cf2.mp3?filename=lofi-study-floating-in-space-106198.mp3",
            durationLabel = "2:55"
        )
    )
}

class LofiMusicPlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    var currentTrackIndex: Int = 0
        private set

    val currentTrack: LofiTrack
        get() = LofiMusicLibrary.tracks[currentTrackIndex]

    var isPlaying: Boolean = false
        private set

    fun playPause(onStateChanged: (isPlaying: Boolean) -> Unit) {
        try {
            if (mediaPlayer == null) {
                val track = currentTrack
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(context, Uri.parse(track.url))
                    isLooping = true
                    setOnPreparedListener { mp ->
                        mp.start()
                        this@LofiMusicPlayer.isPlaying = true
                        onStateChanged(true)
                    }
                    setOnErrorListener { _, _, _ ->
                        this@LofiMusicPlayer.isPlaying = false
                        onStateChanged(false)
                        true
                    }
                    prepareAsync()
                }
            } else {
                if (mediaPlayer!!.isPlaying) {
                    mediaPlayer!!.pause()
                    isPlaying = false
                    onStateChanged(false)
                } else {
                    mediaPlayer!!.start()
                    isPlaying = true
                    onStateChanged(true)
                }
            }
        } catch (_: Exception) {
            isPlaying = false
            onStateChanged(false)
        }
    }

    fun nextTrack(onStateChanged: (isPlaying: Boolean, track: LofiTrack) -> Unit) {
        stop()
        currentTrackIndex = (currentTrackIndex + 1) % LofiMusicLibrary.tracks.size
        playPause { playing ->
            onStateChanged(playing, currentTrack)
        }
    }

    fun stop() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            isPlaying = false
        } catch (_: Exception) {
        }
    }
}
