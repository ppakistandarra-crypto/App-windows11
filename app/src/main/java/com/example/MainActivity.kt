package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ThemeMode
import com.example.ui.shell.DesktopSurface
import com.example.ui.theme.NawafizTheme
import com.example.viewmodel.DesktopViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: DesktopViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val windowBrightness by viewModel.windowBrightness.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // Keep system status/nav bar icons readable
            LaunchedEffect(isDark) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }

            // Apply real in-app window brightness when adjusted from Quick Settings
            LaunchedEffect(windowBrightness) {
                if (windowBrightness > 0f) {
                    val params = window.attributes
                    params.screenBrightness = windowBrightness.coerceIn(0.15f, 1f)
                    window.attributes = params
                }
            }

            NawafizTheme(darkTheme = isDark) {
                DesktopSurface(
                    viewModel = viewModel,
                    isDarkResolved = isDark
                )
            }
        }
    }
}
