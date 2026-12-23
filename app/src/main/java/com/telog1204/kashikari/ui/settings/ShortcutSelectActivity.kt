package com.telog1204.kashikari.ui.settings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.telog1204.kashikari.KashikariApplication
import com.telog1204.kashikari.R
import com.telog1204.kashikari.domain.ShortcutRules
import com.telog1204.kashikari.ui.components.PresetIconBadge
import com.telog1204.kashikari.ui.theme.AppColors
import com.telog1204.kashikari.ui.theme.KashikariTheme
import kotlinx.coroutines.launch

/** ショートカットに出すボタンを、チェックで最大4つ選ぶ画面。チェックを変えるとすぐに保存する。 */
class ShortcutSelectActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as KashikariApplication
        setContent {
            KashikariTheme {
                val presets by app.presetRepository.presets.collectAsState(null)
                val selection by app.settingsRepository.shortcutPresetIds.collectAsState(null)
                val scope = rememberCoroutineScope()
                ShortcutSelectScreen(
                    presets = presets,
                    selection = selection,
                    onToggle = { id, checked ->
                        val list = presets ?: return@ShortcutSelectScreen
                        val current = selection ?: return@ShortcutSelectScreen
                        scope.launch {
                            app.settingsRepository.setShortcutPresetIds(
                                ShortcutRules.toggle(list.map { it.id }, current, id, checked),
                            )
                        }
                    },
                    onBack = { finish() },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShortcutSelectScreen(
    presets: List<com.telog1204.kashikari.data.Preset>?,
    selection: Set<Long>?,
    onToggle: (id: Long, checked: Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val colors = AppColors.current
    Scaffold(
        containerColor = colors.screenBackground,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ms_arrow_back), contentDescription = "戻る")
                    }
                },
                title = { Text("表示するボタン") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.screenBackground),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (presets == null || selection == null) return@Column
            val ids = presets.map { it.id }
            val current = ShortcutRules.effective(ids, selection)
            Text(
                text = "アイコンを長押ししたときに出すボタンを、${ShortcutRules.MAX}つまで選べます（${current.size}/${ShortcutRules.MAX}）。" +
                    "並び順は設定画面の順番です。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (presets.isEmpty()) {
                Text(
                    text = "決まった金額のボタンはまだありません",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
                return@Column
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = colors.card,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                presets.forEachIndexed { index, preset ->
                    if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    val checked = preset.id in current
                    val enabled = ShortcutRules.canCheck(ids, current, preset.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = checked,
                                enabled = enabled,
                                role = Role.Checkbox,
                                onValueChange = { onToggle(preset.id, it) },
                            )
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 16.dp)
                            .alpha(if (enabled) 1f else 0.38f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
                        Spacer(Modifier.width(12.dp))
                        PresetIconBadge(color = preset.color, icon = preset.icon, size = 32.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(preset.name, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
