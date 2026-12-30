package com.reszx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.reszx.app.core.DragEngine
import com.reszx.app.core.Macro
import com.reszx.app.core.Prefs
import com.reszx.app.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DragEngine.mode = Prefs.getMode(this)
        DragEngine.enabled = Prefs.isEnabled(this)
        DragEngine.jitter = Prefs.isJitter(this)
        DragEngine.zoneLeft = Prefs.getZoneLeft(this)
        DragEngine.zoneRight = Prefs.getZoneRight(this)
        DragEngine.zoneX = Prefs.getZoneX(this)
        DragEngine.zoneY = Prefs.getZoneY(this)
        DragEngine.multiTapEnabled = Prefs.isMultiTapEnabled(this)
        Macro.loadFromPrefs(this)

        setContent {
            ReszxTheme {
                var screen by remember { mutableStateOf("home") }
                when (screen) {
                    "home" -> HomeScreen(
                        onOpenTool = { screen = "tool" },
                        onOpenMacro = { screen = "macro" },
                        onOpenZone = { screen = "zone" },
                        onOpenMapping = { screen = "mapping" },
                        onOpenGames = { screen = "games" },
                        onOpenSettings = { screen = "settings" }
                    )
                    "tool" -> ToolScreen(
                        onBack = { screen = "home" },
                        onOpenZone = { screen = "zone" },
                        onOpenMacro = { screen = "macro" },
                        onOpenMapping = { screen = "mapping" }
                    )
                    "macro" -> MacroScreen(onBack = { screen = "home" })
                    "zone" -> ZoneScreen(onBack = { screen = "home" })
                    "mapping" -> MappingScreen(onBack = { screen = "home" })
                    "games" -> GameListScreen(onBack = { screen = "home" })
                    "settings" -> SettingsScreen(onBack = { screen = "home" })
                }
            }
        }
    }
}