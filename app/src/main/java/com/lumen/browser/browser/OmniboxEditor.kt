package com.lumen.browser.browser

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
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
import com.lumen.browser.core.search.SearchProvider
import com.lumen.browser.core.search.SuggestProvider
import com.lumen.browser.core.store.Bookmark
import com.lumen.browser.core.store.HistoryEntry
import com.lumen.browser.core.store.Shortcut
import kotlinx.coroutines.delay
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.theme.MochiTheme

/**
 * 输入态（第 2 层）。
 *
 * 关键区别（rc1 的错）：**这不是换一页，是盖一层**。
 * 网页还在原位、只是被压暗 32%，地址栏原地长大，联想在它下面展开。
 * 提交或取消都退回原位，不会出现"点顶部链接，网页就没了"。
 *
 * 不过这层只负责画；什么时候开、提交去哪，都由 [BrowserScreen] 决定。
 */
@Composable
fun OmniboxEditor(
    initialQuery: String,
    engine: SearchProvider,
    bookmarks: List<Bookmark>,
    shortcuts: List<Shortcut>,
    history: List<HistoryEntry>,
    currentTitle: String,
    currentUrl: String,
    onSubmit: (String) -> Unit,
    onCancel: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val cs = MochiTheme.colorScheme
    val pageCard = if (cs.isDark) Color(0xFF232B2F) else Color.White
    val line = if (cs.isDark) Color(0xFF333C40) else Color(0xFFE3E9EB)

    // 出现：从 0.94 放大到 1、往下 8dp 落到位；消失反过来，原路缩回。
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(220, easing = FastOutSlowInEasing)) }
    var closing by remember { mutableStateOf(false) }
    LaunchedEffect(closing) {
        if (closing) {
            appear.animateTo(0f, tween(140))
            onCancel()
        }
    }

    val focusRequester = remember { FocusRequester() }
    var field by remember {
        mutableStateOf(TextFieldValue(text = initialQuery, selection = TextRange(0, initialQuery.length)))
    }
    var composing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    val query = field.text
    var net by remember { mutableStateOf<List<String>>(emptyList()) }
    // 300ms 防抖：输入法组词中不发请求，词落定后才打
    LaunchedEffect(query, composing) {
        if (query.isBlank() || composing) {
            net = emptyList()
            return@LaunchedEffect
        }
        delay(300)
        net = SuggestProvider.suggest(engine, query)
    }

    fun submit(text: String) {
        if (closing) return
        closing = true
        onSubmit(text)
    }

    Box(Modifier.fillMaxSize()) {
        // 压暗但不遮没：网页要还看得见，这是"动机在原地"的视觉依据
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.32f))
                .clickable(interactionSource = null, indication = null) { closing = true },
        )

        Column(
            Modifier
                .fillMaxSize()
                .imePadding()
                .graphicsLayer {
                    alpha = appear.value
                    translationY = (1f - appear.value) * 24.dp.toPx()
                },
        ) {
            // ── ① 输入框：48dp 胶囊，跟顶栏同一条基线 ──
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
                        .background(pageCard)
                        .border(0.8.dp, line, CircleShape)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MochiIonicon(
                        name = "search",
                        size = 17.dp,
                        tint = cs.onSurfaceVariant,
                        contentDescription = null,
                    )
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = field,
                        onValueChange = {
                            field = it
                            composing = it.composition != null
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = cs.onSurface,
                            fontSize = 15.sp,
                        ),
                        cursorBrush = SolidColor(cs.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { submit(field.text) }),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester),
                    )
                    if (query.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .clickable {
                                    field = TextFieldValue("")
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
                Text(
                    text = stringResource(R.string.action_cancel),
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.primary,
                    modifier = Modifier
                        .clickable { closing = true }
                        .padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                )
            }

            // ── ② 下面的内容：一张浮在压暗层上的卡片，边界清楚 ──
            if (query.isBlank()) {
                BlankState(
                    cardColor = pageCard,
                    lineColor = line,
                    currentTitle = currentTitle,
                    currentUrl = currentUrl,
                    shortcuts = shortcuts,
                    history = history,
                    onOpenUrl = { closing = true; onOpenUrl(it) },
                )
            } else {
                SuggestList(
                    query = query.trim(),
                    cardColor = pageCard,
                    lineColor = line,
                    history = history.filter {
                        it.title.contains(query.trim(), true) || it.url.contains(query.trim(), true)
                    }.take(3),
                    bookmarks = bookmarks.filter {
                        it.title.contains(query.trim(), true) || it.url.contains(query.trim(), true)
                    }.take(2),
                    net = net,
                    onPickHistory = { closing = true; onOpenUrl(it) },
                    onPickText = { submit(it) },
                )
            }
        }
    }
}

// ───────────────────────── 空白态 ─────────────────────────

@Composable
private fun BlankState(
    cardColor: Color,
    lineColor: Color,
    currentTitle: String,
    currentUrl: String,
    shortcuts: List<Shortcut>,
    history: List<HistoryEntry>,
    onOpenUrl: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (currentUrl.isNotBlank()) {
            item { CurrentPageCard(currentTitle, currentUrl, cardColor, lineColor) }
        }
        if (shortcuts.isNotEmpty()) {
            item {
                Column {
                    SectionLabel(stringResource(R.string.search_shortcuts))
                    Spacer(Modifier.height(10.dp))
                    ShortcutGrid(shortcuts, onOpenUrl, cardColor, lineColor)
                }
            }
        }
        if (history.isNotEmpty()) {
            item {
                Column {
                    SectionLabel(stringResource(R.string.start_recent))
                    Spacer(Modifier.height(10.dp))
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(cardColor)
                            .border(0.8.dp, lineColor, RoundedCornerShape(14.dp)),
                    ) {
                        history.take(5).forEachIndexed { index, entry ->
                            if (index > 0) Hairline(lineColor, start = 44.dp)
                            HistoryRow(entry) { onOpenUrl(entry.url) }
                        }
                    }
                }
            }
        }
    }
}

// ───────────────────────── 联想态 ─────────────────────────

/**
 * 三段混排：书签/历史（带来源图标）在前，引擎联想在中，最后一条永远是「搜索 xxx」。
 * 这是 iOS Safari / Eddy / Via 的通用排法——用户不用学，照直觉点。
 */
@Composable
private fun SuggestList(
    query: String,
    cardColor: Color,
    lineColor: Color,
    history: List<HistoryEntry>,
    bookmarks: List<Bookmark>,
    net: List<String>,
    onPickHistory: (String) -> Unit,
    onPickText: (String) -> Unit,
) {
    val cs = MochiTheme.colorScheme

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .shadow(18.dp, RoundedCornerShape(14.dp), clip = false)
                    .clip(RoundedCornerShape(14.dp))
                    .background(cardColor)
                    .border(0.8.dp, lineColor, RoundedCornerShape(14.dp)),
            ) {
                // 全部合成一条清单再画，分隔线只在"前一条存在"时出现
                val rows = buildList {
                    bookmarks.forEach { bm ->
                        add(
                            SuggestRow(
                                icon = "bookmark",
                                tint = cs.primary,
                                title = bm.title.ifBlank { bm.url },
                                subtitle = UrlDisplay.mainDomain(bm.url),
                                url = bm.url,
                            ),
                        )
                    }
                    history.forEach { entry ->
                        add(
                            SuggestRow(
                                icon = "time",
                                tint = cs.onSurfaceVariant,
                                title = entry.title.ifBlank { entry.url },
                                subtitle = UrlDisplay.mainDomain(entry.url),
                                url = entry.url,
                            ),
                        )
                    }
                    net.forEach { text ->
                        add(
                            SuggestRow(
                                icon = "search",
                                tint = cs.onSurfaceVariant,
                                title = text,
                                subtitle = null,
                                url = null,
                            ),
                        )
                    }
                }

                rows.forEachIndexed { index, row ->
                    if (index > 0) Hairline(lineColor, start = 44.dp)
                    ResultRow(
                        icon = row.icon,
                        title = row.title,
                        subtitle = row.subtitle,
                        tint = row.tint,
                    ) {
                        if (row.url != null) onPickHistory(row.url) else onPickText(row.title)
                    }
                }

                // 出口：直接拿原词去搜
                if (rows.isNotEmpty()) Hairline(lineColor, start = 44.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clickable { onPickText(query) }
                        .padding(horizontal = 14.dp),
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
                        text = stringResource(R.string.search_for, query),
                        fontSize = 15.sp,
                        color = cs.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** 一条联想：带 url 的是历史/书签（点了直接进），不带的是引擎候选（点了拿词去搜）。 */
private data class SuggestRow(
    val icon: String,
    val tint: Color,
    val title: String,
    val subtitle: String?,
    val url: String?,
)

@Composable
private fun ResultRow(
    icon: String,
    title: String,
    subtitle: String?,
    tint: Color,
    onClick: () -> Unit,
) {
    val cs = MochiTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MochiIonicon(name = icon, size = 18.dp, tint = tint, contentDescription = null)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

// ───────────────────────── 小件 ─────────────────────────

@Composable
private fun Hairline(color: Color, start: androidx.compose.ui.unit.Dp = 0.dp) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = start)
            .height(0.5.dp)
            .background(color),
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
        color = MochiTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp),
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
                fontSize = 14.sp,
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = UrlDisplay.mainDomain(url),
                fontSize = 12.sp,
                color = cs.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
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
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = item.title,
                            fontSize = 12.sp,
                            color = cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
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
            .height(52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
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
                fontSize = 15.sp,
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = UrlDisplay.mainDomain(entry.url),
                fontSize = 11.sp,
                color = cs.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
