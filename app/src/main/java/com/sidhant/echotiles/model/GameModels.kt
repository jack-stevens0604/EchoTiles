package com.sidhant.echotiles.model

import org.json.JSONObject

enum class GameStatus {
    READY,
    PLAYING,
    PAUSED,
    GAME_OVER,
    VICTORY
}

enum class HitQuality {
    PERFECT,
    GREAT,
    GOOD,
    MISS
}

data class SongItem(
    val id: String,
    val title: String,
    val artist: String,
    val audioSource: String,
    val bpm: Double,
    val notesCount: Int,
    val highScore: Int = 0,
    val stars: Int = 0
) {
    val isCustom: Boolean get() = id.startsWith("custom_")

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("artist", artist)
        put("assetAudio", audioSource)
        put("bpm", bpm)
        put("notesCount", notesCount)
        put("highScore", highScore)
        put("stars", stars)
    }

    companion object {
        fun fromJson(json: JSONObject): SongItem = SongItem(
            id = json.getString("id"),
            title = json.getString("title"),
            artist = json.optString("artist", "Custom"),
            audioSource = json.optString("assetAudio", ""),
            bpm = json.optDouble("bpm", 120.0),
            notesCount = json.optInt("notesCount", 160),
            highScore = json.optInt("highScore", 0),
            stars = json.optInt("stars", 0)
        )
    }
}

class GameTile(
    val id: Int,
    val lane: Int,
    var y: Float,
    val length: Float = 1.0f,
    val isLong: Boolean = false,
    var isHit: Boolean = false,
    var isHolding: Boolean = false,
    var holdProgress: Float = 0.0f,
    var isMissed: Boolean = false,
    val noteIndex: Int = 0
)

data class HitFeedback(
    val quality: HitQuality,
    val x: Float,
    val y: Float,
    val timestampMs: Long
)
