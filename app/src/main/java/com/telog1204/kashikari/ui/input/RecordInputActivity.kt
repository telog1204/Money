package com.telog1204.kashikari.ui.input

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
import com.telog1204.kashikari.domain.RecordType
import com.telog1204.kashikari.ui.theme.KashikariTheme

/** 入力画面（新しく記録する）と、記録の編集画面 */
class RecordInputActivity : ComponentActivity() {
    private val viewModel: RecordInputViewModel by viewModels {
        viewModelFactory {
            initializer {
                RecordInputViewModel(
                    state = createSavedStateHandle(),
                    repository = (application as KashikariApplication).recordRepository,
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KashikariTheme {
                RecordInputScreen(viewModel = viewModel, onClose = { finish() })
            }
        }
    }

    companion object {
        /** 種類を選んだ状態で開く（ウィジェットの「+ 貸した」「− 借りた」でも使う） */
        fun intent(context: Context, type: RecordType = RecordType.LEND): Intent =
            Intent(context, RecordInputActivity::class.java)
                .putExtra(RecordInputViewModel.KEY_TYPE, type.name)

        /** 記録の編集画面として開く */
        fun editIntent(context: Context, recordId: Long): Intent =
            Intent(context, RecordInputActivity::class.java)
                .putExtra(RecordInputViewModel.KEY_RECORD_ID, recordId)
    }
}
