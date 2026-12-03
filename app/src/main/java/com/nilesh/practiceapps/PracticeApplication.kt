package com.nilesh.practiceapps

import android.app.Application
import com.nilesh.practiceapps.ui.theme.ThemePreferences
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PracticeApplication : Application() {
    // Injected only so the saved theme is applied to the XML screen before the first activity starts.
    @Inject lateinit var themePreferences: ThemePreferences
}
