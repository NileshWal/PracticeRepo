package com.nilesh.practiceapps.ui.theme

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb

private val LightNavScrim = Color.argb(0xE6, 0xFF, 0xFF, 0xFF)
private val DarkNavScrim = Color.argb(0x80, 0x1B, 0x1B, 0x1B)

/**
 * Applies the saved theme choice: the colour scheme, the status and navigation bar icon colours
 * and the window background behind the first frame, so a forced theme never flashes the other one.
 */
@Composable
fun ThemeHost(activity: ComponentActivity, mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    DisposableEffect(activity, dark) {
        // GESTURE / 3-BUTTON NAV: edge-to-edge puts the app behind the system bars. Each screen must apply
        // the insets itself (bars/lists via Material defaults, Modifier.navigationBarsPadding() elsewhere).
        // The nav bar scrim below keeps the bar readable over content, in both light and dark.
        activity.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
            navigationBarStyle = SystemBarStyle.auto(LightNavScrim, DarkNavScrim) { dark },
        )
        onDispose { }
    }
    PracticeAppsTheme(darkTheme = dark) {
        val background = MaterialTheme.colorScheme.background
        SideEffect { activity.window.setBackgroundDrawable(ColorDrawable(background.toArgb())) }
        content()
    }
}
