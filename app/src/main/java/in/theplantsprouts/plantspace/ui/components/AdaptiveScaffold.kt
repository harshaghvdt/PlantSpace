package `in`.theplantsprouts.plantspace.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowWidthSizeClass

/**
 * Adaptive Scaffold for PlantSpace
 * Automatically switches between NavigationBar (phone) and NavigationRail (tablet)
 * based on screen size using Material 3 WindowSizeClass
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdaptiveScaffold(
    currentRoute: String,
    navigationItems: List<NavigationItem>,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    containerColor: Color = MaterialTheme.colorScheme.background,
    contentColor: Color = MaterialTheme.colorScheme.onBackground,
    content: @Composable (PaddingValues) -> Unit
) {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val useNavigationRail = windowSizeClass.windowWidthSizeClass != WindowWidthSizeClass.COMPACT

    if (useNavigationRail) {
        // Tablet/Large Screen Layout with NavigationRail
        Row(modifier = modifier) {
            // Navigation Rail on the left
            PlantNavigationRail(
                items = navigationItems,
                selectedItem = currentRoute,
                onItemSelected = onNavigate,
                modifier = Modifier.fillMaxHeight()
            )
            
            // Main content area
            Scaffold(
                topBar = topBar,
                snackbarHost = snackbarHost,
                floatingActionButton = floatingActionButton,
                floatingActionButtonPosition = floatingActionButtonPosition,
                containerColor = containerColor,
                contentColor = contentColor,
                modifier = Modifier.weight(1f)
            ) { paddingValues ->
                content(paddingValues)
            }
        }
    } else {
        // Phone Layout with Bottom NavigationBar
        Scaffold(
            topBar = topBar,
            bottomBar = {
                PlantBottomNavigation(
                    items = navigationItems,
                    selectedItem = currentRoute,
                    onItemSelected = onNavigate
                )
            },
            snackbarHost = snackbarHost,
            floatingActionButton = floatingActionButton,
            floatingActionButtonPosition = floatingActionButtonPosition,
            containerColor = containerColor,
            contentColor = contentColor,
            modifier = modifier
        ) { paddingValues ->
            content(paddingValues)
        }
    }
}

/**
 * Get current window size class as a string for debugging/logging
 */
@Composable
fun getWindowSizeClassString(): String {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    return when (windowSizeClass.windowWidthSizeClass) {
        WindowWidthSizeClass.COMPACT -> "Compact (Phone)"
        WindowWidthSizeClass.MEDIUM -> "Medium (Tablet/Foldable)"
        WindowWidthSizeClass.EXPANDED -> "Expanded (Large Tablet/Desktop)"
        else -> "Unknown"
    }
}

/**
 * Check if device should use NavigationRail
 */
@Composable
fun shouldUseNavigationRail(): Boolean {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    return windowSizeClass.windowWidthSizeClass != WindowWidthSizeClass.COMPACT
}

/**
 * Check if device is in expanded mode (large tablets/desktop)
 */
@Composable
fun isExpandedScreen(): Boolean {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    return windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.EXPANDED
}

/**
 * Get recommended column count for grid layouts based on screen size
 */
@Composable
fun getAdaptiveColumnCount(): Int {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    return when (windowSizeClass.windowWidthSizeClass) {
        WindowWidthSizeClass.COMPACT -> 2  // Phone: 2 columns
        WindowWidthSizeClass.MEDIUM -> 3   // Tablet: 3 columns
        WindowWidthSizeClass.EXPANDED -> 4 // Large: 4 columns
        else -> 2
    }
}

/**
 * Get adaptive padding based on screen size
 */
@Composable
fun getAdaptivePadding(): PaddingValues {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    return when (windowSizeClass.windowWidthSizeClass) {
        WindowWidthSizeClass.COMPACT -> PaddingValues(horizontal = 16.dp)
        WindowWidthSizeClass.MEDIUM -> PaddingValues(horizontal = 32.dp)
        WindowWidthSizeClass.EXPANDED -> PaddingValues(horizontal = 48.dp)
        else -> PaddingValues(horizontal = 16.dp)
    }
}
