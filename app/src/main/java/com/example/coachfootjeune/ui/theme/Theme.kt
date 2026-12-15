package com.example.coachfootjeune.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Bleu40,
    onPrimary = Blanc,
    primaryContainer = Bleu90,
    onPrimaryContainer = Bleu10,
    inversePrimary = Bleu80,
    secondary = Ardoise,
    onSecondary = Blanc,
    secondaryContainer = Gris10,
    onSecondaryContainer = Encre,
    tertiary = Ambre40,
    onTertiary = Blanc,
    tertiaryContainer = Ambre90,
    onTertiaryContainer = Ambre10,
    error = Rouge40,
    onError = Blanc,
    errorContainer = Rouge90,
    onErrorContainer = Rouge10,
    background = Gris5,
    onBackground = Encre,
    surface = Gris5,
    onSurface = Encre,
    surfaceVariant = Gris10,
    onSurfaceVariant = Gris70,
    surfaceTint = Bleu40,
    inverseSurface = Encre,
    inverseOnSurface = Blanc,
    outline = Gris30,
    outlineVariant = Gris20,
    scrim = Encre,
    surfaceBright = Blanc,
    surfaceDim = Gris10,
    surfaceContainerLowest = Blanc,
    surfaceContainerLow = Blanc,
    surfaceContainer = Blanc,
    surfaceContainerHigh = Gris10,
    surfaceContainerHighest = Gris20,
)

private val DarkColorScheme = darkColorScheme(
    primary = Bleu80,
    onPrimary = Bleu20,
    primaryContainer = Bleu30,
    onPrimaryContainer = Bleu95,
    inversePrimary = Bleu40,
    secondary = NuitTexte,
    onSecondary = NuitFond,
    secondaryContainer = NuitSurface3,
    onSecondaryContainer = NuitTexte,
    tertiary = Ambre80,
    onTertiary = Ambre10,
    tertiaryContainer = Ambre20,
    onTertiaryContainer = Ambre90,
    error = Rouge80,
    onError = Rouge10,
    errorContainer = Rouge20,
    onErrorContainer = Rouge90,
    background = NuitFond,
    onBackground = NuitTexte,
    surface = NuitFond,
    onSurface = NuitTexte,
    surfaceVariant = NuitSurface3,
    onSurfaceVariant = NuitTexte2,
    surfaceTint = Bleu80,
    inverseSurface = NuitTexte,
    inverseOnSurface = NuitFond,
    outline = NuitContour,
    outlineVariant = NuitContour2,
    scrim = NuitFond,
    surfaceBright = NuitSurface4,
    surfaceDim = NuitFond,
    surfaceContainerLowest = NuitFond,
    surfaceContainerLow = NuitSurface,
    surfaceContainer = NuitSurface,
    surfaceContainerHigh = NuitSurface2,
    surfaceContainerHighest = NuitSurface3,
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CoachFootJeuneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
        shapes = AppShapes,
        content = content
    )
}
