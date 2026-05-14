package com.example.kavyakanaja4.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Maroon80,
    secondary = Teal80,
    tertiary = Gold80,
    background = Color(0xFF171312),
    surface = Color(0xFF171312),
    surfaceContainerHigh = Color(0xFF2A2220),
    secondaryContainer = Color(0xFF173C40)
)

private val LightColorScheme = lightColorScheme(
    primary = Maroon40,
    secondary = Teal40,
    tertiary = Gold40,
    background = Color(0xFFFFFBF7),
    surface = Color(0xFFFFFBF7),
    surfaceContainerHigh = Color(0xFFF4E9E1),
    secondaryContainer = Color(0xFFD8F0ED)
)

@Composable
fun Kavyakanaja4Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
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
