package com.telog1204.kashikari.ui.input

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.telog1204.kashikari.R
import com.telog1204.kashikari.domain.AmountExpression
import com.telog1204.kashikari.domain.EvalResult
import com.telog1204.kashikari.domain.MemoSuggestions
import com.telog1204.kashikari.domain.MoneyFormat
import com.telog1204.kashikari.domain.RecordDateTime
import com.telog1204.kashikari.ui.components.CalculatorKeypad
import com.telog1204.kashikari.ui.components.TypeSelector
import com.telog1204.kashikari.ui.theme.AppColors
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordInputScreen(viewModel: RecordInputViewModel, onClose: () -> Unit) {
    val colors = AppColors.current
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var keypadVisible by rememberSaveable { mutableStateOf(false) }
    var memoFocused by remember { mutableStateOf(false) }
    val evaluation by remember { derivedStateOf { AmountExpression.evaluate(viewModel.amount) } }
    val stats by viewModel.memoStats.collectAsStateWithLifecycle()
    val suggestions = remember(viewModel.memo, stats) { MemoSuggestions.suggest(viewModel.memo, stats) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    // 編集する記録がほかで削除されていたら、画面を閉じる
    LaunchedEffect(viewModel.missing) { if (viewModel.missing) onClose() }

    // 計算用キーボードが出ているときの「戻る」は、キーボードを閉じるだけにする
    BackHandler(enabled = keypadVisible) { keypadVisible = false }

    Scaffold(
        containerColor = colors.screenBackground,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(painterResource(R.drawable.ic_close), contentDescription = "閉じる")
                    }
                },
                title = { Text(if (viewModel.isEdit) "記録を編集" else "記録する") },
                actions = {
                    TextButton(
                        onClick = { viewModel.save(onClose) },
                        enabled = viewModel.loaded && evaluation is EvalResult.Valid,
                    ) {
                        Text("保存", style = MaterialTheme.typography.titleMedium)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.screenBackground),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TypeSelector(selected = viewModel.type, onSelect = viewModel::selectType)

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AmountField(
                        display = AmountExpression.toDisplay(viewModel.amount),
                        active = keypadVisible,
                        onClick = {
                            focusManager.clearFocus()
                            keyboard?.hide()
                            keypadVisible = true
                        },
                    )
                    ResultLine(evaluation)
                }

                Column {
                    OutlinedTextField(
                        value = viewModel.memo,
                        onValueChange = viewModel::updateMemo,
                        label = { Text("メモ（任意）") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged {
                                memoFocused = it.isFocused
                                if (it.isFocused) keypadVisible = false
                            },
                    )
                    if (memoFocused && suggestions.isNotEmpty()) {
                        SuggestionList(
                            suggestions = suggestions,
                            onSelect = {
                                viewModel.updateMemo(it)
                                focusManager.clearFocus()
                            },
                        )
                    }
                }

                if (viewModel.isEdit) {
                    DateTimeFields(
                        occurredAt = viewModel.occurredAt,
                        onBeforeOpen = {
                            focusManager.clearFocus()
                            keypadVisible = false
                        },
                        onDateChange = viewModel::changeDate,
                        onTimeChange = viewModel::changeTime,
                    )
                    TextButton(
                        onClick = {
                            keypadVisible = false
                            confirmDelete = true
                        },
                        enabled = viewModel.loaded,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(
                            text = "この記録を削除",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
            if (keypadVisible) {
                CalculatorKeypad(onKey = viewModel::press)
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            text = { Text("この記録を削除しますか？") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.delete(onClose)
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("キャンセル") }
            },
        )
    }
}

/** 記録の編集画面の「日時」。日付と時刻を分け、タップで Android 標準の選択ダイアログを開く。 */
@Composable
private fun DateTimeFields(
    occurredAt: Long,
    onBeforeOpen: () -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onTimeChange: (hour: Int, minute: Int) -> Unit,
) {
    val context = LocalContext.current
    val dateTime = RecordDateTime.toZoned(occurredAt, ZoneId.systemDefault())
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "日時",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PickerField(
                text = RecordDateTime.dateLabel(dateTime.toLocalDate()),
                clickLabel = "日付を変更",
                modifier = Modifier.weight(3f),
                onClick = {
                    onBeforeOpen()
                    DatePickerDialog(
                        context,
                        { _, year, month, day -> onDateChange(LocalDate.of(year, month + 1, day)) },
                        dateTime.year,
                        dateTime.monthValue - 1,
                        dateTime.dayOfMonth,
                    ).show()
                },
            )
            PickerField(
                text = RecordDateTime.timeLabel(dateTime.toLocalTime()),
                clickLabel = "時刻を変更",
                modifier = Modifier.weight(2f),
                onClick = {
                    onBeforeOpen()
                    TimePickerDialog(
                        context,
                        { _, hour, minute -> onTimeChange(hour, minute) },
                        dateTime.hour,
                        dateTime.minute,
                        DateFormat.is24HourFormat(context),
                    ).show()
                },
            )
        }
    }
}

@Composable
private fun PickerField(
    text: String,
    clickLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .clickable(onClickLabel = clickLabel, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
    }
}

/** 金額欄。タップすると計算用キーボードを出す（Android 標準のキーボードは出さない）。 */
@Composable
private fun AmountField(display: String, active: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(4.dp)
    val borderColor = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "金額",
            style = MaterialTheme.typography.labelLarge,
            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .clip(shape)
                .border(if (active) 2.dp else 1.dp, borderColor, shape)
                .clickable(onClickLabel = "計算用キーボードを開く", role = Role.Button, onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(
                text = display,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 計算結果。空なら何も出さず、保存できないときは理由を出す。 */
@Composable
private fun ResultLine(evaluation: EvalResult) {
    val (text, color) = when (evaluation) {
        EvalResult.Empty -> "" to MaterialTheme.colorScheme.onSurfaceVariant
        is EvalResult.Valid -> "= ${MoneyFormat.plain(evaluation.amount)}" to MaterialTheme.colorScheme.onSurface
        is EvalResult.Invalid -> evaluation.reason to MaterialTheme.colorScheme.error
    }
    Text(
        text = text,
        color = color,
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.End,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 24.dp),
    )
}

/** メモ欄のすぐ下に出す候補 */
@Composable
private fun SuggestionList(suggestions: List<String>, onSelect: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = AppColors.current.card,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        suggestions.forEachIndexed { index, memo ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = memo,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(memo) }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }
}
