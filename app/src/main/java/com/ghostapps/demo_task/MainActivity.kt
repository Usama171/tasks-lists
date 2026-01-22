package com.ghostapps.demo_task

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ghostapps.demo_task.data.preferences.ThemePreferences
import com.ghostapps.demo_task.ui.navigation.NavGraph
import com.ghostapps.demo_task.ui.theme.DemotaskTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var themePreferences: ThemePreferences
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DemotaskTheme(themePreferences = themePreferences) {
                NavGraph(themePreferences = themePreferences)
            }
        }
    }
}
