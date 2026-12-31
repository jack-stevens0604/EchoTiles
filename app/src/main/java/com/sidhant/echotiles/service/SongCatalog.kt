package com.sidhant.echotiles.service

import com.sidhant.echotiles.model.SongItem

object SongCatalog {
    fun getSongs(storage: StorageService): List<SongItem> {
        return storage.getCustomSongs().map { song ->
            song.copy(
                highScore = storage.getHighScore(song.id),
                stars = storage.getStars(song.id)
            )
        }
    }
}
