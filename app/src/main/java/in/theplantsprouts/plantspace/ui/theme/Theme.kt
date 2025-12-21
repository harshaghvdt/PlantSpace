package `in`.theplantsprouts.plantspace.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat


// Plant-themed Light Color Scheme (Revamped)
private val PlantLightColorScheme = lightColorScheme(
    // Primary - New Tailwind Green (#15803d)
    primary = TailwindLightPrimary,
    onPrimary = Color.White,
    primaryContainer = TailwindLightPrimaryContainer,
    onPrimaryContainer = TailwindLightOnPrimaryContainer,
    
    // Secondary
    secondary = TailwindLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = TailwindLightPrimaryContainer, // Reusing for consistency
    onSecondaryContainer = TailwindLightOnPrimaryContainer,
    
    // Tertiary - Accent
    tertiary = TailwindLightAccent,
    onTertiary = Color.White,
    tertiaryContainer = TailwindLightPrimaryContainer,
    onTertiaryContainer = TailwindLightOnPrimaryContainer,
    
    // Background & Surface
    background = TailwindLightBackground,
    onBackground = TailwindLightOnSurface,
    surface = TailwindLightSurface,
    onSurface = TailwindLightOnSurface,
    surfaceVariant = TailwindLightSurfaceVariant,
    onSurfaceVariant = TailwindLightOnSurfaceVariant,
    
    // Additional colors
    outline = TailwindLightOutline,
    outlineVariant = TailwindLightOutline,
    scrim = Color.Black.copy(alpha = 0.32f),
    inverseSurface = TailwindDarkSurface,
    inverseOnSurface = TailwindDarkOnSurface,
    inversePrimary = TailwindDarkPrimary,
    surfaceTint = TailwindLightPrimary,
    
    // Semantic colors
    error = PlantErrorLight,
    onError = Color.White,
    errorContainer = PlantErrorContainerLight,
    onErrorContainer = PlantErrorLight
)



// Plant-themed Dark Color Scheme (Revamped)
private val PlantDarkColorScheme = darkColorScheme(
    // Primary - Lighter Green for Dark Mode
    primary = TailwindDarkPrimary,
    onPrimary = Color.Black,
    primaryContainer = TailwindDarkPrimaryContainer,
    onPrimaryContainer = TailwindDarkOnPrimaryContainer,
    
    // Secondary
    secondary = TailwindDarkSecondary,
    onSecondary = Color.Black,
    secondaryContainer = TailwindDarkPrimaryContainer,
    onSecondaryContainer = TailwindDarkOnPrimaryContainer,
    
    // Tertiary
    tertiary = TailwindDarkAccent,
    onTertiary = Color.Black,
    tertiaryContainer = TailwindDarkPrimaryContainer,
    onTertiaryContainer = TailwindDarkOnPrimaryContainer,
    
    // Background & Surface
    background = TailwindDarkBackground,
    onBackground = TailwindDarkOnSurface,
    surface = TailwindDarkSurface,
    onSurface = TailwindDarkOnSurface,
    surfaceVariant = TailwindDarkSurfaceVariant,
    onSurfaceVariant = TailwindDarkOnSurfaceVariant,
    
    // Additional colors
    outline = TailwindDarkOutline,
    outlineVariant = TailwindDarkOutline,
    scrim = Color.Black.copy(alpha = 0.5f),
    inverseSurface = TailwindLightSurface,
    inverseOnSurface = TailwindLightOnSurface,
    inversePrimary = TailwindLightPrimary,
    surfaceTint = TailwindDarkPrimary,
    
    // Semantic colors
    error = PlantErrorDark,
    onError = Color.Black,
    errorContainer = PlantErrorContainerDark,
    onErrorContainer = PlantErrorDark
)

@Composable
fun PlantspaceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is enabled by default for Material You support
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> {
            if (darkTheme) PlantDarkColorScheme else PlantLightColorScheme
        }
    }
    
    // Always use PlantShapes
    val shapes = PlantShapes
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = shapes,
        content = content
    )
}