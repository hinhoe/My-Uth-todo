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
    themeStyle: String = "default",
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeStyle) {
        "pink" -> if (darkTheme) {
            darkColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFFEC4899),
                secondary = androidx.compose.ui.graphics.Color(0xFFF472B6),
                tertiary = androidx.compose.ui.graphics.Color(0xFFFB7185),
                background = androidx.compose.ui.graphics.Color(0xFF1A0F14),
                surface = androidx.compose.ui.graphics.Color(0xFF2A1B22)
            )
        } else {
            lightColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFFDB2777),
                secondary = androidx.compose.ui.graphics.Color(0xFFEC4899),
                tertiary = androidx.compose.ui.graphics.Color(0xFFF472B6),
                background = androidx.compose.ui.graphics.Color(0xFFFDF2F8),
                surface = androidx.compose.ui.graphics.Color.White
            )
        }
        "ocean" -> if (darkTheme) {
            darkColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFF00B4D8),
                secondary = androidx.compose.ui.graphics.Color(0xFF90E0EF),
                tertiary = androidx.compose.ui.graphics.Color(0xFF48CAE4),
                background = androidx.compose.ui.graphics.Color(0xFF0B132B),
                surface = androidx.compose.ui.graphics.Color(0xFF1C2541)
            )
        } else {
            lightColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFF0077B6),
                secondary = androidx.compose.ui.graphics.Color(0xFF00B4D8),
                tertiary = androidx.compose.ui.graphics.Color(0xFF90E0EF),
                background = androidx.compose.ui.graphics.Color(0xFFF0F8FF),
                surface = androidx.compose.ui.graphics.Color.White
            )
        }
        "oled" -> darkColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFFBB86FC),
            secondary = androidx.compose.ui.graphics.Color(0xFF03DAC6),
            tertiary = androidx.compose.ui.graphics.Color(0xFFFF7597),
            background = androidx.compose.ui.graphics.Color(0xFF000000),
            surface = androidx.compose.ui.graphics.Color(0xFF121212)
        )
        "rainbow" -> if (darkTheme) {
            darkColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFFFF8906),
                secondary = androidx.compose.ui.graphics.Color(0xFFE53170),
                tertiary = androidx.compose.ui.graphics.Color(0xFF3FB950),
                background = androidx.compose.ui.graphics.Color(0xFF0F0E17),
                surface = androidx.compose.ui.graphics.Color(0xFF1E1B2E)
            )
        } else {
            lightColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFFFF6B6B),
                secondary = androidx.compose.ui.graphics.Color(0xFF4ECDC4),
                tertiary = androidx.compose.ui.graphics.Color(0xFFFFE66D),
                background = androidx.compose.ui.graphics.Color(0xFFFFF8F0),
                surface = androidx.compose.ui.graphics.Color.White
            )
        }
        else -> {
            if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else if (darkTheme) DarkColorScheme else LightColorScheme
        }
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

fun getAppColors(isDarkMode: Boolean, themeStyle: String = "default"): AppColors {
    return when (themeStyle) {
        "pink" -> if (isDarkMode) {
            AppColors(
                background = androidx.compose.ui.graphics.Color(0xFF1A0F14),
                surface = androidx.compose.ui.graphics.Color(0xFF2A1B22),
                textPrimary = androidx.compose.ui.graphics.Color(0xFFFDF2F8),
                textSecondary = androidx.compose.ui.graphics.Color(0xFFF472B6),
                border = androidx.compose.ui.graphics.Color(0xFF4C2738)
            )
        } else {
            AppColors(
                background = androidx.compose.ui.graphics.Color(0xFFFDF2F8),
                surface = androidx.compose.ui.graphics.Color.White,
                textPrimary = androidx.compose.ui.graphics.Color(0xFF831843),
                textSecondary = androidx.compose.ui.graphics.Color(0xFFDB2777),
                border = androidx.compose.ui.graphics.Color(0xFFFBCFE8)
            )
        }
        "ocean" -> if (isDarkMode) {
            AppColors(
                background = androidx.compose.ui.graphics.Color(0xFF0B132B),
                surface = androidx.compose.ui.graphics.Color(0xFF1C2541),
                textPrimary = androidx.compose.ui.graphics.Color(0xFFE0FBFC),
                textSecondary = androidx.compose.ui.graphics.Color(0xFF90E0EF),
                border = androidx.compose.ui.graphics.Color(0xFF3A506B)
            )
        } else {
            AppColors(
                background = androidx.compose.ui.graphics.Color(0xFFF0F8FF),
                surface = androidx.compose.ui.graphics.Color.White,
                textPrimary = androidx.compose.ui.graphics.Color(0xFF03045E),
                textSecondary = androidx.compose.ui.graphics.Color(0xFF0077B6),
                border = androidx.compose.ui.graphics.Color(0xFFADE8F4)
            )
        }
        "oled" -> AppColors(
            background = androidx.compose.ui.graphics.Color(0xFF000000),
            surface = androidx.compose.ui.graphics.Color(0xFF121212),
            textPrimary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
            textSecondary = androidx.compose.ui.graphics.Color(0xFFB0B0B0),
            border = androidx.compose.ui.graphics.Color(0xFF2C2C2C)
        )
        "rainbow" -> if (isDarkMode) {
            AppColors(
                background = androidx.compose.ui.graphics.Color(0xFF0F0E17),
                surface = androidx.compose.ui.graphics.Color(0xFF1E1B2E),
                textPrimary = androidx.compose.ui.graphics.Color(0xFFFFFFFE),
                textSecondary = androidx.compose.ui.graphics.Color(0xFFA7A9BE),
                border = androidx.compose.ui.graphics.Color(0xFF383351)
            )
        } else {
            AppColors(
                background = androidx.compose.ui.graphics.Color(0xFFFFF8F0),
                surface = androidx.compose.ui.graphics.Color.White,
                textPrimary = androidx.compose.ui.graphics.Color(0xFF2B2C34),
                textSecondary = androidx.compose.ui.graphics.Color(0xFF6246EA),
                border = androidx.compose.ui.graphics.Color(0xFFFFD8BE)
            )
        }
        else -> if (isDarkMode) {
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
}