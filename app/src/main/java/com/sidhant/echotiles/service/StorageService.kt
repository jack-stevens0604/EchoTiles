package com.sidhant.echotiles.service

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import com.sidhant.echotiles.model.SongItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

class StorageService(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeId = MutableStateFlow(getThemeId())
    val themeIdFlow: StateFlow<String> = _themeId.asStateFlow()

    private val _localeCode = MutableStateFlow(getLocaleCode())
    val localeCodeFlow: StateFlow<String?> = _localeCode.asStateFlow()

    private val _hapticEnabled = MutableStateFlow(getHapticEnabled())
    val hapticEnabledFlow: StateFlow<Boolean> = _hapticEnabled.asStateFlow()

    private val _allowMistakes = MutableStateFlow(getAllowMistakes())
    val allowMistakesFlow: StateFlow<Boolean> = _allowMistakes.asStateFlow()

    private val _fastSpeed = MutableStateFlow(getFastSpeed())
    val fastSpeedFlow: StateFlow<Boolean> = _fastSpeed.asStateFlow()

    private val _backgroundImagePath = MutableStateFlow(getBackgroundImagePath())
    val backgroundImagePathFlow: StateFlow<String?> = _backgroundImagePath.asStateFlow()

    fun getBackgroundImagePath(): String? {
        val path = prefs.getString(KEY_BACKGROUND_IMAGE, null) ?: return null
        return if (File(path).exists()) path else null
    }

    fun saveBackgroundImageFromUri(context: Context, uri: Uri): Boolean {
        return try {
            val resolver = context.applicationContext.contentResolver

            // Read dimensions first to compute safe downsampling
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val maxDim = max(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (maxDim / sampleSize > 1920) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val rawBitmap = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return false

            val rotationDegrees = try {
                resolver.openInputStream(uri)?.use { stream ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        val exif = ExifInterface(stream)
                        when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                            else -> 0f
                        }
                    } else {
                        0f
                    }
                } ?: 0f
            } catch (_: Exception) {
                0f
            }

            val finalBitmap = if (rotationDegrees != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true)
                    .also { if (it !== rawBitmap) rawBitmap.recycle() }
            } else {
                rawBitmap
            }

            // Delete previous saved background file if any
            prefs.getString(KEY_BACKGROUND_IMAGE, null)?.let { oldPath ->
                try {
                    File(oldPath).delete()
                } catch (_: Exception) {}
            }

            val outFile = File(context.applicationContext.filesDir, "custom_bg_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            finalBitmap.recycle()

            prefs.edit().putString(KEY_BACKGROUND_IMAGE, outFile.absolutePath).apply()
            _backgroundImagePath.value = outFile.absolutePath
            true
        } catch (_: Exception) {
            false
        }
    }

    fun clearBackgroundImage() {
        prefs.getString(KEY_BACKGROUND_IMAGE, null)?.let { oldPath ->
            try {
                File(oldPath).delete()
            } catch (_: Exception) {}
        }
        prefs.edit().remove(KEY_BACKGROUND_IMAGE).apply()
        _backgroundImagePath.value = null
    }

    fun getThemeId(): String = prefs.getString(KEY_THEME, "amoled") ?: "amoled"

    fun setThemeId(themeId: String) {
        prefs.edit().putString(KEY_THEME, themeId).apply()
        _themeId.value = themeId
    }

    fun getLocaleCode(): String? = prefs.getString(KEY_LOCALE, null)

    fun setLocaleCode(value: String?) {
        prefs.edit().apply {
            if (value == null) remove(KEY_LOCALE) else putString(KEY_LOCALE, value)
        }.apply()
        _localeCode.value = value
    }

    fun getHapticEnabled(): Boolean = prefs.getBoolean(KEY_HAPTIC, true)

    fun setHapticEnabled(value: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTIC, value).apply()
        _hapticEnabled.value = value
    }

    fun getAllowMistakes(): Boolean = prefs.getBoolean(KEY_ALLOW_MISTAKES, false)

    fun setAllowMistakes(value: Boolean) {
        prefs.edit().putBoolean(KEY_ALLOW_MISTAKES, value).apply()
        _allowMistakes.value = value
    }

    fun getFastSpeed(): Boolean = prefs.getBoolean(KEY_FAST_SPEED, false)

    fun setFastSpeed(value: Boolean) {
        prefs.edit().putBoolean(KEY_FAST_SPEED, value).apply()
        _fastSpeed.value = value
    }

    fun getSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND, true)

    fun getHighScore(songId: String): Int = prefs.getInt("high_score_$songId", 0)

    fun setHighScore(songId: String, score: Int) {
        if (score > getHighScore(songId)) {
            prefs.edit().putInt("high_score_$songId", score).apply()
        }
    }

    fun getStars(songId: String): Int = prefs.getInt("stars_$songId", 0)

    fun setStars(songId: String, stars: Int) {
        if (stars > getStars(songId)) {
            prefs.edit().putInt("stars_$songId", stars).apply()
        }
    }

    fun getBestCombo(): Int = prefs.getInt(KEY_BEST_COMBO, 0)

    fun setBestCombo(combo: Int) {
        if (combo > getBestCombo()) {
            prefs.edit().putInt(KEY_BEST_COMBO, combo).apply()
        }
    }

    fun getCustomSongs(): List<SongItem> {
        val raw = prefs.getString(KEY_CUSTOM_SONGS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    add(SongItem.fromJson(array.getJSONObject(i)))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addCustomSong(song: SongItem) {
        val current = getCustomSongs().toMutableList()
        current.add(song)
        saveCustomSongs(current)
    }

    fun removeCustomSong(songId: String) {
        val current = getCustomSongs().filterNot { it.id == songId }
        saveCustomSongs(current)
    }

    private fun saveCustomSongs(songs: List<SongItem>) {
        val array = JSONArray()
        songs.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_CUSTOM_SONGS, array.toString()).apply()
    }

    fun resetHighScores() {
        val editor = prefs.edit()
        for (key in prefs.all.keys) {
            if (key.startsWith("high_score_") || key.startsWith("stars_") || key == KEY_BEST_COMBO) {
                editor.remove(key)
            }
        }
        editor.apply()
    }

    companion object {
        private const val PREFS_NAME = "echo_tiles_prefs"
        private const val KEY_THEME = "theme_id"
        private const val KEY_HAPTIC = "haptic_enabled"
        private const val KEY_ALLOW_MISTAKES = "allow_mistakes"
        private const val KEY_FAST_SPEED = "fast_speed"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_BEST_COMBO = "best_combo"
        private const val KEY_CUSTOM_SONGS = "custom_songs"
        private const val KEY_LOCALE = "locale_code"
        private const val KEY_BACKGROUND_IMAGE = "background_image_path"
    }
}
