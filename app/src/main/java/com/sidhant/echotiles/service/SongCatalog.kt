package com.sidhant.echotiles.service

import com.sidhant.echotiles.model.SongItem

object SongCatalog {
    const val DEFAULT_BRAIN_DANCE_SOURCE = "raw://brain_dance"

    val defaultSongs: List<SongItem> = listOf(
        SongItem(
            id = "default_brain_dance",
            title = "Brain Dance",
            artist = "Kevin MacLeod",
            audioSource = DEFAULT_BRAIN_DANCE_SOURCE,
            bpm = 124.0,
            notesCount = 494
        )
    )

    fun getSongs(storage: StorageService): List<SongItem> {
        val allSongs = defaultSongs + storage.getCustomSongs()
        return allSongs.map { song ->
            song.copy(
                highScore = storage.getHighScore(song.id),
                stars = storage.getStars(song.id)
            )
        }
    }
}
