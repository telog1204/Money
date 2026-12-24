package com.telog1204.kashikari.ui.preset

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.telog1204.kashikari.KashikariApplication
import com.telog1204.kashikari.ui.theme.KashikariTheme

/** ボタンの追加・編集画面 */
class PresetEditActivity : ComponentActivity() {
    private val viewModel: PresetEditViewModel by viewModels {
        viewModelFactory {
            initializer {
                PresetEditViewModel(
                    state = createSavedStateHandle(),
                    repository = (application as KashikariApplication).presetRepository,
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KashikariTheme {
                PresetEditScreen(viewModel = viewModel, onClose = { finish() })
            }
        }
    }

    companion object {
        fun addIntent(context: Context): Intent = Intent(context, PresetEditActivity::class.java)

        fun editIntent(context: Context, presetId: Long): Intent =
            Intent(context, PresetEditActivity::class.java)
                .putExtra(PresetEditViewModel.KEY_PRESET_ID, presetId)
    }
}
