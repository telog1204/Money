package com.telog1204.kashikari.ui.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.telog1204.kashikari.KashikariApplication
import com.telog1204.kashikari.notify.BalanceNotification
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

    /** 通知を出せるか。スマホの設定で変えられるので、この画面に戻るたびに確かめる */
    private var canNotify by mutableStateOf(true)

    /** オンにしようとしたが、通知が許可されなかった */
    private var notificationRefused by mutableStateOf(false)

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { turnOnNotificationIfAllowed() }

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
                    canNotify = canNotify,
                    notificationRefused = notificationRefused,
                    onNotificationEnabledChange = ::changeNotificationEnabled,
                    onOpenNotificationTiming = {
                        startActivity(Intent(this@SettingsActivity, NotificationTimingActivity::class.java))
                    },
                    onOpenPhoneSettings = ::openPhoneNotificationSettings,
                    onOpenShortcuts = {
                        startActivity(Intent(this@SettingsActivity, ShortcutSelectActivity::class.java))
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        canNotify = BalanceNotification.canShow(this)
        if (canNotify) notificationRefused = false
    }

    private fun changeNotificationEnabled(enabled: Boolean) {
        if (!enabled) {
            notificationRefused = false
            viewModel.setNotificationEnabled(false)
        } else if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            turnOnNotificationIfAllowed()
        }
    }

    /** 通知を出せるならオンにする。出せないなら、オフのまま理由を表示する */
    private fun turnOnNotificationIfAllowed() {
        canNotify = BalanceNotification.canShow(this)
        notificationRefused = !canNotify
        if (canNotify) viewModel.setNotificationEnabled(true)
    }

    private fun openPhoneNotificationSettings() {
        startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName),
        )
    }
}
