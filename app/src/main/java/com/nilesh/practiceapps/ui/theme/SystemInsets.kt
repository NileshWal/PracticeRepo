package com.nilesh.practiceapps.ui.theme

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * GESTURE / 3-BUTTON NAV: the single place that decides how the app avoids the system bars.
 * The app draws edge-to-edge (see [ThemeHost]); screens must use these instead of their own inset code,
 * so behaviour stays identical everywhere. Change it here and every screen follows.
 */
object SystemInsets {
    /** Scaffold level: left/right only (cutout, side nav bar in landscape). Top bars and the phone tab bar add their own top/bottom. */
    val scaffold: WindowInsets
        @Composable get() = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)

    /** Side rail: top and bottom system bars; the sides come from [scaffold]. */
    val rail: WindowInsets
        @Composable get() = WindowInsets.systemBars.only(WindowInsetsSides.Vertical)
}

/**
 * Keeps content above the gesture bar / 3-button bar. Safe to nest: insets already applied by a parent
 * are consumed, so it never pads twice.
 */
@Composable
fun Modifier.aboveNavigationBar(): Modifier =
    windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
