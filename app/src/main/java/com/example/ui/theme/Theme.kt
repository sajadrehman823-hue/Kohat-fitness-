package com.example.ui.theme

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
    primary = AthleticOrange,
    secondary = WarmYellowAccent,
    tertiary = NeutralSlate,
    background = BackgroundDark,
    surface = MaterialSurfaceDark,
    onPrimary = TextActiveWhite,
    onSecondary = BackgroundDark,
    onBackground = TextActiveWhite,
    onSurface = TextActiveWhite
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryOrange,
    secondary = SecondaryAccent,
    tertiary = NeutralSlate,
    background = TextActiveWhite,
    surface = TextActiveWhite,
    onPrimary = TextActiveWhite,
    onSecondary = TextActiveWhite,
    onBackground = BackgroundDark,
    onSurface = BackgroundDark
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // disabled by default so the brand Colors stand out beautifully!
    content: @Composable () -> Unit,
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
