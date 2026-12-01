package com.example.my_uth_todo.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun MyuthtodoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

data class AppColors(
    val background: androidx.compose.ui.graphics.Color,
    val surface: androidx.compose.ui.graphics.Color,
    val textPrimary: androidx.compose.ui.graphics.Color,
    val textSecondary: androidx.compose.ui.graphics.Color,
    val border: androidx.compose.ui.graphics.Color
)

fun getAppColors(isDarkMode: Boolean): AppColors {
    return if (isDarkMode) {
        AppColors(
            background = androidx.compose.ui.graphics.Color(0xFF0F172A),
            surface = androidx.compose.ui.graphics.Color(0xFF1E293B),
            textPrimary = androidx.compose.ui.graphics.Color(0xFFF1F5F9),
            textSecondary = androidx.compose.ui.graphics.Color(0xFF94A3B8),
            border = androidx.compose.ui.graphics.Color(0xFF334155)
        )
    } else {
        AppColors(
            background = androidx.compose.ui.graphics.Color(0xFFF8FAFC),
            surface = androidx.compose.ui.graphics.Color.White,
            textPrimary = androidx.compose.ui.graphics.Color(0xFF0F172A),
            textSecondary = androidx.compose.ui.graphics.Color(0xFF64748B),
            border = androidx.compose.ui.graphics.Color(0xFFE2E8F0)
        )
    }
}