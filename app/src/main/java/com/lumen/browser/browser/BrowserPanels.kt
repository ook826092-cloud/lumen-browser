package com.lumen.browser.browser

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumen.browser.BuildConfig
import com.lumen.browser.R
import com.lumen.browser.core.UrlDisplay
import com.lumen.browser.core.search.CustomEngine
import com.lumen.browser.core.search.SearchProvider
import com.lumen.browser.core.store.AppSettings
import com.lumen.browser.core.store.Bookmark
import com.lumen.browser.core.store.HistoryEntry
import com.lumen.browser.core.store.RedirectMode
import ui.feice.mochi.basic.MochiBarButton
import ui.feice.mochi.basic.MochiBarGroup
import ui.feice.mochi.basic.MochiBarGroupItem
import ui.feice.mochi.basic.MochiStepper
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.list.MochiListButton
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiTitleBar
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme

/**
 * 面板外壳（第 1 层）。
 *
 * 和网页壳彻底分家：**铺满整屏**，自己带顶栏（返回 / 标题 / 完成）和底色。
 * rc1 把面板画在网页区里、顶栏底栏还压在上面，这是"东一块西一块"的直接原因。
 */
@Composable
internal fun PanelScaffold(
    title: String,
    onDismiss: () -> Unit,
    showBack: Boolean = false,
    onBack: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val bg = MochiDefaults.groupedBackground()
    Column(
        Modifier
            .fillMaxSize()
            .background(bg),
    ) {
        MochiTitleBar(
            title = title,
            navigationIcon = if (showBack && onBack != null) {
                { MochiBackButton(onClick = onBack) }
            } else null,
            actions = {
                if (!showBack) {
                    MochiBarButton(text = stringResource(R.string.tabs_done), onClick = onDismiss)
                }
                actions?.invoke(this)
            },
            background = bg,
        )
        Box(Modifier.fillMaxSize()) { content() }
    }
}

// ───────────────────────── 标签页 ─────────────────────────

/**
 * 标签墙：2 列卡片，上部真缩略图、下部标题行。
 *
 * 缩略图是 `capturePixels()` 抓的（页面加载完就抓一张、进来再补抓一次），
 * 抓不到才退回首字母占位——不再是"首字母 + 大片空白"。
 */
@Composable
fun TabsPanel(
    tabs: TabManager,
    onRefreshThumbs: () -> Unit,
    onSelect: (Int) -> Unit,
    onNew: () -> Unit,
    onClose: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MochiTheme.colorScheme
    val cardColor = if (cs.isDark) Color(0xFF232B2F) else Color.White
    val well = if (cs.isDark) Color(0xFF1A2022) else Color(0xFFEDF1F3)
    val edge = if (cs.isDark) Color(0x1FFFFFFF) else Color(0x0F000000)
    val accent = cs.primary

    // 每次进来给当前这页补抓一张：有的页面加载完才长出来，之前那张可能是空的
    LaunchedEffect(Unit) { onRefreshThumbs() }

    Column(
        Modifier
            .fillMaxSize()
            .background(if (cs.isDark) Color(0xFF14191B) else Color(0xFFF3F6F7)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.tabs_count, tabs.tabs.size),
                fontSize = 17.sp,
                modifier = Modifier.weight(1f),
                color = cs.onSurface,
            )
            Text(
                text = stringResource(R.string.tabs_done),
                fontSize = 17.sp,
                color = accent,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            gridItemsIndexed(tabs.tabs) { index, tab ->
                val selected = index == tabs.currentIndex
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (selected) 18.dp else 8.dp,
                            shape = RoundedCornerShape(16.dp),
                            clip = false,
                            ambientColor = Color(0x22000000),
                            spotColor = if (selected) Color(0x44000000) else Color(0x1A000000),
                        )
                        .background(cardColor, RoundedCornerShape(16.dp))
                        .border(
                            width = if (selected) 1.5.dp else 0.8.dp,
                            color = if (selected) accent else edge,
                            shape = RoundedCornerShape(16.dp),
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelect(index) },
                ) {
                    // 上部：真缩略图（16:10）
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .background(well),
                        contentAlignment = Alignment.Center,
                    ) {
                        val thumb = tab.state.thumb
                        if (thumb != null) {
                            Image(
                                bitmap = thumb.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            // 还没抓到（起始页、刚开的空标签）：只放一个低调的字母，不加域名堆砌
                            Text(
                                text = (tab.state.title.ifBlank { tab.state.url })
                                    .take(1).uppercase().ifBlank { "L" },
                                fontSize = 30.sp,
                                color = cs.onSurfaceVariant.copy(alpha = 0.45f),
                            )
                        }
                    }

                    // 下部：标题 + 关闭
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .padding(start = 12.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = tab.state.title.ifBlank {
                                tab.state.url.ifBlank { stringResource(R.string.tab_new) }
                            },
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = cs.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { onClose(index) },
                            contentAlignment = Alignment.Center,
                        ) {
                            MochiIonicon(
                                name = "close",
                                size = 15.dp,
                                tint = cs.onSurfaceVariant,
                                contentDescription = stringResource(R.string.tab_close),
                            )
                        }
                    }
                }
            }
        }

        // 底部：一条胶囊，左加号、右计数（照 Firefox 的底栏形制）
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            MochiBarGroup(modifier = Modifier.fillMaxWidth()) {
                MochiBarGroupItem(onClick = onNew, width = 64.dp) {
                    MochiIonicon(
                        name = "add",
                        size = 24.dp,
                        tint = cs.onSurface,
                        contentDescription = stringResource(R.string.tab_new),
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.tabs_count, tabs.tabs.size),
                    fontSize = 13.sp,
                    color = cs.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                MochiBarGroupItem(onClick = onDismiss, width = 64.dp) {
                    MochiIonicon(
                        name = "checkmark",
                        size = 22.dp,
                        tint = cs.primary,
                        contentDescription = stringResource(R.string.tabs_done),
                    )
                }
            }
        }
    }
}

// ───────────────────────── 书签 ─────────────────────────

@Composable
fun BookmarksPanel(
    bookmarks: List<Bookmark>,
    onOpen: (String) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    PanelScaffold(title = stringResource(R.string.bookmarks_title), onDismiss = onDismiss) {
        if (bookmarks.isEmpty()) {
            EmptyHint(stringResource(R.string.bookmarks_empty))
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                item {
                    MochiListSection(footer = stringResource(R.string.bookmarks_count, bookmarks.size)) {
                        bookmarks.forEach { bookmark ->
                            MochiListRow(
                                title = bookmark.title.ifBlank { bookmark.url },
                                subtitle = UrlDisplay.mainDomain(bookmark.url),
                                onClick = { onOpen(bookmark.url) },
                                trailing = {
                                    Box(
                                        Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .clickable { onDelete(bookmark.url) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        MochiIonicon(
                                            name = "trash",
                                            size = 17.dp,
                                            tint = MochiTheme.colorScheme.error,
                                            contentDescription = stringResource(R.string.action_delete),
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

// ───────────────────────── 历史 ─────────────────────────

@Composable
fun HistoryPanel(
    entries: List<HistoryEntry>,
    onOpen: (String) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    PanelScaffold(
        title = stringResource(R.string.history_title),
        onDismiss = onDismiss,
        actions = {
            if (entries.isNotEmpty()) {
                MochiBarButton(text = stringResource(R.string.history_clear), onClick = onClear)
            }
        },
    ) {
        if (entries.isEmpty()) {
            EmptyHint(stringResource(R.string.history_empty))
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            ) {
                item {
                    MochiListSection(header = stringResource(R.string.history_today)) {
                        entries.take(60).forEach { entry ->
                            MochiListRow(
                                title = entry.title.ifBlank { UrlDisplay.mainDomain(entry.url) },
                                subtitle = UrlDisplay.mainDomain(entry.url),
                                onClick = { onOpen(entry.url) },
                                chevron = true,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ───────────────────────── 设置（两级） ─────────────────────────

/** 设置里的页面。根页只有入口，具体项在子页——一页平铺所有选项是 rc1 的错。 */
private enum class SettingsPage { ROOT, GENERAL, ENGINES, ADD_ENGINE, APPEARANCE, PRIVACY, ABOUT }

@Composable
fun SettingsPanel(
    settings: AppSettings,
    onDismiss: () -> Unit,
) {
    var page by remember { mutableStateOf(SettingsPage.ROOT) }

    // 子页里按返回先回根页，而不是直接关掉整个设置
    BackHandler(enabled = page != SettingsPage.ROOT) { page = SettingsPage.ROOT }

    val title = when (page) {
        SettingsPage.ROOT -> stringResource(R.string.settings_title)
        SettingsPage.GENERAL -> stringResource(R.string.set_group_general)
        SettingsPage.ENGINES -> stringResource(R.string.set_search_engine)
        SettingsPage.ADD_ENGINE -> stringResource(R.string.set_search_custom_add)
        SettingsPage.APPEARANCE -> stringResource(R.string.set_group_appearance)
        SettingsPage.PRIVACY -> stringResource(R.string.set_group_privacy)
        SettingsPage.ABOUT -> stringResource(R.string.set_group_about)
    }

    PanelScaffold(
        title = title,
        onDismiss = onDismiss,
        showBack = page != SettingsPage.ROOT,
        onBack = {
            page = if (page == SettingsPage.ADD_ENGINE) SettingsPage.ENGINES else SettingsPage.ROOT
        },
    ) {
        when (page) {
            SettingsPage.ROOT -> SettingsRoot(settings) { page = it }
            SettingsPage.GENERAL -> GeneralPage(settings, onEngines = { page = SettingsPage.ENGINES })
            SettingsPage.ENGINES -> EnginesPage(settings, onAdd = { page = SettingsPage.ADD_ENGINE })
            SettingsPage.ADD_ENGINE -> AddEnginePage(
                settings = settings,
                onDone = { page = SettingsPage.ENGINES },
            )
            SettingsPage.APPEARANCE -> AppearancePage(settings)
            SettingsPage.PRIVACY -> PrivacyPage(settings)
            SettingsPage.ABOUT -> AboutPage()
        }
    }
}

@Composable
private fun SettingsRoot(settings: AppSettings, go: (SettingsPage) -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            MochiListSection {
                MochiListRow(
                    title = stringResource(R.string.set_group_general),
                    subtitle = stringResource(R.string.set_group_general_sub, settings.searchEngine.label(ctx)),
                    leading = { RowIcon("options") },
                    chevron = true,
                    onClick = { go(SettingsPage.GENERAL) },
                )
                MochiListRow(
                    title = stringResource(R.string.set_group_appearance),
                    subtitle = stringResource(
                        R.string.set_group_appearance_sub,
                        if (settings.blurTransition) stringResource(R.string.switch_on) else stringResource(R.string.switch_off),
                    ),
                    leading = { RowIcon("glasses") },
                    chevron = true,
                    onClick = { go(SettingsPage.APPEARANCE) },
                )
                MochiListRow(
                    title = stringResource(R.string.set_group_privacy),
                    subtitle = stringResource(
                        when (settings.redirectMode) {
                            RedirectMode.SMART -> R.string.redirect_smart
                            RedirectMode.STRICT -> R.string.redirect_strict
                            RedirectMode.OFF -> R.string.redirect_off
                        },
                    ),
                    leading = { RowIcon("shield-checkmark") },
                    chevron = true,
                    onClick = { go(SettingsPage.PRIVACY) },
                )
            }
        }
        item {
            MochiListSection {
                MochiListRow(
                    title = stringResource(R.string.set_group_about),
                    subtitle = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                    leading = { RowIcon("globe") },
                    chevron = true,
                    onClick = { go(SettingsPage.ABOUT) },
                )
            }
        }
    }
}

@Composable
private fun RowIcon(name: String) {
    val cs = MochiTheme.colorScheme
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(cs.primary.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        MochiIonicon(name = name, size = 17.dp, tint = cs.primary, contentDescription = null)
    }
}

@Composable
private fun GeneralPage(settings: AppSettings, onEngines: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            MochiListSection {
                MochiListRow(
                    title = stringResource(R.string.set_search_engine),
                    value = settings.searchEngine.label(ctx),
                    chevron = true,
                    onClick = onEngines,
                )
            }
        }
        item {
            MochiListSection(
                header = stringResource(R.string.set_font_size),
                footer = stringResource(R.string.set_font_size_footer),
            ) {
                MochiListRow(
                    title = stringResource(R.string.set_font_size),
                    value = "${settings.fontSizePercent}%",
                    trailing = {
                        MochiStepper(
                            value = settings.fontSizePercent,
                            onValueChange = { settings.applyFontSizePercent(it) },
                            range = 80..200,
                            step = 10,
                            showValue = false,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun EnginesPage(settings: AppSettings, onAdd: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            MochiListSection(footer = stringResource(R.string.set_search_engine_footer)) {
                settings.engines.forEach { engine ->
                    val removable = engine is CustomEngine
                    val onRemove: (@Composable () -> Unit)? = if (removable) {
                        {
                            Box(
                                Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable { settings.removeCustomEngine(engine.id) },
                                contentAlignment = Alignment.Center,
                            ) {
                                MochiIonicon(
                                    name = "trash",
                                    size = 16.dp,
                                    tint = MochiTheme.colorScheme.error,
                                    contentDescription = stringResource(R.string.action_delete),
                                )
                            }
                        }
                    } else null
                    MochiListRow(
                        title = engine.label(ctx),
                        checked = settings.searchEngine.id == engine.id,
                        onClick = { settings.applySearchEngine(engine) },
                        trailing = onRemove,
                    )
                }
            }
        }
        item {
            MochiListSection {
                MochiListButton(
                    text = stringResource(R.string.set_search_custom_add),
                    onClick = onAdd,
                )
            }
        }
    }
}

/**
 * 加一个自定义引擎。
 *
 * 做成一个子页而不是弹窗：iOS 里「加账号」这类表单都是整页，
 * 弹窗里塞两个输入框在小屏上会被键盘顶得只剩一条缝。
 */
@Composable
private fun AddEnginePage(settings: AppSettings, onDone: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    val cs = MochiTheme.colorScheme

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Spacer(Modifier.height(12.dp))
        MochiListSection(footer = stringResource(R.string.set_search_custom_hint)) {
            FieldRow(
                label = stringResource(R.string.set_search_custom_name),
                value = name,
                placeholder = "Wikipedia",
                onChange = { name = it },
            )
            FieldRow(
                label = stringResource(R.string.set_search_custom_url),
                value = url,
                placeholder = "https://zh.wikipedia.org/w/index.php?search=%s",
                onChange = { url = it; invalid = false },
                keyboardUrl = true,
            )
        }

        if (invalid) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.set_search_custom_invalid),
                fontSize = 13.sp,
                color = cs.error,
                modifier = Modifier.padding(start = 16.dp),
            )
        }

        Spacer(Modifier.height(24.dp))
        MochiListSection {
            MochiListButton(
                text = stringResource(R.string.action_save),
                onClick = {
                    if (settings.addCustomEngine(name, url)) onDone() else invalid = true
                },
            )
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun FieldRow(
    label: String,
    value: String,
    placeholder: String,
    onChange: (String) -> Unit,
    keyboardUrl: Boolean = false,
) {
    val cs = MochiTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(text = label, fontSize = 12.sp, color = cs.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = cs.onSurface, fontSize = 16.sp),
            cursorBrush = SolidColor(cs.primary),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (keyboardUrl) KeyboardType.Uri else KeyboardType.Text,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) {
                        Text(text = placeholder, fontSize = 16.sp, color = cs.onSurfaceVariant.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    inner()
                }
            },
        )
    }
}

@Composable
private fun AppearancePage(settings: AppSettings) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            MochiListSection(footer = stringResource(R.string.set_blur_footer)) {
                MochiListRow(
                    title = stringResource(R.string.set_blur_transition),
                    trailing = {
                        MochiSwitch(
                            checked = settings.blurTransition,
                            onCheckedChange = { settings.applyBlurTransition(it) },
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun PrivacyPage(settings: AppSettings) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            MochiListSection(
                header = stringResource(R.string.set_redirect),
                footer = stringResource(R.string.set_redirect_footer),
            ) {
                RedirectMode.entries.forEach { mode ->
                    MochiListRow(
                        title = stringResource(
                            when (mode) {
                                RedirectMode.SMART -> R.string.redirect_smart
                                RedirectMode.STRICT -> R.string.redirect_strict
                                RedirectMode.OFF -> R.string.redirect_off
                            },
                        ),
                        checked = settings.redirectMode == mode,
                        onClick = { settings.applyRedirectMode(mode) },
                    )
                }
            }
        }
        item {
            MochiListSection {
                MochiListRow(
                    title = stringResource(R.string.set_max_redirects),
                    trailing = {
                        MochiStepper(
                            value = settings.maxRedirects,
                            onValueChange = { settings.applyMaxRedirects(it) },
                            range = 1..20,
                            showValue = true,
                        )
                    },
                )
                MochiListRow(
                    title = stringResource(R.string.set_unwrap),
                    subtitle = stringResource(R.string.set_unwrap_footer),
                    trailing = {
                        MochiSwitch(
                            checked = settings.unwrapTracking,
                            onCheckedChange = { settings.applyUnwrapTracking(it) },
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun AboutPage() {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            MochiListSection {
                MochiListRow(title = stringResource(R.string.about_version_label), value = BuildConfig.VERSION_NAME)
                MochiListRow(title = stringResource(R.string.about_engine_label), value = BuildConfig.GECKO_VERSION)
                MochiListRow(title = stringResource(R.string.about_license_label), value = "Apache-2.0")
            }
        }
        item {
            MochiListSection(footer = stringResource(R.string.about_thanks)) {
                MochiListRow(
                    title = stringResource(R.string.about_title),
                    subtitle = stringResource(R.string.about_powered),
                )
            }
        }
    }
}

// ───────────────────────── 小件 ─────────────────────────

@Composable
private fun EmptyHint(text: String) {
    Box(Modifier.fillMaxSize().padding(40.dp), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MochiTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
