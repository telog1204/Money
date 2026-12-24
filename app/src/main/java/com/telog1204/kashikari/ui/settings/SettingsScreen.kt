package com.telog1204.kashikari.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.telog1204.kashikari.R
import com.telog1204.kashikari.data.Preset
import com.telog1204.kashikari.domain.NotificationFormat
import com.telog1204.kashikari.domain.PresetFormat
import com.telog1204.kashikari.ui.components.PresetIconBadge
import com.telog1204.kashikari.ui.theme.AppColors
import com.telog1204.kashikari.ui.theme.isLargeText
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/** 一覧の前に置く項目の数（見出し） */
private const val ITEMS_BEFORE_PRESETS = 1

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onOpenPreset: (Long) -> Unit,
    onAddPreset: () -> Unit,
    canNotify: Boolean,
    notificationRefused: Boolean,
    onNotificationEnabledChange: (Boolean) -> Unit,
    onOpenNotificationTiming: () -> Unit,
    onOpenPhoneSettings: () -> Unit,
    onOpenShortcuts: () -> Unit,
) {
    val colors = AppColors.current
    val haptic = LocalHapticFeedback.current
    val saved by viewModel.presets.collectAsStateWithLifecycle()
    val notification by viewModel.notification.collectAsStateWithLifecycle()
    val shortcutSummary by viewModel.shortcutSummary.collectAsStateWithLifecycle()

    // ドラッグ中は画面の中だけで並べ替え、指を離したときに保存する
    var list by remember { mutableStateOf(emptyList<Preset>()) }
    var dragging by remember { mutableStateOf(false) }
    LaunchedEffect(saved, dragging) {
        val current = saved
        if (!dragging && current != null) list = current
    }

    val lazyListState = rememberLazyListState()
    val reorderState = rememberReorderableLazyListState(lazyListState) { from, to ->
        val fromIndex = from.index - ITEMS_BEFORE_PRESETS
        val toIndex = to.index - ITEMS_BEFORE_PRESETS
        if (fromIndex in list.indices && toIndex in list.indices) {
            list = list.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
            haptic.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
        }
    }

    fun move(index: Int, by: Int) {
        val target = index + by
        if (index !in list.indices || target !in list.indices) return
        list = list.toMutableList().apply { add(target, removeAt(index)) }
        viewModel.reorder(list.map { it.id })
    }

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
                title = { Text("設定") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.screenBackground),
            )
        },
    ) { padding ->
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
        ) {
            item(key = "presets-title") {
                SectionTitle("決まった金額のボタン")
            }
            items(list, key = { it.id }) { preset ->
                val index = list.indexOf(preset)
                ReorderableItem(reorderState, key = preset.id) { isDragging ->
                    Surface(
                        color = colors.card,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        shape = sectionShape(isFirst = index == 0, isLast = false),
                        shadowElevation = if (isDragging) 6.dp else 0.dp,
                    ) {
                        Column {
                            if (index > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 104.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                )
                            }
                            PresetRow(
                                preset = preset,
                                onClick = { onOpenPreset(preset.id) },
                                handleModifier = Modifier.draggableHandle(
                                    onDragStarted = {
                                        dragging = true
                                        haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                    },
                                    onDragStopped = {
                                        viewModel.reorder(list.map { it.id })
                                        dragging = false
                                        haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                                    },
                                ),
                                rowModifier = Modifier.semantics {
                                    customActions = buildList {
                                        if (index > 0) add(CustomAccessibilityAction("上へ移動") { move(index, -1); true })
                                        if (index < list.lastIndex) {
                                            add(CustomAccessibilityAction("下へ移動") { move(index, 1); true })
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }
            item(key = "presets-add") {
                Surface(
                    color = colors.card,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = sectionShape(isFirst = list.isEmpty(), isLast = true),
                ) {
                    Column {
                        if (list.isNotEmpty()) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text(
                            text = "＋ ボタンを追加",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onAddPreset)
                                .heightIn(min = 56.dp)
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                        )
                    }
                }
            }
            item(key = "notification-title") {
                SectionTitle("定期通知", topPadding = 24.dp)
            }
            item(key = "notification-card") {
                SettingsCard {
                    val settings = notification ?: return@SettingsCard
                    SwitchRow(
                        title = "残りを通知する",
                        checked = settings.enabled,
                        onCheckedChange = onNotificationEnabledChange,
                    )
                    val problem = when {
                        canNotify -> null
                        settings.enabled -> "スマホの設定で通知がオフになっているため、届きません"
                        notificationRefused -> "通知が許可されていないため、オンにできません"
                        else -> null
                    }
                    if (problem != null) NotificationProblem(problem, onOpenPhoneSettings)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationRow(
                        title = "タイミング",
                        detail = NotificationFormat.timing(settings.timing),
                        onClick = onOpenNotificationTiming,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SwitchRow(
                        title = "0円のときは通知しない",
                        checked = settings.skipZero,
                        onCheckedChange = viewModel::setNotificationSkipZero,
                    )
                }
            }
            item(key = "shortcuts-title") {
                SectionTitle("ショートカット（アイコン長押し）", topPadding = 24.dp)
            }
            item(key = "shortcuts-row") {
                SettingsCard {
                    NavigationRow(title = "表示するボタン", detail = shortcutSummary, onClick = onOpenShortcuts)
                }
            }
        }
    }
}

/** 設定の1つの欄をまとめる白いカード */
@Composable
internal fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = AppColors.current.card,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = sectionShape(isFirst = true, isLast = true),
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

/** 行のどこを押しても切り替わるスイッチ */
@Composable
private fun SwitchRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** 通知を出せない理由と、それを直しに行くボタン */
@Composable
private fun NotificationProblem(message: String, onOpenPhoneSettings: () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            // 画面を見ていなくても、理由が出たことがわかるようにする
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        TextButton(onClick = onOpenPhoneSettings, contentPadding = PaddingValues(vertical = 8.dp)) {
            Text("スマホの設定を開く")
        }
    }
}

/** タップで別の画面を開く行（名前、補足、右向きの矢印） */
@Composable
private fun NavigationRow(title: String, detail: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = maxLinesUnlessLargeText(2),
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            painter = painterResource(R.drawable.ms_chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** 文字が大きいときは「…」で切れやすいので、行数を決めずに折り返して全部出す */
@Composable
@ReadOnlyComposable
private fun maxLinesUnlessLargeText(maxLines: Int): Int = if (isLargeText()) Int.MAX_VALUE else maxLines

@Composable
internal fun SectionTitle(text: String, topPadding: Dp = 8.dp) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = topPadding, bottom = 8.dp),
    )
}

/** 白いカードにまとめて見えるよう、最初と最後の行だけ角を丸くする */
private fun sectionShape(isFirst: Boolean, isLast: Boolean): Shape {
    val r = 12.dp
    return RoundedCornerShape(
        topStart = if (isFirst) r else 0.dp,
        topEnd = if (isFirst) r else 0.dp,
        bottomStart = if (isLast) r else 0.dp,
        bottomEnd = if (isLast) r else 0.dp,
    )
}

@Composable
private fun PresetRow(
    preset: Preset,
    onClick: () -> Unit,
    handleModifier: Modifier,
    rowModifier: Modifier,
) {
    Row(
        modifier = rowModifier
            .fillMaxWidth()
            .clickable(onClickLabel = "編集", onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = {}, modifier = handleModifier) {
            Icon(painterResource(R.drawable.ms_drag_indicator), contentDescription = "並べ替え")
        }
        PresetIconBadge(color = preset.color, icon = preset.icon)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = preset.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = maxLinesUnlessLargeText(1),
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = PresetFormat.settingsDetail(
                    preset.type,
                    preset.amount,
                    preset.askAmountEachTime,
                    preset.timerMinutes,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = maxLinesUnlessLargeText(1),
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            painter = painterResource(R.drawable.ms_chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}
