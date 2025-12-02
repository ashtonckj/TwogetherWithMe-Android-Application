package com.ashtonckj.twogetherwithme.core.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalAppTheme = compositionLocalOf<AppThemes> {
    error("No AppTheme provided")
}

val AppTheme: AppThemes
    @Composable
    get() = LocalAppTheme.current

@Composable
fun TwogetherWithMeTheme(
    userType: UserType? = null, // null means use default Material colors
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    // Get custom theme if userType is provided
    val customTheme = userType?.let { getAppTheme(it, darkTheme) }

    val colorScheme = when {
        // If we have a custom theme (user logged in), use it
        customTheme != null -> {
            if (darkTheme) {
                darkColorScheme(
                    primary = customTheme.primary,
                    secondary = customTheme.secondary,
                    tertiary = customTheme.accent,
                    background = customTheme.screenBackground,
                    surface = customTheme.cardBackground,
                    error = customTheme.error,
                    onPrimary = Color.White,
                    onSecondary = customTheme.textSecondary,
                    onTertiary = Color.White,
                    onBackground = customTheme.textPrimary,
                    onSurface = customTheme.textPrimary,
                    onError = Color.White
                )
            } else {
                lightColorScheme(
                    primary = customTheme.primary,
                    secondary = customTheme.secondary,
                    tertiary = customTheme.accent,
                    background = customTheme.screenBackground,
                    surface = customTheme.cardBackground,
                    error = customTheme.error,
                    onPrimary = Color.White,
                    onSecondary = customTheme.textSecondary,
                    onTertiary = Color.White,
                    onBackground = customTheme.textPrimary,
                    onSurface = customTheme.textPrimary,
                    onError = Color.White
                )
            }
        }
        // Fallback to your existing logic for login screens, etc.
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkColorScheme()  // Default Material 3 dark
        else -> lightColorScheme()      // Default Material 3 light
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    // Provide custom theme if available
    if (customTheme != null) {
        CompositionLocalProvider(
            LocalAppTheme provides customTheme
        ) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = Typography,
                content = content
            )
        }
    } else {
        // No custom theme, just use Material Theme
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}