package `in`.theplantsprouts.plantspace.ui.utils

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Haptic Feedback Manager for premium tactile interactions
 * Provides soft, light, and medium haptic feedback intensities
 */
class HapticFeedbackManager(private val context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    /**
     * Soft vibration for icon taps (10ms)
     */
    fun softHaptic() {
        performHaptic(10, 50)
    }

    /**
     * Light pulse for capsule expansion/collapse (15ms)
     */
    fun lightHaptic() {
        performHaptic(15, 80)
    }

    /**
     * Medium bump for successful tab switches (20ms)
     */
    fun mediumHaptic() {
        performHaptic(20, 120)
    }

    /**
     * Success feedback (pattern: short-short-long)
     */
    fun successHaptic() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val pattern = longArrayOf(0, 10, 30, 10, 30, 40)
            val amplitudes = intArrayOf(0, 50, 0, 60, 0, 100)
            vibrator?.vibrate(
                VibrationEffect.createWaveform(pattern, amplitudes, -1)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(longArrayOf(0, 10, 30, 10, 30, 40), -1)
        }
    }

    private fun performHaptic(durationMs: Long, amplitude: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(
                VibrationEffect.createOneShot(durationMs, amplitude)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(durationMs)
        }
    }
}

/**
 * Remember haptic feedback manager in composables
 */
@Composable
fun rememberHapticFeedback(): HapticFeedbackManager {
    val context = LocalContext.current
    return remember { HapticFeedbackManager(context) }
}
