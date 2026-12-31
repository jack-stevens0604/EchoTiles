package com.sidhant.echotiles.service

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class Haptics(
    context: Context,
    private val storage: StorageService
) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun light() = pulse(durationMs = 14L, amplitude = 85, predefined = VibrationEffect.EFFECT_TICK)

    fun medium() = pulse(durationMs = 24L, amplitude = 150, predefined = VibrationEffect.EFFECT_CLICK)

    fun heavy() = pulse(durationMs = 60L, amplitude = 255, predefined = VibrationEffect.EFFECT_HEAVY_CLICK)

    fun select() = pulse(durationMs = 10L, amplitude = 70, predefined = VibrationEffect.EFFECT_TICK)

    private fun pulse(durationMs: Long, amplitude: Int, predefined: Int) {
        if (!storage.getHapticEnabled()) return
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vib.vibrate(VibrationEffect.createPredefined(predefined))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        } catch (_: Exception) {
            // Gracefully ignore devices where vibration service is restricted.
        }
    }
}
