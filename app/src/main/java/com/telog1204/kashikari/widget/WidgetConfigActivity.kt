package com.telog1204.kashikari.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.lifecycle.lifecycleScope
import com.telog1204.kashikari.KashikariApplication
import com.telog1204.kashikari.data.Preset
import com.telog1204.kashikari.domain.RecordType
import com.telog1204.kashikari.domain.WidgetLayout
import com.telog1204.kashikari.ui.components.PresetIconBadge
import com.telog1204.kashikari.ui.components.contentColor
import com.telog1204.kashikari.ui.components.symbol
import com.telog1204.kashikari.ui.theme.AppColors
import com.telog1204.kashikari.ui.theme.KashikariTheme
import com.telog1204.kashikari.ui.theme.isLargeText
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * ウィジェットを置くときの設定画面（設計書 9.2）。大きいときに出すボタンを選ぶ。
 * Android 12 以上では、ウィジェットを長押しして開き直せる。
 */
class WidgetConfigActivity : ComponentActivity() {
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appWidgetId = intent?.extras?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID
        // 「完了」を押さずに閉じたときは、置くのを取りやめる
        setResult(RESULT_CANCELED, resultIntent())
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }
        enableEdgeToEdge()
        val app = application as KashikariApplication
        lifecycleScope.launch {
            val presets = app.presetRepository.presets.first()
            val saved = loadSettings()
            // まだ選んでいないときは、すべてにチェックが入った状態から始める
            val initial = saved.first ?: WidgetLayout.selectedButtons(presets.map { it.id }, null)
                .map { WidgetLayout.key(it) }
                .toSet()
            setContent {
                KashikariTheme {
                    val current by app.presetRepository.presets.collectAsState(presets)
                    WidgetConfigScreen(
                        presets = current,
                        initialSelection = initial,
                        initialTransparency = saved.second,
                        onDone = ::complete,
                    )
                }
            }
        }
    }

    private fun resultIntent() = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)

    /** 保存してある（選んだボタン, 背景の透明度）。選んだボタンは、まだ選んでいなければ null */
    private suspend fun loadSettings(): Pair<Set<String>?, Int> = try {
        val glanceId = GlanceAppWidgetManager(this).getGlanceIdBy(appWidgetId)
        val prefs = getAppWidgetState(this, PreferencesGlanceStateDefinition, glanceId)
        WidgetSelection.read(prefs) to WidgetSelection.readTransparency(prefs)
    } catch (e: IllegalArgumentException) {
        null to 0
    }

    private fun complete(selection: Set<String>, transparency: Int) {
        lifecycleScope.launch {
            try {
                val glanceId = GlanceAppWidgetManager(this@WidgetConfigActivity).getGlanceIdBy(appWidgetId)
                updateAppWidgetState(this@WidgetConfigActivity, glanceId) { prefs ->
                    WidgetSelection.write(prefs, selection, WidgetLayout.clampTransparency(transparency))
                }
                KashikariWidget().update(this@WidgetConfigActivity, glanceId)
                setResult(RESULT_OK, resultIntent())
            } catch (e: IllegalArgumentException) {
                // ウィジェットがもう無い
            }
            finish()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WidgetConfigScreen(
    presets: List<Preset>,
    initialSelection: Set<String>,
    initialTransparency: Int,
    onDone: (selection: Set<String>, transparency: Int) -> Unit,
) {
    val colors = AppColors.current
    var selected by rememberSaveable { mutableStateOf(ArrayList(initialSelection)) }
    var transparency by rememberSaveable { mutableStateOf(initialTransparency) }

    fun toggle(key: String, checked: Boolean) {
        selected = ArrayList(selected.filter { it != key } + if (checked) listOf(key) else emptyList())
    }

    Scaffold(
        containerColor = colors.screenBackground,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "大きいときに出すボタン",
                        maxLines = 1,
                        // 文字が大きいと上の帯に入らないので、1行に入る大きさまで小さくする
                        autoSize = if (isLargeText()) {
                            TextAutoSize.StepBased(
                                minFontSize = 12.sp,
                                maxFontSize = MaterialTheme.typography.titleLarge.fontSize,
                            )
                        } else {
                            null
                        },
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.screenBackground),
            )
        },
        bottomBar = {
            Button(
                onClick = { onDone(selected.toSet(), transparency) },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .heightIn(min = 48.dp),
            ) {
                Text("完了")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "並び順は設定画面の順番です",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            SectionTitle("決まった金額")
            if (presets.isEmpty()) {
                Text(
                    text = "決まった金額のボタンはまだありません",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp),
                )
            } else {
                SectionCard {
                    presets.forEachIndexed { index, preset ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        val key = WidgetLayout.presetKey(preset.id)
                        CheckRow(checked = key in selected, onCheckedChange = { toggle(key, it) }) {
                            PresetIconBadge(color = preset.color, icon = preset.icon, size = 32.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(preset.name, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }

            SectionTitle("種類")
            SectionCard {
                RecordType.entries.forEachIndexed { index, type ->
                    if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    val key = WidgetLayout.typeKey(type)
                    CheckRow(checked = key in selected, onCheckedChange = { toggle(key, it) }) {
                        Text(
                            text = "${type.symbol()} ${type.label}",
                            color = type.contentColor(),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            SectionTitle("背景の透明度")
            SectionCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Slider(
                        value = transparency.toFloat(),
                        onValueChange = { transparency = WidgetLayout.clampTransparency(it.roundToInt()) },
                        valueRange = WidgetLayout.TRANSPARENCY_MIN.toFloat()..WidgetLayout.TRANSPARENCY_MAX.toFloat(),
                        modifier = Modifier
                            .weight(1f)
                            .semantics {
                                contentDescription = "背景の透明度"
                                stateDescription = "$transparency%"
                            },
                    )
                    Spacer(Modifier.width(12.dp))
                    Box(modifier = Modifier.widthIn(min = 56.dp)) {
                        // 見えない「100%」で幅を取っておき、文字が大きくても折り返さず、数字が変わっても幅が動かないようにする
                        Text(
                            text = "${WidgetLayout.TRANSPARENCY_MAX}%",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            modifier = Modifier
                                .alpha(0f)
                                .clearAndSetSemantics {},
                        )
                        Text(
                            text = "$transparency%",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                        )
                    }
                }
                Text(
                    text = "0%で透けず、100%で完全に透明になります",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                )
            }
            Spacer(Modifier.heightIn(min = 8.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 12.dp),
    )
}

@Composable
private fun SectionCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = AppColors.current.card,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        content()
    }
}

@Composable
private fun CheckRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Spacer(Modifier.width(12.dp))
        content()
    }
}
