package com.example.ui.theme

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

// Esquema de Color Azul Marino y Plata Cromada
private val NavyChromeDarkColorScheme = darkColorScheme(
    primary = ChromeSilverBright,               // Textos e iconos principales en plata brillante
    onPrimary = NavyDeepBackground,             // Contenido sobre primario
    primaryContainer = NavyPrimary,             // Contenedor azul marino institucional
    onPrimaryContainer = ChromeSilverBright,    // Texto sobre azul marino
    secondary = ChromeSilverSatin,              // Plata satinada
    onSecondary = NavyDeepBackground,
    secondaryContainer = NavySurfaceContainer,  // Contenedor azul medianoche
    onSecondaryContainer = ChromeSilverBright,
    tertiary = ChromeBlueAccent,                // Acento azul metálico
    onTertiary = NavyDeepBackground,
    background = NavyDeepBackground,            // Fondo azul marino profundo
    onBackground = ChromeSilverBright,
    surface = NavyDarkSurface,                  // Superficie azul marino
    onSurface = ChromeSilverBright,
    surfaceVariant = NavyCard,                  // Tarjetas azul marino
    onSurfaceVariant = ChromeSilverMuted,       // Subtítulos en plata satinada
    outline = ChromeBorder,                     // Bordes en plata cromada
    outlineVariant = ChromeBorderBright,
    error = ChromeError,
    onError = NavyDeepBackground
)

private val NavyChromeLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = ChromeSilverBright,
    primaryContainer = Color(0xFFE2E8F0),       // Plata clara
    onPrimaryContainer = NavyPrimary,
    secondary = Color(0xFF475569),              // Plata oscura
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF1F5F9),
    onSecondaryContainer = NavyPrimary,
    tertiary = Color(0xFF0284C7),
    background = Color(0xFFF8FAFC),             // Plata platino claro
    onBackground = NavyDeepBackground,
    surface = Color.White,
    onSurface = NavyDeepBackground,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF334155),
    outline = Color(0xFF94A3B8),
    error = Color(0xFFDC2626)
)

@Composable
fun LexIaTheme(
    darkTheme: Boolean = true, // Estilo por defecto en Azul Marino y Plata Cromada
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> NavyChromeDarkColorScheme
        else -> NavyChromeLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) = LexIaTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
