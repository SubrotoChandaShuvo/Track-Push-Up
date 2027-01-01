package com.pushuptracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pushuptracker.ui.navigation.PushUpNavHost
import com.pushuptracker.ui.theme.PushUpTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as PushUpTrackerApp
        setContent {
            val isDarkMode by app.preferencesManager.isDarkMode.collectAsStateWithLifecycle()
            PushUpTrackerTheme(darkTheme = isDarkMode) {
                PushUpNavHost(
                    repository = app.repository,
                    preferencesManager = app.preferencesManager
                )
            }
        }
    }
}
