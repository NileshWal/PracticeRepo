package com.nilesh.practiceapps.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import com.nilesh.practiceapps.ui.navigation.PracticeApp
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.nilesh.practiceapps.ui.theme.ThemeHost
import com.nilesh.practiceapps.ui.theme.ThemeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val mode by themeViewModel.mode.collectAsState()
            ThemeHost(this, mode) {
                PracticeApp()
            }
        }
    }
}
