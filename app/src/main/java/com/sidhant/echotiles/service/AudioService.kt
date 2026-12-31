package com.sidhant.echotiles.service

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri

class AudioService(
    private val context: Context,
    private val storage: StorageService
) {
    private var mediaPlayer: MediaPlayer? = null
    private var currentDurationMs: Int = 0
    private var isPrepared: Boolean = false
    private var onCompleteCallback: (() -> Unit)? = null

    fun playSong(
        audioSource: String,
        onDurationReady: (Int) -> Unit,
        onComplete: () -> Unit,
        onError: (() -> Unit)? = null
    ) {
        stopSong()
        if (audioSource.isBlank()) {
            onError?.invoke()
            return
        }
        if (!storage.getSoundEnabled()) return
        onCompleteCallback = onComplete

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .build()
            )
            setOnCompletionListener {
                onCompleteCallback?.invoke()
            }
            setOnErrorListener { _, _, _ ->
                onError?.invoke()
                true
            }
        }

        try {
            val uri = Uri.parse(audioSource)
            player.setDataSource(context, uri)
            player.prepare()
            currentDurationMs = player.duration.coerceAtLeast(0)
            isPrepared = true
            mediaPlayer = player
            if (currentDurationMs > 0) {
                onDurationReady(currentDurationMs)
            }
            player.start()
        } catch (_: Exception) {
            try {
                player.release()
            } catch (_: Exception) {}
            mediaPlayer = null
            isPrepared = false
            onError?.invoke()
        }
    }

    fun pauseSong() {
        try {
            if (isPrepared && mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        } catch (_: Exception) {}
    }

    fun resumeSong() {
        if (!storage.getSoundEnabled()) return
        try {
            if (isPrepared && mediaPlayer?.isPlaying == false) {
                mediaPlayer?.start()
            }
        } catch (_: Exception) {}
    }

    fun stopSong() {
        onCompleteCallback = null
        val player = mediaPlayer
        mediaPlayer = null
        isPrepared = false
        currentDurationMs = 0
        if (player != null) {
            try {
                if (player.isPlaying) {
                    player.stop()
                }
            } catch (_: Exception) {}
            try {
                player.release()
            } catch (_: Exception) {}
        }
    }

    fun getCurrentPositionMs(): Int {
        return try {
            if (isPrepared) mediaPlayer?.currentPosition ?: 0 else 0
        } catch (_: Exception) {
            0
        }
    }

    fun getDurationMs(): Int = currentDurationMs

    companion object {
        fun getAudioDurationMs(context: Context, uri: Uri): Long? {
            val retriever = MediaMetadataRetriever()
            return try {
                retriever.setDataSource(context, uri)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
            } catch (_: Exception) {
                null
            } finally {
                try {
                    retriever.release()
                } catch (_: Exception) {}
            }
        }
    }
}
