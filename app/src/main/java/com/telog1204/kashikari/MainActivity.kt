package com.telog1204.kashikari

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.telog1204.kashikari.ui.input.RecordInputActivity
import com.telog1204.kashikari.ui.main.MainScreen
import com.telog1204.kashikari.ui.main.MainViewModel
import com.telog1204.kashikari.ui.settings.SettingsActivity
import com.telog1204.kashikari.ui.theme.KashikariTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        viewModelFactory {
            initializer {
                val app = application as KashikariApplication
                MainViewModel(app.recordRepository, app.presetRepository, app.presetRecorder)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KashikariTheme {
                MainScreen(
                    viewModel = viewModel,
                    onAddRecord = { startActivity(RecordInputActivity.intent(this@MainActivity)) },
                    onOpenRecord = { id -> startActivity(RecordInputActivity.editIntent(this@MainActivity, id)) },
                    onOpenSettings = { startActivity(Intent(this@MainActivity, SettingsActivity::class.java)) },
                )
            }
        }
    }
}
