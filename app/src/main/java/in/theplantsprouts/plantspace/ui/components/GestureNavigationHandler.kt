package `in`.theplantsprouts.plantspace.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import `in`.theplantsprouts.plantspace.ui.utils.rememberHapticFeedback
import `in`.theplantsprouts.plantspace.ui.utils.rememberSoundFeedback
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Gesture Navigation Handler
 * Enables swipe left/right to navigate between tabs with visual feedback
 */
@Composable
fun GestureNavigationHandler(
    currentTab: String,
    onNavigateToTab: (String) -> Unit,
    tabOrder: List<String> = listOf("Home", "Explore", "Messages", "Profile"),
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val haptic = rememberHapticFeedback()
    val sound = rememberSoundFeedback()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    val offsetAnimatable = remember { Animatable(0f) }
    val scaleAnimatable = remember { Animatable(1f) }
    
    val swipeThreshold = with(density) { 100.dp.toPx() }
    val maxDragDistance = with(density) { 200.dp.toPx() }
    
    LaunchedEffect(isDragging) {
        if (!isDragging && abs(dragOffset) > swipeThreshold) {
            val currentIndex = tabOrder.indexOf(currentTab)
            val targetTab = when {
                dragOffset > 0 && currentIndex > 0 -> {
                    // Swipe right -> previous tab
                    haptic.mediumHaptic()
                    sound.playSwipeSound()
                    tabOrder[currentIndex - 1]
                }
                dragOffset < 0 && currentIndex < tabOrder.size - 1 -> {
                    // Swipe left -> next tab
                    haptic.mediumHaptic()
                    sound.playSwipeSound()
                    tabOrder[currentIndex + 1]
                }
                else -> null
            }
            
            if (targetTab != null) {
                onNavigateToTab(targetTab)
            }
        }
        
        // Animate back to center
        if (!isDragging) {
            launch {
                offsetAnimatable.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            launch {
                scaleAnimatable.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            dragOffset = 0f
        }
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(currentTab, tabOrder) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        isDragging = true
                    },
                    onDragEnd = {
                        isDragging = false
                    },
                    onDragCancel = {
                        isDragging = false
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        val currentIndex = tabOrder.indexOf(currentTab)
                        
                        // Prevent dragging beyond boundaries
                        val canDragRight = currentIndex > 0 && dragAmount > 0
                        val canDragLeft = currentIndex < tabOrder.size - 1 && dragAmount < 0
                        
                        if (canDragRight || canDragLeft) {
                            dragOffset = (dragOffset + dragAmount).coerceIn(
                                -maxDragDistance,
                                maxDragDistance
                            )
                            
                            scope.launch {
                                offsetAnimatable.snapTo(dragOffset * 0.3f)
                                // Subtle scale effect during drag
                                scaleAnimatable.snapTo(
                                    1f - (abs(dragOffset) / maxDragDistance) * 0.05f
                                )
                            }
                            
                            // Light haptic feedback during drag
                            if (abs(dragOffset) > swipeThreshold * 0.5f) {
                                haptic.softHaptic()
                            }
                        }
                    }
                )
            }
            .graphicsLayer {
                translationX = offsetAnimatable.value
                scaleX = scaleAnimatable.value
                scaleY = scaleAnimatable.value
            }
    ) {
        content()
    }
}

/**
 * Navigation tab data
 */
data class NavigationTab(
    val name: String,
    val route: String
)

/**
 * Default navigation tabs
 */
object NavigationTabs {
    val HOME = NavigationTab("Home", "home")
    val EXPLORE = NavigationTab("Explore", "explore")
    val MESSAGES = NavigationTab("Messages", "messages")
    val PROFILE = NavigationTab("Profile", "profile/me")
    
    val mainTabs = listOf(HOME, EXPLORE, MESSAGES, PROFILE)
}
