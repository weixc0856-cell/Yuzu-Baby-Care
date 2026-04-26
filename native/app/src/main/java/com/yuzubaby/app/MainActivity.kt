package com.yuzubaby.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.compose.rememberNavController
import com.yuzubaby.app.data.repository.SettingsRepository
import com.yuzubaby.app.ui.YuzuBabyNavHost
import com.yuzubaby.app.ui.theme.YuzuBabyTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val darkMode by settingsRepository.darkMode.collectAsState(initial = "system")

            val effectiveDarkMode = remember(darkMode) {
                when (darkMode) {
                    "on" -> true
                    "off" -> false
                    else -> null
                }
            }

            YuzuBabyTheme(darkMode = effectiveDarkMode) {
                val navController = rememberNavController()
                YuzuBabyNavHost(navController = navController)
            }
        }
    }
}
