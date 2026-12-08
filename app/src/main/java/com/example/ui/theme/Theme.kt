package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val NavyExecutiveLightColorScheme = lightColorScheme(
    primary = NavyExecutivePrimary,
    onPrimary = PureWhite,
    primaryContainer = PremiumBlueTint,
    onPrimaryContainer = NavyExecutivePrimary,
    secondary = PremiumBlueAccent,
    onSecondary = PureWhite,
    secondaryContainer = NeutralGray100,
    onSecondaryContainer = NavyExecutivePrimary,
    tertiary = PremiumBlueMuted,
    onTertiary = PureWhite,
    background = NeutralGray50,
    onBackground = NavyExecutivePrimary,
    surface = PureWhite,
    onSurface = NavyExecutivePrimary,
    surfaceVariant = NeutralGray100,
    onSurfaceVariant = NeutralGray600,
    outline = NeutralGray300,
    outlineVariant = NeutralGray200,
    error = ExecutiveError,
    onError = PureWhite,
    errorContainer = ExecutiveError.copy(alpha = 0.12f),
    onErrorContainer = ExecutiveError
)

private val NavyExecutiveDarkColorScheme = darkColorScheme(
    primary = PremiumBlueAccent,
    onPrimary = PureWhite,
    primaryContainer = NavyExecutiveContainer,
    onPrimaryContainer = PureWhite,
    secondary = PureWhite,
    onSecondary = NavyExecutivePrimary,
    secondaryContainer = NavyExecutiveDarkSurface,
    onSecondaryContainer = PureWhite,
    tertiary = PremiumBlueAccent,
    onTertiary = NavyExecutivePrimary,
    background = NavyExecutivePrimary,
    onBackground = PureWhite,
    surface = NavyExecutiveDarkSurface,
    onSurface = PureWhite,
    surfaceVariant = NavyExecutiveContainer,
    onSurfaceVariant = NeutralGray300,
    outline = NeutralGray600,
    outlineVariant = NeutralGray700,
    error = ExecutiveErrorDark,
    onError = NavyExecutivePrimary,
    errorContainer = ExecutiveErrorDark.copy(alpha = 0.18f),
    onErrorContainer = ExecutiveErrorDark
)

val NavyExecutiveShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

@Composable
fun NavyExecutiveTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NavyExecutiveDarkColorScheme else NavyExecutiveLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = NavyExecutiveShapes,
        content = content
    )
}

@Composable
fun LexIaTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) = NavyExecutiveTheme(darkTheme = darkTheme, content = content)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) = NavyExecutiveTheme(darkTheme = darkTheme, content = content)
