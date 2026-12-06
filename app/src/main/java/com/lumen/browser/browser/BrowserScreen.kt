package com.lumen.browser.browser

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.lumen.browser.BuildConfig
import com.lumen.browser.R
import com.lumen.browser.core.net.RedirectGuard
import com.lumen.browser.core.store.AppSettings
import com.lumen.browser.core.store.BookmarkStore
import com.lumen.browser.core.store.HistoryStore
import org.mozilla.geckoview.GeckoView

/** 当前覆盖在网页上的面板。 */
private enum class Panel { NONE, TABS, BOOKMARKS, HISTORY, SETTINGS }

/**
 * 浏览器主界面。
 *
 * 业务层已经拆到 [TabManager] / [BookmarkStore] / [HistoryStore] / [AppSettings]，
 * 这里只负责把状态画出来。视觉打磨（液态玻璃、手势收起）排后续版本，
 * 先把"能用"做扎实。
 */
@Composable
fun BrowserScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val runtime = remember { Gecko.runtime(context) }
    val settings = remember { AppSettings(context) }
    val bookmarks = remember { BookmarkStore(context) }
    val history = remember { HistoryStore(context) }

    val tabs = remember {
        TabManager(runtime, settings, history) { host, reason ->
            val msg = when (reason) {
                RedirectGuard.BlockReason.TOO_MANY -> context.getString(R.string.toast_redirect_too_many, host)
                RedirectGuard.BlockReason.CROSS_SITE -> context.getString(R.string.toast_redirect_cross_site, host)
            }
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }.also { it.newTab() }
    }

    val tab = tabs.current
    var panel by remember { mutableStateOf(Panel.NONE) }
    var aboutOpen by remember { mutableStateOf(false) }

    if (tab == null) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        return
    }

    DisposableEffect(Unit) {
        onDispose { tabs.closeAll() }
    }

    BackHandler(enabled = panel == Panel.NONE && tab.state.canBack) {
        tab.session.goBack()
    }
    BackHandler(enabled = panel != Panel.NONE) {
        panel = Panel.NONE
    }

    val geckoView = remember { GeckoView(context) }
    // SideEffect 里不能调 @Composable 取色，先取好再交给内核
    val coverColor = MaterialTheme.colorScheme.background.toArgb()
    // setSession 只在切标签时挂一次。绝不能放 SideEffect——它每次重组都跑，
    // 进度条每变一次就把内核重新 setSession 一遍。
    DisposableEffect(tab.id) {
        geckoView.setSession(tab.session)
        onDispose { }
    }

    // coverUntilFirstPaint 的语义是"盖住，直到下一个新文档开始绘制"。
    // 关键坑（这就是白屏 bug 的根因）：它只能在发起加载时调一次。
    // 之前放 SideEffect 里每次重组都调——首绘把遮罩揭开后，进度回调再触发一次重组
    // 就又把它盖回去，而后面再没有新文档来揭它，于是页面一直白屏；
    // 切后台再回来会强制重绘一次，才"恢复正常"。
    val loadGen = tab.state.loadGen
    // 按（标签，第几次加载）记账：同一个标签同一次加载只盖一次。
    // 切回已经加载好的标签时 loadGen 会重演，不能再盖，否则又白屏。
    val covered = remember { mutableMapOf<Long, Int>() }
    LaunchedEffect(tab.id, loadGen) {
        if (loadGen > 0 && covered[tab.id] != loadGen) {
            covered[tab.id] = loadGen
            geckoView.coverUntilFirstPaint(coverColor)
        }
    }

    // 首帧之后再多盖 450ms：首帧常常是"没样式的骨架"，等 CSS 落定再揭幕
    val paintAt = tab.state.firstPaintAt
    var settled by remember(tab.id) { mutableStateOf(false) }
    LaunchedEffect(paintAt, tab.id) {
        if (paintAt == 0L) {
            settled = false
        } else {
            kotlinx.coroutines.delay(450)
            settled = true
        }
    }

    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AddressBar(
            state = tab.state,
            bookmarked = tab.state.url.isNotBlank() && bookmarks.contains(tab.state.url),
            onSubmit = {
                val target = tab.state.normalize(
                    raw = tab.state.input,
                    engine = settings.searchEngine,
                    unwrapTracking = settings.unwrapTracking,
                )
                if (target == null) tab.goHome() else tab.load(target)
            },
            onToggleBookmark = {
                if (tab.state.url.isNotBlank()) {
                    val added = bookmarks.toggle(tab.state.url, tab.state.title)
                    Toast.makeText(
                        context,
                        context.getString(if (added) R.string.toast_bookmarked else R.string.toast_unbookmarked),
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            },
        )

        Box(Modifier.weight(1f)) {
            AndroidView(
                factory = { geckoView },
                modifier = Modifier.fillMaxSize(),
            )

            if (!tab.state.showStart && !(tab.state.firstPaint && settled)) {
                // 首帧未出：先用底色盖住内核，避免闪一下桌面版大字
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(strokeWidth = 2.5.dp)
                    }
                }
            }

            if (tab.state.showStart) {
                StartPage(
                    bookmarks = bookmarks.items,
                    history = history.items,
                    onOpen = { tab.load(it) },
                    onSearch = { query ->
                        tab.load(settings.searchEngine.searchUrl(query))
                    },
                )
            }

            if (tab.state.progress in 1..99) {
                LinearProgressIndicator(
                    progress = { tab.state.progress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .align(Alignment.TopCenter),
                )
            }

            when (panel) {
                Panel.TABS -> TabsPanel(
                    tabs = tabs,
                    onSelect = { index -> tabs.select(index); panel = Panel.NONE },
                    onNew = { tabs.newTab(); panel = Panel.NONE },
                    onClose = { index -> tabs.closeTab(index) },
                    onDismiss = { panel = Panel.NONE },
                )

                Panel.BOOKMARKS -> BookmarksPanel(
                    bookmarks = bookmarks.items,
                    onOpen = { url -> tab.load(url); panel = Panel.NONE },
                    onDelete = { url -> bookmarks.remove(url) },
                    onDismiss = { panel = Panel.NONE },
                )

                Panel.HISTORY -> HistoryPanel(
                    entries = history.items,
                    onOpen = { url -> tab.load(url); panel = Panel.NONE },
                    onClear = { history.clear() },
                    onDismiss = { panel = Panel.NONE },
                )

                Panel.SETTINGS -> SettingsPanel(
                    settings = settings,
                    onDismiss = { panel = Panel.NONE },
                )

                Panel.NONE -> Unit
            }
        }

        BottomToolbar(
            state = tab.state,
            tabCount = tabs.tabs.size,
            onBack = { tab.session.goBack() },
            onForward = { tab.session.goForward() },
            onTabs = { panel = Panel.TABS },
            onReload = { tab.reloadOrStop() },
            onHome = { tab.goHome() },
            onBookmarks = { panel = Panel.BOOKMARKS },
            onHistory = { panel = Panel.HISTORY },
            onSettings = { panel = Panel.SETTINGS },
            onAbout = { aboutOpen = true },
        )
    }

    if (aboutOpen) {
        AlertDialog(
            onDismissRequest = { aboutOpen = false },
            title = { Text(stringResource(R.string.about_title)) },
            text = {
                Column {
                    Text(stringResource(R.string.about_version, BuildConfig.VERSION_NAME))
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(R.string.about_engine, BuildConfig.GECKO_VERSION),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        stringResource(R.string.about_license),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { aboutOpen = false }) { Text(stringResource(R.string.action_ok)) }
            },
        )
    }
}

// ───────────────────────── 地址栏 ─────────────────────────

@Composable
private fun AddressBar(
    state: BrowserUiState,
    bookmarked: Boolean,
    onSubmit: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 12.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val secure = state.url.startsWith("https://")
            Icon(
                imageVector = if (secure) Icons.Filled.Lock else Icons.Filled.LockOpen,
                contentDescription = if (secure) stringResource(R.string.cd_secure) else stringResource(R.string.cd_insecure),
                modifier = Modifier.size(15.dp),
                tint = if (secure) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline,
            )

            Spacer(Modifier.width(8.dp))

            Box(
                Modifier
                    .weight(1f)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp),
            ) {
                if (state.input.isEmpty()) {
                    Text(
                        text = stringResource(R.string.url_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                BasicTextField(
                    value = state.input,
                    onValueChange = {
                        state.editing = true
                        state.input = it
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { onSubmit() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            IconButton(onClick = onToggleBookmark, enabled = state.url.isNotBlank()) {
                Icon(
                    imageVector = if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = stringResource(R.string.menu_bookmarks),
                    tint = if (bookmarked) MaterialTheme.colorScheme.primary
                    else tint(state.url.isNotBlank()),
                )
            }
        }
    }
}

// ───────────────────────── 底部工具栏 ─────────────────────────

@Composable
private fun BottomToolbar(
    state: BrowserUiState,
    tabCount: Int,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onTabs: () -> Unit,
    onReload: () -> Unit,
    onHome: () -> Unit,
    onBookmarks: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    onAbout: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }

    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, enabled = state.canBack) {
                Icon(
                    Icons.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = tint(state.canBack),
                )
            }
            IconButton(onClick = onForward, enabled = state.canForward) {
                Icon(
                    Icons.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.cd_forward),
                    tint = tint(state.canForward),
                )
            }

            // 标签页：图标 + 页数角标，Safari 的标签按钮也是带数字的
            IconButton(onClick = onTabs) {
                Box {
                    Icon(Icons.Filled.Tab, contentDescription = stringResource(R.string.cd_tabs))
                    if (tabCount > 1) {
                        Text(
                            text = tabCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                }
            }

            IconButton(onClick = onReload) {
                Icon(
                    imageVector = if (state.loading) Icons.Filled.Close else Icons.Filled.Refresh,
                    contentDescription = if (state.loading) stringResource(R.string.cd_stop) else stringResource(R.string.cd_reload),
                )
            }

            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.cd_more))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.menu_home)) },
                        onClick = { menuOpen = false; onHome() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.menu_bookmarks)) },
                        onClick = { menuOpen = false; onBookmarks() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.menu_history)) },
                        onClick = { menuOpen = false; onHistory() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.menu_settings)) },
                        onClick = { menuOpen = false; onSettings() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.menu_about)) },
                        onClick = { menuOpen = false; onAbout() },
                    )
                }
            }
        }
    }
}

@Composable
private fun tint(enabled: Boolean) =
    if (enabled) MaterialTheme.colorScheme.onSurface
    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
