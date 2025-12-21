package `in`.theplantsprouts.plantspace.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.sin

/**
 * Animation constants and durations
 */
object AnimationConstants {
    // Duration constants
    const val FAST = 150
    const val NORMAL = 300
    const val SLOW = 500
    const val VERY_SLOW = 700
    
    // Spring constants
    val SPRING_DEFAULT = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )
    
    val SPRING_BOUNCY = spring<Float>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMedium
    )
    
    val SPRING_STIFF = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessHigh
    )
}

/**
 * Modifier for press animation - scales down on press
 */
fun Modifier.pressAnimation(
    scale: Float = 0.95f,
    interactionSource: MutableInteractionSource? = null
): Modifier = composed {
    val isPressed by (interactionSource ?: remember { MutableInteractionSource() })
        .collectIsPressedAsState()
    
    val animatedScale by animateFloatAsState(
        targetValue = if (isPressed) scale else 1f,
        animationSpec = AnimationConstants.SPRING_DEFAULT,
        label = "press_scale"
    )
    
    this.scale(animatedScale)
}

/**
 * Modifier for bounce animation on tap
 */
fun Modifier.bounceClick(
    onClick: () -> Unit
): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = AnimationConstants.SPRING_BOUNCY,
        label = "bounce_scale"
    )
    
    this
        .scale(scale)
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    isPressed = true
                    tryAwaitRelease()
                    isPressed = false
                },
                onTap = { onClick() }
            )
        }
}

/**
 * Shimmer effect for loading states
 */
@Composable
fun rememberShimmerAnimation(): Float {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmer by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )
    return shimmer
}

/**
 * Pulse animation for emphasis
 */
@Composable
fun rememberPulseAnimation(): Float {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    return pulse
}

/**
 * Breathing animation for subtle emphasis
 */
@Composable
fun rememberBreathingAnimation(): Float {
    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val breathing by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing_scale"
    )
    return breathing
}

/**
 * Rotation animation
 */
@Composable
fun rememberRotationAnimation(): Float {
    val infiniteTransition = rememberInfiniteTransition(label = "rotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_angle"
    )
    return rotation
}

/**
 * Wave animation for floating effects
 */
@Composable
fun rememberWaveAnimation(): Float {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val wave by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_offset"
    )
    return sin(wave * 2 * Math.PI).toFloat()
}

/**
 * Modifier for floating animation
 */
fun Modifier.floatingAnimation(): Modifier = composed {
    val wave = rememberWaveAnimation()
    this.graphicsLayer {
        translationY = wave * 10f
    }
}

/**
 * Fade in animation for appearing content
 */
@Composable
fun FadeInContent(
    visible: Boolean,
    durationMillis: Int = AnimationConstants.NORMAL,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing)
        ),
        exit = fadeOut(
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing)
        )
    ) {
        content()
    }
}

/**
 * Scale and fade animation for appearing content
 */
@Composable
fun ScaleInContent(
    visible: Boolean,
    durationMillis: Int = AnimationConstants.NORMAL,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing),
            initialScale = 0.8f
        ) + fadeIn(
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing)
        ),
        exit = scaleOut(
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing),
            targetScale = 0.8f
        ) + fadeOut(
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing)
        )
    ) {
        content()
    }
}

/**
 * Slide up animation for appearing content
 */
@Composable
fun SlideUpContent(
    visible: Boolean,
    durationMillis: Int = AnimationConstants.NORMAL,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing),
            initialOffsetY = { it / 2 }
        ) + fadeIn(
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing)
        ),
        exit = slideOutVertically(
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing),
            targetOffsetY = { it / 2 }
        ) + fadeOut(
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing)
        )
    ) {
        content()
    }
}

/**
 * Modifier for hover/elevation animation
 */
fun Modifier.hoverAnimation(
    enabled: Boolean = true,
    elevationDp: Float = 8f
): Modifier = composed {
    var isHovered by remember { mutableStateOf(false) }
    
    val animatedElevation by animateFloatAsState(
        targetValue = if (enabled && isHovered) elevationDp else 0f,
        animationSpec = tween(200),
        label = "hover_elevation"
    )
    
    this.graphicsLayer {
        shadowElevation = animatedElevation
    }
}

/**
 * Modifier for shake animation (error feedback)
 */
fun Modifier.shakeAnimation(trigger: Boolean): Modifier = composed {
    val shake by animateFloatAsState(
        targetValue = if (trigger) 1f else 0f,
        animationSpec = tween(100),
        label = "shake"
    )
    
    this.graphicsLayer {
        translationX = if (trigger) {
            sin(shake * 4 * Math.PI).toFloat() * 10f
        } else {
            0f
        }
    }
}

/**
 * Staggered animation delay calculator
 */
fun staggeredDelay(index: Int, delayPerItem: Int = 50): Int {
    return index * delayPerItem
}

/**
 * Animated counter for numbers
 */
@Composable
fun animateIntAsState(
    targetValue: Int,
    animationSpec: AnimationSpec<Float> = tween(1000)
): State<Int> {
    val animatedValue by animateFloatAsState(
        targetValue = targetValue.toFloat(),
        animationSpec = animationSpec,
        label = "animated_int"
    )
    return remember { derivedStateOf { animatedValue.toInt() } }
}
