package com.example.pothsheba

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pothsheba.core.storage.AppLanguage
import com.example.pothsheba.core.storage.ThemeMode
import com.example.pothsheba.ui.navigation.PothShebaNavHost
import com.example.pothsheba.ui.theme.PothShebaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as PothShebaApplication).container
        setContent {
            val themeMode by appContainer.sessionManager.themeModeFlow
                .collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
            val appLanguage by appContainer.sessionManager.languageFlow
                .collectAsStateWithLifecycle(initialValue = AppLanguage.ENGLISH)

            PothShebaTheme(
                themeMode = themeMode,
                appLanguage = appLanguage
            ) {
                PothShebaNavHost(container = appContainer)
            }
        }
    }
}
