package com.lumen.browser.browser

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumen.browser.R
import com.lumen.browser.core.UrlDisplay
import com.lumen.browser.core.store.HistoryEntry
import com.lumen.browser.core.store.Shortcut
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.theme.MochiTheme

/**
 * 输入态：点地址栏之后整页切成的搜索页。
 *
 * 四块：顶部搜索框、当前页面卡片、快捷方式网格、最近访问。
 * 是"换一页"，不是"盖一层"——这样键盘弹起来不会挤网页，也不会露半截网页。
 */
@Composable
fun SearchOverlay(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onCancel: () -> Unit,
    shortcuts: List<Shortcut>,
    history: List<HistoryEntry>,
    currentTitle: String,
    currentUrl: String,
    onOpen: (String) -> Unit,
) {
    val cs = MochiTheme.colorScheme
    val pageColor = if (cs.isDark) Color(0xFF14191B) else Color(0xFFF3F6F7)
    val cardColor = if (cs.isDark) Color(0xFF232B2F) else Color(0xFFFFFFFF)
    val lineColor = if (cs.isDark) Color(0xFF333C40) else Color(0xFFE3E9EB)

    val focusRequester = remember { FocusRequester() }
    var field by remember { mutableStateOf(TextFieldValue("")) }

    LaunchedEffect(Unit) {
        field = TextFieldValue(
            text = query,
            selection = TextRange(0, query.length),
        )
        focusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageColor)
            .imePadding(),
    ) {
        // ── ① 搜索框 ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(cardColor)
                    .border(0.8.dp, lineColor, CircleShape)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MochiIonicon(
                    name = "search",
                    size = 18.dp,
                    tint = cs.onSurfaceVariant,
                    contentDescription = null,
                )
                Spacer(Modifier.width(10.dp))
                BasicTextField(
                    value = field,
                    onValueChange = {
                        field = it
                        onQueryChange(it.text)
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = cs.onSurface,
                        fontSize = 15.sp,
                    ),
                    cursorBrush = SolidColor(cs.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                )
                if (field.text.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .clickable {
                                field = TextFieldValue("")
                                onQueryChange("")
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        MochiIonicon(
                            name = "close-circle",
                            size = 18.dp,
                            tint = cs.onSurfaceVariant,
                            contentDescription = null,
                        )
                    }
                }
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.action_cancel),
                style = MaterialTheme.typography.bodyMedium,
                color = cs.primary,
                modifier = Modifier
                    .clickable { onCancel() }
                    .padding(horizontal = 10.dp, vertical = 10.dp),
            )
        }

        if (query.isBlank()) {
            // ── 空白态：当前页卡片 + 快捷方式 + 最近访问 ──
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (currentUrl.isNotBlank()) {
                    item { CurrentPageCard(currentTitle, currentUrl, cardColor, lineColor) }
                }

                item { SectionLabel(stringResource(R.string.search_shortcuts)) }
                item {
                    ShortcutGrid(shortcuts = shortcuts, onOpen = onOpen, cardColor = cardColor, lineColor = lineColor)
                }

                if (history.isNotEmpty()) {
                    item { SectionLabel(stringResource(R.string.start_recent)) }
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(cardColor)
                                .border(0.8.dp, lineColor, RoundedCornerShape(14.dp)),
                        ) {
                            history.take(6).forEachIndexed { index, entry ->
                                if (index > 0) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(start = 48.dp)
                                            .height(0.5.dp)
                                            .background(lineColor),
                                    )
                                }
                                HistoryRow(entry = entry, onClick = { onOpen(entry.url) })
                            }
                        }
                    }
                }
            }
        } else {
            // ── 联想态：历史/书签匹配 + 搜索 ──
            val q = query.trim()
            val matched = history
                .filter { it.title.contains(q, true) || it.url.contains(q, true) }
                .take(6)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 24.dp,
                ),
            ) {
                if (matched.isNotEmpty()) {
                    items(matched) { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpen(entry.url) }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MochiIonicon(
                                name = "time",
                                size = 18.dp,
                                tint = cs.onSurfaceVariant,
                                contentDescription = null,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = entry.title.ifBlank { entry.url },
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = UrlDisplay.mainDomain(entry.url),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSubmit() }
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MochiIonicon(
                            name = "search",
                            size = 18.dp,
                            tint = cs.primary,
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.search_for, q),
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                            color = cs.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
        color = MochiTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
    )
}

@Composable
private fun CurrentPageCard(
    title: String,
    url: String,
    cardColor: Color,
    lineColor: Color,
) {
    val cs = MochiTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(cardColor)
            .border(0.8.dp, lineColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(cs.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            MochiIonicon(
                name = "globe",
                size = 20.dp,
                tint = cs.onSurfaceVariant,
                contentDescription = null,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title.ifBlank { stringResource(R.string.search_loading) },
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = UrlDisplay.mainDomain(url),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = cs.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        MochiIonicon(
            name = "chevron-forward",
            size = 18.dp,
            tint = cs.onSurfaceVariant,
            contentDescription = null,
        )
    }
}

@Composable
private fun ShortcutGrid(
    shortcuts: List<Shortcut>,
    onOpen: (String) -> Unit,
    cardColor: Color,
    lineColor: Color,
) {
    val cs = MochiTheme.colorScheme
    // 固定 5 列：一屏两行刚好 10 个，多余的以后做分页
    val rows = shortcuts.take(9).chunked(5)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { item ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpen(item.url) }
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(cardColor)
                                .border(0.8.dp, lineColor, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = item.iconValue.ifBlank { item.title.take(1) },
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = cs.onSurface,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                // 补齐空位，保持 5 列对齐
                repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun HistoryRow(entry: HistoryEntry, onClick: () -> Unit) {
    val cs = MochiTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MochiIonicon(
            name = "time",
            size = 20.dp,
            tint = cs.onSurfaceVariant,
            contentDescription = null,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = entry.title.ifBlank { entry.url },
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = UrlDisplay.mainDomain(entry.url),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = cs.onSurfaceVariant,
                maxLines = 1,
            )
        }
        MochiIonicon(
            name = "chevron-forward",
            size = 18.dp,
            tint = cs.onSurfaceVariant,
            contentDescription = null,
        )
    }
}
