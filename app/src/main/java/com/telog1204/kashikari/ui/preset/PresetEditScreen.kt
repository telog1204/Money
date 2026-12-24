package com.telog1204.kashikari.ui.preset

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.telog1204.kashikari.R
import com.telog1204.kashikari.domain.AmountExpression
import com.telog1204.kashikari.domain.EvalResult
import com.telog1204.kashikari.domain.PresetColor
import com.telog1204.kashikari.domain.PresetIcon
import com.telog1204.kashikari.ui.components.AmountField
import com.telog1204.kashikari.ui.components.CalculatorKeypad
import com.telog1204.kashikari.ui.components.ResultLine
import com.telog1204.kashikari.ui.components.TypeSelector
import com.telog1204.kashikari.ui.components.backgroundColor
import com.telog1204.kashikari.ui.components.contentColor
import com.telog1204.kashikari.ui.components.drawableRes
import com.telog1204.kashikari.ui.theme.AppColors
import com.telog1204.kashikari.ui.theme.isLargeText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetEditScreen(viewModel: PresetEditViewModel, onClose: () -> Unit) {
    val colors = AppColors.current
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var keypadVisible by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val evaluation by remember { derivedStateOf { AmountExpression.evaluate(viewModel.amount) } }

    LaunchedEffect(viewModel.missing) { if (viewModel.missing) onClose() }
    BackHandler(enabled = keypadVisible) { keypadVisible = false }

    val hideKeypadOnFocus = Modifier.onFocusChanged { if (it.isFocused) keypadVisible = false }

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
                title = { Text(if (viewModel.isEdit) "ボタンを編集" else "ボタンを追加") },
                actions = {
                    TextButton(onClick = { viewModel.save(onClose) }, enabled = viewModel.canSave) {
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
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // 1. 名前
                NameField(
                    name = viewModel.name,
                    onNameChange = viewModel::updateName,
                    onDone = { focusManager.clearFocus() },
                    modifier = hideKeypadOnFocus,
                )

                // 2. 種類
                Field("種類") {
                    TypeSelector(selected = viewModel.type, onSelect = viewModel::selectType)
                }

                // 3. 金額
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AmountField(
                        display = AmountExpression.toDisplay(viewModel.amount),
                        active = keypadVisible,
                        enabled = !viewModel.askAmountEachTime,
                        onClick = {
                            focusManager.clearFocus()
                            keyboard?.hide()
                            keypadVisible = true
                        },
                    )
                    if (!viewModel.askAmountEachTime) ResultLine(evaluation)
                    CheckRow(
                        text = "金額を毎回入力する",
                        checked = viewModel.askAmountEachTime,
                        onCheckedChange = {
                            viewModel.changeAskAmountEachTime(it)
                            if (it) keypadVisible = false
                        },
                    )
                }

                // 4. 色
                Field("色") {
                    ColorChoices(selected = viewModel.color, onSelect = viewModel::selectColor)
                }

                // 5. アイコン
                Field("アイコン") {
                    IconChoices(
                        selected = viewModel.icon,
                        color = viewModel.color,
                        onSelect = viewModel::selectIcon,
                    )
                }

                // 6. タイマー
                Field("タイマー") {
                    TimerCard(
                        enabled = viewModel.timerEnabled,
                        minutes = viewModel.timerMinutes,
                        onEnabledChange = {
                            viewModel.changeTimerEnabled(it)
                            keypadVisible = false
                        },
                        onMinutesChange = viewModel::changeTimerMinutes,
                        fieldModifier = hideKeypadOnFocus,
                        onDone = { focusManager.clearFocus() },
                    )
                }

                if (viewModel.isEdit) {
                    TextButton(
                        onClick = {
                            keypadVisible = false
                            confirmDelete = true
                        },
                        enabled = viewModel.loaded,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                    ) {
                        Text(
                            text = "このボタンを削除",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
            if (keypadVisible && !viewModel.askAmountEachTime) {
                CalculatorKeypad(onKey = viewModel::press)
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            text = { Text("このボタンを削除しますか？\nこのボタンで記録した履歴は残ります。") },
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

@Composable
private fun Field(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content()
    }
}

@Composable
private fun NameField(
    name: String,
    onNameChange: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = "名前（記録のメモにもなります）"
    val textField: @Composable (label: (@Composable () -> Unit)?) -> Unit = { innerLabel ->
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = innerLabel,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = modifier.fillMaxWidth(),
        )
    }
    if (isLargeText()) {
        // 文字が大きいと、欄の中では見出しが折り返して読みにくいので、ほかの欄と同じように上に出す
        Field(label) { textField(null) }
    } else {
        textField { Text(label) }
    }
}

@Composable
private fun CheckRow(text: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

/** 8色の丸を横一列に並べる。選んだ色は外側に輪を付ける。 */
@Composable
private fun ColorChoices(selected: PresetColor, onSelect: (PresetColor) -> Unit) {
    val ring = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        PresetColor.entries.forEach { color ->
            val isSelected = color == selected
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(color) })
                    .semantics { contentDescription = color.label },
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .border(2.dp, ring, CircleShape),
                    )
                }
                Box(
                    Modifier
                        .size(36.dp)
                        .background(color.backgroundColor, CircleShape)
                        .border(1.dp, color.contentColor.copy(alpha = 0.3f), CircleShape),
                )
            }
        }
    }
}

/** 8種類のアイコンを横一列に並べる。選んだものは、選んだ色の背景と枠線で示す。 */
@Composable
private fun IconChoices(selected: PresetIcon, color: PresetColor, onSelect: (PresetIcon) -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        PresetIcon.entries.forEach { icon ->
            val isSelected = icon == selected
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(shape)
                    .then(
                        if (isSelected) {
                            Modifier
                                .background(color.backgroundColor)
                                .border(2.dp, color.contentColor, shape)
                        } else {
                            Modifier
                        },
                    )
                    .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(icon) })
                    .semantics { contentDescription = icon.label },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(icon.drawableRes),
                    contentDescription = null,
                    tint = if (isSelected) color.contentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TimerCard(
    enabled: Boolean,
    minutes: String,
    onEnabledChange: (Boolean) -> Unit,
    onMinutesChange: (String) -> Unit,
    fieldModifier: Modifier,
    onDone: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = AppColors.current.card,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = enabled, role = Role.Switch, onValueChange = onEnabledChange)
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "押したときにタイマーを始める",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Switch(checked = enabled, onCheckedChange = null)
        }
        if (enabled) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("時間", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                OutlinedTextField(
                    value = minutes,
                    onValueChange = onMinutesChange,
                    singleLine = true,
                    isError = minutes.isEmpty() || minutes.toIntOrNull() == 0,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onDone() }),
                    modifier = Modifier
                        .width(96.dp)
                        .then(fieldModifier),
                )
                Text("分", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
