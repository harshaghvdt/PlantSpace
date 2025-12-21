package `in`.theplantsprouts.plantspace.ui.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Sound Feedback Manager for premium audio interactions
 * Provides subtle, non-intrusive sound effects
 */
class SoundFeedbackManager(private val context: Context) {
    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<SoundType, Int>()
    
    init {
        initializeSoundPool()
    }
    
    private fun initializeSoundPool() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
            
        soundPool = SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(audioAttributes)
            .build()
        
        // Load sound effects
        // Note: Add actual sound files to res/raw/ directory
        // For now, using system sounds or can be null
    }
    
    /**
     * Soft click for icon taps
     */
    fun playTapSound(volume: Float = 0.3f) {
        playSound(SoundType.TAP, volume)
    }
    
    /**
     * Gentle whoosh for swipe transitions
     */
    fun playSwipeSound(volume: Float = 0.25f) {
        playSound(SoundType.SWIPE, volume)
    }
    
    /**
     * Low chime for menu open or post creation
     */
    fun playChimeSound(volume: Float = 0.4f) {
        playSound(SoundType.CHIME, volume)
    }
    
    private fun playSound(soundType: SoundType, volume: Float) {
        soundIds[soundType]?.let { soundId ->
            soundPool?.play(soundId, volume, volume, 1, 0, 1.0f)
        }
    }
    
    fun release() {
        soundPool?.release()
        soundPool = null
        soundIds.clear()
    }
    
    enum class SoundType {
        TAP, SWIPE, CHIME
    }
}

/**
 * Remember sound feedback manager in composables with automatic cleanup
 */
@Composable
fun rememberSoundFeedback(): SoundFeedbackManager {
    val context = LocalContext.current
    val soundManager = remember { SoundFeedbackManager(context) }
    
    DisposableEffect(Unit) {
        onDispose {
            soundManager.release()
        }
    }
    
    return soundManager
}
