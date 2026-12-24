package com.telog1204.kashikari.ui.quick

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.telog1204.kashikari.KashikariApplication
import com.telog1204.kashikari.TimerLauncher
import com.telog1204.kashikari.ui.components.AmountSheet
import com.telog1204.kashikari.ui.theme.KashikariTheme
import kotlinx.coroutines.delay

/** 取り消しの表示を出しておく時間（約5秒） */
private const val UNDO_VISIBLE_MILLIS = 5_000L

/** タイマーを始められなかったことを伝える時間 */
private const val NOTICE_VISIBLE_MILLIS = 3_000L

/**
 * ウィジェットやショートカットから決まった金額のボタンを押したときに開く、背景が透明な小さな画面。
 * 画面の下だけに記録したことと「取り消し」を出し、約5秒で自動的に閉じる。
 */
class QuickRecordActivity : ComponentActivity() {
    private val viewModel: QuickRecordViewModel by viewModels {
        viewModelFactory {
            initializer {
                val app = application as KashikariApplication
                QuickRecordViewModel(createSavedStateHandle(), app.presetRepository, app.presetRecorder, app.appScope)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KashikariTheme {
                QuickRecordScreen(viewModel = viewModel, onFinish = { finish() })
            }
        }
    }

    companion object {
        fun intent(context: Context, presetId: Long): Intent =
            Intent(context, QuickRecordActivity::class.java)
                // ボタンごとに別の Intent として扱われるよう、data を分ける
                .setData(Uri.parse("kashikari://preset/$presetId"))
                .putExtra(QuickRecordViewModel.KEY_PRESET_ID, presetId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}

@Composable
private fun QuickRecordScreen(viewModel: QuickRecordViewModel, onFinish: () -> Unit) {
    val context = LocalContext.current
    val state = viewModel.uiState
    // 透明な部分をタップしたら閉じる（記録はそのまま残る）
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                if (state !is QuickState.AskAmount && state !is QuickState.Saving) onFinish()
            },
    ) {
        when (state) {
            QuickState.Loading, QuickState.Saving -> Unit

            QuickState.Gone -> LaunchedEffect(Unit) { onFinish() }

            is QuickState.AskAmount -> AmountSheet(
                preset = state.preset,
                onDismiss = { if (viewModel.uiState is QuickState.AskAmount) onFinish() },
                onSave = { result -> viewModel.saveWithAmount(state.preset, result) },
            )

            is QuickState.Recorded -> {
                var message by remember { mutableStateOf(state.message) }
                LaunchedEffect(state.recordId) {
                    if (!viewModel.startTimerOnce(context)) {
                        message = state.message + "\n" + TimerLauncher.FAILED_MESSAGE
                    }
                    delay(UNDO_VISIBLE_MILLIS)
                    onFinish()
                }
                BottomNotice(
                    text = message,
                    actionLabel = "取り消し",
                    onAction = {
                        viewModel.undo(state.recordId)
                        onFinish()
                    },
                )
            }

            QuickState.SavedWithAmount -> {
                var failed by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    if (viewModel.startTimerOnce(context)) {
                        onFinish()
                    } else {
                        failed = true
                        delay(NOTICE_VISIBLE_MILLIS)
                        onFinish()
                    }
                }
                if (failed) BottomNotice(text = TimerLauncher.FAILED_MESSAGE)
            }
        }
    }
}

/** 画面の下だけに出す表示（アプリ内のスナックバーと同じ見た目） */
@Composable
private fun BottomNotice(text: String, actionLabel: String? = null, onAction: () -> Unit = {}) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Snackbar(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(12.dp),
            action = actionLabel?.let {
                {
                    TextButton(onClick = onAction) {
                        Text(it, color = SnackbarDefaults.actionColor)
                    }
                }
            },
        ) {
            Text(text)
        }
    }
}
