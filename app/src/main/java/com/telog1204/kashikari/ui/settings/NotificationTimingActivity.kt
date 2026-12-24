package com.telog1204.kashikari.ui.settings

import android.app.TimePickerDialog
import android.os.Bundle
import android.text.format.DateFormat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.telog1204.kashikari.KashikariApplication
import com.telog1204.kashikari.R
import com.telog1204.kashikari.domain.NotificationFormat
import com.telog1204.kashikari.domain.NotificationFrequency
import com.telog1204.kashikari.domain.NotificationTiming
import com.telog1204.kashikari.ui.theme.AppColors
import com.telog1204.kashikari.ui.theme.KashikariTheme
import kotlinx.coroutines.launch
import java.time.DayOfWeek

/** 定期通知の頻度と時刻を選ぶ画面（設計書 8章）。変えるとすぐに保存する。 */
class NotificationTimingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as KashikariApplication
        setContent {
            KashikariTheme {
                val settings by app.settingsRepository.notificationSettings.collectAsState(null)
                NotificationTimingScreen(
                    timing = settings?.timing,
                    onChange = { transform ->
                        // 選んですぐに画面を閉じても保存されるよう、アプリ全体のスコープで動かす
                        app.appScope.launch {
                            app.settingsRepository.updateNotification { it.copy(timing = transform(it.timing)) }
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
private fun NotificationTimingScreen(
    timing: NotificationTiming?,
    onChange: ((NotificationTiming) -> NotificationTiming) -> Unit,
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
                title = { Text("タイミング") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.screenBackground),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
        ) {
            if (timing == null) return@Column

            SectionTitle("頻度")
            SettingsCard {
                Column(modifier = Modifier.selectableGroup()) {
                    NotificationFrequency.entries.forEachIndexed { index, frequency ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        FrequencyRow(
                            label = frequency.label,
                            selected = frequency == timing.frequency,
                            onClick = { onChange { it.copy(frequency = frequency) } },
                        )
                    }
                }
            }

            when (timing.frequency) {
                NotificationFrequency.DAILY -> Unit
                NotificationFrequency.WEEKLY -> {
                    SectionTitle("曜日", topPadding = 24.dp)
                    WeekdayPicker(
                        selected = timing.dayOfWeek,
                        onSelect = { day -> onChange { it.copy(dayOfWeek = day) } },
                    )
                }
                NotificationFrequency.MONTHLY -> {
                    SectionTitle("日", topPadding = 24.dp)
                    DayOfMonthPicker(
                        selected = timing.dayOfMonth,
                        onSelect = { day -> onChange { it.copy(dayOfMonth = day) } },
                    )
                }
            }

            SectionTitle("時刻", topPadding = 24.dp)
            SettingsCard {
                TimeRow(timing = timing, onSelect = { hour, minute -> onChange { it.copy(hour = hour, minute = minute) } })
            }
        }
    }
}

@Composable
private fun FrequencyRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

/** 日〜土を横一列に並べ、1つ選ぶ */
@Composable
private fun WeekdayPicker(selected: DayOfWeek, onSelect: (DayOfWeek) -> Unit) {
    SettingsCard {
        Row(modifier = Modifier.padding(8.dp).selectableGroup()) {
            NotificationTiming.WEEKDAYS.forEach { day ->
                ChoiceCell(
                    text = NotificationFormat.shortWeekday(day),
                    description = NotificationFormat.weekday(day),
                    selected = day == selected,
                    onClick = { onSelect(day) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** 1〜28日を7つずつ並べ、その下に「月末」を置いて、1つ選ぶ */
@Composable
private fun DayOfMonthPicker(selected: Int, onSelect: (Int) -> Unit) {
    SettingsCard {
        Column(modifier = Modifier.padding(8.dp).selectableGroup()) {
            NotificationTiming.DAYS_OF_MONTH.chunked(7).forEach { days ->
                Row {
                    days.forEach { day ->
                        ChoiceCell(
                            text = day.toString(),
                            description = NotificationFormat.dayOfMonth(day),
                            selected = day == selected,
                            onClick = { onSelect(day) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            val last = NotificationTiming.LAST_DAY_OF_MONTH
            ChoiceCell(
                text = NotificationFormat.dayOfMonth(last),
                description = NotificationFormat.dayOfMonth(last),
                selected = selected == last,
                onClick = { onSelect(last) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** 曜日や日の1マス。選んだものは丸く塗って示す。 */
@Composable
private fun ChoiceCell(
    text: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .padding(vertical = 2.dp)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(if (selected) scheme.primary else Color.Transparent)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) scheme.onPrimary else scheme.onSurface,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            // 読み上げは「日曜日」のように、マス全体の説明のほうを使う
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

/** 今の時刻を出す行。タップで Android 標準の選択ダイアログを開く。 */
@Composable
private fun TimeRow(timing: NotificationTiming, onSelect: (hour: Int, minute: Int) -> Unit) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "時刻を変更", role = Role.Button) {
                TimePickerDialog(
                    context,
                    { _, hour, minute -> onSelect(hour, minute) },
                    timing.hour,
                    timing.minute,
                    DateFormat.is24HourFormat(context),
                ).show()
            }
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(NotificationFormat.time(timing), style = MaterialTheme.typography.headlineSmall)
    }
}
