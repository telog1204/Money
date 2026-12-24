package com.telog1204.kashikari.ui.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.telog1204.kashikari.R
import com.telog1204.kashikari.TimerLauncher
import com.telog1204.kashikari.data.Preset
import com.telog1204.kashikari.domain.MoneyFormat
import com.telog1204.kashikari.ui.components.AmountSheet
import com.telog1204.kashikari.ui.components.PresetButton
import com.telog1204.kashikari.ui.components.SignBadge
import com.telog1204.kashikari.ui.components.contentColor
import com.telog1204.kashikari.ui.theme.AppColors
import com.telog1204.kashikari.ui.theme.isLargeText
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.math.BigInteger

/** 記録したときの取り消しの表示を出しておく時間（約5秒） */
private const val UNDO_VISIBLE_MILLIS = 5_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onAddRecord: () -> Unit,
    onOpenRecord: (Long) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val balance by viewModel.balance.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val presets by viewModel.presets.collectAsStateWithLifecycle()
    val colors = AppColors.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // 「金額を毎回入力する」ボタンで開いているボトムシート
    var sheetPresetId by rememberSaveable { mutableStateOf<Long?>(null) }
    val sheetPreset = presets.firstOrNull { it.id == sheetPresetId }

    // ボタンで記録したあと：タイマーを始め、取り消しなどの表示を出す
    LaunchedEffect(viewModel) {
        var snackbarJob: Job? = null
        viewModel.events.collect { event ->
            val timerFailed = event.timerMinutes?.let { !TimerLauncher.start(context, event.timerName, it) } ?: false
            // 前の表示は閉じて、新しい表示に置き換える
            snackbarJob?.cancel()
            snackbarJob = launch {
                when (event) {
                    is PresetEvent.RecordedFixed -> {
                        val message = if (timerFailed) {
                            event.message + "\n" + TimerLauncher.FAILED_MESSAGE
                        } else {
                            event.message
                        }
                        val result = withTimeoutOrNull(UNDO_VISIBLE_MILLIS) {
                            snackbarHostState.showSnackbar(
                                message = message,
                                actionLabel = "取り消し",
                                duration = SnackbarDuration.Indefinite,
                            )
                        }
                        if (result == SnackbarResult.ActionPerformed) viewModel.undo(event.recordId)
                    }

                    is PresetEvent.RecordedWithAmount -> if (timerFailed) {
                        snackbarHostState.showSnackbar(TimerLauncher.FAILED_MESSAGE)
                    }
                }
            }
        }
    }

    fun onPresetClick(preset: Preset) {
        if (preset.askAmountEachTime) sheetPresetId = preset.id else viewModel.recordFixed(preset)
    }
    Scaffold(
        containerColor = colors.screenBackground,
        // 固定の背景色はテーマの配色に含まれず文字色が決まらないため、明示する
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                title = { Text("貸し借り") },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(painterResource(R.drawable.ms_settings), contentDescription = "設定")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.screenBackground),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddRecord,
                icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null) },
                text = { Text("記録") },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                // 右下の記録ボタンに最後の記録が隠れないよう、下を空ける
                bottom = padding.calculateBottomPadding() + 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "balance") { BalanceCard(balance) }
            // ボタンが1つもないときは、見出しごと出さない
            if (presets.isNotEmpty()) {
                item(key = "presets") {
                    PresetSection(presets = presets, onClick = ::onPresetClick)
                }
            }
            item(key = "history-title") {
                Text(
                    text = "履歴",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            val days = history
            when {
                days == null -> Unit
                days.isEmpty() -> item(key = "empty") {
                    Text(
                        text = "まだ記録がありません",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                    )
                }

                else -> days.forEach { day ->
                    item(key = "day-${day.date}") { DaySection(day, onOpenRecord) }
                }
            }
        }
    }

    sheetPreset?.let { preset ->
        AmountSheet(
            preset = preset,
            onDismiss = { sheetPresetId = null },
            onSave = { result -> viewModel.recordWithAmount(preset, result) },
        )
    }
}

/** 決まった金額のボタン。横一列に並べ、横スクロールできる。 */
@Composable
private fun PresetSection(presets: List<Preset>, onClick: (Preset) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "決まった金額",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(presets, key = { it.id }) { preset ->
                PresetButton(preset = preset, onClick = { onClick(preset) })
            }
        }
    }
}

@Composable
private fun BalanceCard(balance: BigInteger?) {
    val colors = AppColors.current
    val amountColor = when (balance?.signum()) {
        1 -> colors.plusContent
        -1 -> colors.minusContent
        else -> Color.Unspecified
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colors.card,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("残り", style = MaterialTheme.typography.titleSmall)
            Text(
                // 読み込みが終わるまでは空にして、「0円」が一瞬見えないようにする（行の高さは変わらない）
                text = balance?.let { MoneyFormat.signed(it) } ?: "",
                color = amountColor,
                fontSize = 48.sp,
                // 1行に入らないときは、文字を小さくして収める
                autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 48.sp),
                maxLines = 1,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun DaySection(day: HistoryDay, onOpenRecord: (Long) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = day.header,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp),
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = AppColors.current.card,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            day.items.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 64.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
                HistoryRow(item, onClick = { onOpenRecord(item.id) })
            }
        }
    }
}

@Composable
private fun HistoryRow(item: HistoryItem, onClick: () -> Unit) {
    // 文字が大きいときは、横に並べるとメモがほとんど入らないので、金額をメモの下の段に出す
    val amountBelow = isLargeText()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "編集", onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SignBadge(item.type)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (amountBelow) HistoryAmount(item, Modifier.align(Alignment.End))
        }
        if (!amountBelow) {
            Spacer(Modifier.width(12.dp))
            HistoryAmount(item)
        }
    }
}

@Composable
private fun HistoryAmount(item: HistoryItem, modifier: Modifier = Modifier) {
    Text(
        text = item.amountText,
        color = item.type.contentColor(),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier,
    )
}
