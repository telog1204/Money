package com.telog1204.kashikari.ui.settings

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.telog1204.kashikari.KashikariApplication
import com.telog1204.kashikari.ui.preset.PresetEditActivity
import com.telog1204.kashikari.ui.theme.KashikariTheme

class SettingsActivity : ComponentActivity() {
    private val viewModel: SettingsViewModel by viewModels {
        viewModelFactory {
            initializer {
                val app = application as KashikariApplication
                SettingsViewModel(app.presetRepository, app.settingsRepository)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KashikariTheme {
                SettingsScreen(
                    viewModel = viewModel,
                    onBack = { finish() },
                    onOpenPreset = { id -> startActivity(PresetEditActivity.editIntent(this@SettingsActivity, id)) },
                    onAddPreset = { startActivity(PresetEditActivity.addIntent(this@SettingsActivity)) },
                    onOpenShortcuts = {
                        startActivity(Intent(this@SettingsActivity, ShortcutSelectActivity::class.java))
                    },
                )
            }
        }
    }
}
