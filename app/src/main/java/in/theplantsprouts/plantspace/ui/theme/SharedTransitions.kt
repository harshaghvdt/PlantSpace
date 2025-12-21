package `in`.theplantsprouts.plantspace.ui.theme

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Material 3 Shared Element Transitions for PlantSpace
 * Hero animations between screens
 */

/**
 * Shared transition animation spec for images and profile pictures
 */
fun <T> sharedElementTransitionSpec(): FiniteAnimationSpec<T> = spring(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessLow
)

/**
 * Container transform animation spec
 * For morphing containers between screens
 */
fun containerTransformSpec() = tween<Float>(
    durationMillis = 300,
    easing = FastOutSlowInEasing
)

/**
 * Fade through transition
 * For content switching within the same screen
 */
@Composable
fun FadeThroughTransition(
    visible: Boolean,
    durationMillis: Int = 210,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = tween(
                durationMillis = durationMillis / 2,
                delayMillis = durationMillis / 2,
                easing = LinearOutSlowInEasing
            )
        ) + scaleIn(
            animationSpec = tween(
                durationMillis = durationMillis,
                easing = FastOutSlowInEasing
            ),
            initialScale = 0.92f
        ),
        exit = fadeOut(
            animationSpec = tween(
                durationMillis = durationMillis / 2,
                easing = FastOutLinearInEasing
            )
        )
    ) {
        content()
    }
}

/**
 * Axis transition - For tab switching
 */
@Composable
fun AxisTransition(
    visible: Boolean,
    forward: Boolean = true,
    durationMillis: Int = 300,
    content: @Composable () -> Unit
) {
    val direction = if (forward) 1 else -1
    
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = tween(durationMillis, easing = LinearOutSlowInEasing)
        ) + slideInHorizontally(
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing),
            initialOffsetX = { (it * 0.3f * direction).toInt() }
        ),
        exit = fadeOut(
            animationSpec = tween(durationMillis, easing = FastOutLinearInEasing)
        ) + slideOutHorizontally(
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing),
            targetOffsetX = { (it * -0.3f * direction).toInt() }
        )
    ) {
        content()
    }
}

/**
 * Shared element bounds transform
 * For smooth size and position transitions
 */
fun sharedBoundsTransform() = SizeTransform { initialSize, targetSize ->
    keyframes {
        durationMillis = 500
        initialSize at 0 using FastOutSlowInEasing
        targetSize at 500
    }
}

/**
 * Navigation transition specs for screen-to-screen animations
 */
object NavigationTransitionSpecs {
    /**
     * Enter transition for navigating forward
     */
    fun enterTransition(): EnterTransition = fadeIn(
        animationSpec = tween(300, easing = LinearOutSlowInEasing)
    ) + slideInHorizontally(
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        initialOffsetX = { it / 4 }
    )
    
    /**
     * Exit transition for navigating forward
     */
    fun exitTransition(): ExitTransition = fadeOut(
        animationSpec = tween(300, easing = FastOutLinearInEasing)
    )
    
    /**
     * Pop enter transition (back navigation)
     */
    fun popEnterTransition(): EnterTransition = fadeIn(
        animationSpec = tween(300, easing = LinearOutSlowInEasing)
    )
    
    /**
     * Pop exit transition (back navigation)
     */
    fun popExitTransition(): ExitTransition = fadeOut(
        animationSpec = tween(300, easing = FastOutLinearInEasing)
    ) + slideOutHorizontally(
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        targetOffsetX = { it / 4 }
    )
}

/**
 * Material motion duration tokens
 */
object MotionTokens {
    // Duration scales
    const val DURATION_SHORT_1 = 50
    const val DURATION_SHORT_2 = 100
    const val DURATION_SHORT_3 = 150
    const val DURATION_SHORT_4 = 200
    const val DURATION_MEDIUM_1 = 250
    const val DURATION_MEDIUM_2 = 300
    const val DURATION_MEDIUM_3 = 350
    const val DURATION_MEDIUM_4 = 400
    const val DURATION_LONG_1 = 450
    const val DURATION_LONG_2 = 500
    const val DURATION_LONG_3 = 550
    const val DURATION_LONG_4 = 600
    const val DURATION_EXTRA_LONG_1 = 700
    const val DURATION_EXTRA_LONG_2 = 800
    const val DURATION_EXTRA_LONG_3 = 900
    const val DURATION_EXTRA_LONG_4 = 1000
    
    // Easing curves
    val EASING_STANDARD = FastOutSlowInEasing
    val EASING_STANDARD_ACCELERATE = FastOutLinearInEasing
    val EASING_STANDARD_DECELERATE = LinearOutSlowInEasing
    val EASING_EMPHASIZED = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val EASING_EMPHASIZED_ACCELERATE = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    val EASING_EMPHASIZED_DECELERATE = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val EASING_LEGACY = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
    val EASING_LEGACY_ACCELERATE = CubicBezierEasing(0.4f, 0f, 1f, 1f)
    val EASING_LEGACY_DECELERATE = CubicBezierEasing(0f, 0f, 0.2f, 1f)
}

/**
 * Expand/Collapse transition for lists and cards
 */
@Composable
fun ExpandTransition(
    visible: Boolean,
    durationMillis: Int = 300,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = tween(durationMillis, easing = LinearOutSlowInEasing)
        ) + expandVertically(
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing),
            expandFrom = Alignment.Top
        ),
        exit = fadeOut(
            animationSpec = tween(durationMillis, easing = FastOutLinearInEasing)
        ) + shrinkVertically(
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing),
            shrinkTowards = Alignment.Top
        )
    ) {
        content()
    }
}
