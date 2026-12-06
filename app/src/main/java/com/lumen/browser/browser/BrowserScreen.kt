package com.lumen.browser.browser

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.lumen.browser.BuildConfig
import com.lumen.browser.R
import com.lumen.browser.core.net.RedirectGuard
import com.lumen.browser.core.download.DownloadManager
import com.lumen.browser.core.download.DownloadSpec
import com.lumen.browser.core.store.AppSettings
import com.lumen.browser.core.store.BookmarkStore
import com.lumen.browser.core.UrlDisplay
import com.lumen.browser.core.store.HistoryStore
import com.lumen.browser.core.store.ShortcutStore
import org.mozilla.geckoview.GeckoView
import ui.feice.mochi.basic.MochiBadge
import ui.feice.mochi.basic.MochiBarIconButton
import ui.feice.mochi.basic.MochiSkeleton
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.shape.MochiCapsule
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiTheme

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
    val shortcuts = remember { ShortcutStore(context) }
    val downloads = remember { DownloadManager(context) }
    // remember 里捕获的是初始快照，用一个小盒子让回调读到最新的输入态
    val typingRef = remember { mutableStateOf(false) }

    val tabs = remember {
        TabManager(
            runtime = runtime,
            settings = settings,
            history = history,
            onRedirectBlocked = { host, reason ->
                val msg = when (reason) {
                    RedirectGuard.BlockReason.TOO_MANY -> context.getString(R.string.toast_redirect_too_many, host)
                    RedirectGuard.BlockReason.CROSS_SITE -> context.getString(R.string.toast_redirect_cross_site, host)
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            },
            onExternalDownload = { spec: DownloadSpec ->
                // 规则 9：正在地址栏打字时先挂起，不弹
                downloads.offer(spec, typing = typingRef.value)
            },
        ).also { it.newTab() }
    }

    val tab = tabs.current
    var panel by remember { mutableStateOf(Panel.NONE) }
    var aboutOpen by remember { mutableStateOf(false) }
    var searchMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    var desktopMode by remember { mutableStateOf(false) }
    var textScale by remember { mutableStateOf(100) }
    var blockersOn by remember { mutableStateOf(true) }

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
    // 后注册的优先：输入态开着时，返回键先退输入态
    BackHandler(enabled = searchMode) {
        searchMode = false
        searchQuery = ""
    }

    LaunchedEffect(searchMode) { typingRef.value = searchMode }

    // 规则 2 / 10：页面导航走，把上一页挂着的待确认下载全部作废
    var lastPageUrl by remember { mutableStateOf("") }
    LaunchedEffect(tab.state.url) {
        if (tab.state.url != lastPageUrl) {
            downloads.dropPendingFor(lastPageUrl)
            lastPageUrl = tab.state.url
        }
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

    Box(modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AddressBar(
            state = tab.state,
            onStartSearch = {
                searchQuery = ""
                searchMode = true
            },
            onReload = { tab.reloadOrStop() },
        )

        Box(Modifier.weight(1f)) {
            AndroidView(
                factory = { geckoView },
                modifier = Modifier.fillMaxSize(),
            )

            if (!tab.state.showStart && !(tab.state.firstPaint && settled)) {
                // 首帧未出：骨架屏盖住内核，避免闪一下桌面版大字。
                // 之前这里是纯白底 + 转圈，丑；现在画成"网页骨架"的样子，一道柔光慢慢扫过。
                LoadingSkeleton()
            }

            if (tab.state.showStart) {
                StartPage(
                    bookmarks = bookmarks.items,
                    history = history.items,
                    trackerCount = 0,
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

            // 悬浮栏：压在网页之上，不占页面高度
            FloatingBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                state = tab.state,
                tabCount = tabs.tabs.size,
                onBack = { tab.session.goBack() },
                onForward = { tab.session.goForward() },
                onTabs = { panel = Panel.TABS },
                onOpenMenu = { menuOpen = true },
                onHome = { tab.goHome() },
                onBookmarks = { panel = Panel.BOOKMARKS },
                onHistory = { panel = Panel.HISTORY },
                onSettings = { panel = Panel.SETTINGS },
                onAbout = { aboutOpen = true },
            )
        }
    }

    if (searchMode) {
        SearchOverlay(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            onSubmit = {
                val raw = searchQuery.ifBlank { tab.state.url }
                val target = tab.state.normalize(
                    raw = raw,
                    engine = settings.searchEngine,
                    unwrapTracking = settings.unwrapTracking,
                )
                if (target == null) tab.goHome() else tab.load(target)
                searchMode = false
                searchQuery = ""
            },
            onCancel = {
                searchMode = false
                searchQuery = ""
            },
            shortcuts = shortcuts.items,
            history = history.items,
            currentTitle = tab.state.title,
            currentUrl = tab.state.url,
            onOpen = { url ->
                when {
                    url.startsWith("lumen://bookmarks") -> panel = Panel.BOOKMARKS
                    url.startsWith("lumen://history") -> panel = Panel.HISTORY
                    url.startsWith("lumen://settings") -> panel = Panel.SETTINGS
                    url.startsWith("lumen://about") -> aboutOpen = true
                    else -> tab.load(url)
                }
                searchMode = false
                searchQuery = ""
            },
        )
    }
    }

    // 下载确认框：全局单例，输入态下不弹（规则 9）
    // 下载完成/失败给一条提示（任务列表页 0.5 再做）
    val latestTask = downloads.tasks.firstOrNull()
    LaunchedEffect(latestTask?.status, latestTask?.id) {
        when (latestTask?.status) {
            com.lumen.browser.core.download.DownloadStatus.DONE ->
                Toast.makeText(context, "下载完成：${latestTask.fileName}", Toast.LENGTH_SHORT).show()
            com.lumen.browser.core.download.DownloadStatus.FAILED ->
                Toast.makeText(context, "下载失败：${latestTask.fileName}", Toast.LENGTH_SHORT).show()
            else -> Unit
        }
    }

    val pendingDownload = if (searchMode || menuOpen) null else downloads.currentPrompt()
    if (pendingDownload != null) {
        AlertDialog(
            onDismissRequest = { downloads.dismiss(pendingDownload) },
            title = { Text(stringResource(R.string.download_title)) },
            text = {
                Column {
                    Text(
                        text = pendingDownload.fileName,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(10.dp))
                    val host = runCatching {
                        android.net.Uri.parse(pendingDownload.url).host
                    }.getOrNull().orEmpty()
                    if (host.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.download_from) + "  " + host,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    val sizeText = if (pendingDownload.totalBytes > 0) {
                        formatBytes(pendingDownload.totalBytes)
                    } else {
                        stringResource(R.string.download_unknown_size)
                    }
                    Text(
                        text = stringResource(R.string.download_size) + "  " + sizeText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.download_save_to) + "  Download/Lumen",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { downloads.confirm(pendingDownload) }) {
                    Text(stringResource(R.string.download_start))
                }
            },
            dismissButton = {
                TextButton(onClick = { downloads.dismiss(pendingDownload) }) {
                    Text(stringResource(R.string.download_cancel))
                }
            },
        )
    }

    PageMenu(
        visible = menuOpen,
        onDismiss = { menuOpen = false },
        desktopMode = desktopMode,
        // 动态切 UA 要重建 GeckoSession（settings 是只读的），排 0.5 做
        onToggleDesktop = {
            Toast.makeText(context, context.getString(R.string.toast_coming_05), Toast.LENGTH_SHORT).show()
        },
        trackerCount = 0,
        blockersOn = blockersOn,
        onToggleBlockers = {
            blockersOn = !blockersOn
            Toast.makeText(context, context.getString(R.string.toast_coming_05), Toast.LENGTH_SHORT).show()
        },
        textScale = textScale,
        onTextScale = { textScale = it },
        onOpenSettings = {
            menuOpen = false
            panel = Panel.SETTINGS
        },
        onOpenHistory = {
            menuOpen = false
            panel = Panel.HISTORY
        },
        onAction = { action ->
            when (action) {
                PageMenuAction.PRIVACY_REPORT ->
                    Toast.makeText(context, context.getString(R.string.toast_coming_05), Toast.LENGTH_SHORT).show()
                PageMenuAction.TRANSLATE,
                PageMenuAction.HIDE_DISTRACTIONS,
                PageMenuAction.SITE_SETTINGS,
                PageMenuAction.SHOW_READER ->
                    Toast.makeText(context, context.getString(R.string.toast_coming_06), Toast.LENGTH_SHORT).show()
            }
        },
    )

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
    onStartSearch: () -> Unit,
    onReload: () -> Unit,
) {
    val cs = MochiTheme.colorScheme
    val secure = state.url.startsWith("https://")

    // 常态：白色胶囊，域名居中（照 Via 的形制）。
    // 点一下不是"在原地展开"，而是整页切成输入态（SearchOverlay），
    // 这样键盘弹起来不会把网页挤扁。
    Box(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(CircleShape)
                .background(cs.surfaceContainerLowest)
                .border(0.8.dp, cs.outline.copy(alpha = 0.22f), CircleShape)
                .clickable(onClick = onStartSearch)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MochiIonicon(
                name = if (secure) "lock-closed" else "globe",
                size = 17.dp,
                tint = if (secure) cs.onSurfaceVariant else cs.outline,
                contentDescription = stringResource(
                    if (secure) R.string.cd_secure else R.string.cd_insecure,
                ),
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = UrlDisplay.mainDomain(state.url),
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                    color = if (state.url.isBlank()) cs.onSurfaceVariant else cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onReload),
                contentAlignment = Alignment.Center,
            ) {
                MochiIonicon(
                    name = if (state.loading) "close" else "refresh",
                    size = 20.dp,
                    tint = cs.onSurface,
                    contentDescription = stringResource(
                        if (state.loading) R.string.cd_stop else R.string.cd_reload,
                    ),
                )
            }
        }
    }
}

// ───────────────────────── 底部悬浮栏 ─────────────────────────

/**
 * 底部悬浮胶囊 + 独立圆钮（照 Safari / mochi 标签栏的形制）。
 *
 * 左边一颗胶囊装四个动作（后退、前进、书签、菜单；刷新在顶栏），右边单独一颗圆钮管标签页，
 * 标签数大于 1 时右上角挂红色角标。整条浮在网页上方，不占页面高度。
 *
 * 依旧不能把 GeckoView 当玻璃取样源（离屏录制会崩渲染机），所以胶囊是纯色 + 投影，
 * 不用 `MochiToolbarScaffold`。
 */
@Composable
private fun FloatingBar(
    modifier: Modifier = Modifier,
    state: BrowserUiState,
    tabCount: Int,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onTabs: () -> Unit,
    onOpenMenu: () -> Unit,
    onHome: () -> Unit,
    onBookmarks: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    onAbout: () -> Unit,
) {
    // 浮在网页上的栏做不了真玻璃（GeckoView 不能当取样源），
    // 但可以靠「几乎不透明的纯色 + 一圈描边 + 两层投影」把层次做出来：
    // 描边给出边界，投影给出高度，比死白压死白清楚得多。
    val cs = MochiTheme.colorScheme
    val barColor = if (cs.isDark) Color(0xF22B3337) else Color(0xF7FFFFFF)
    val barEdge = if (cs.isDark) Color(0x1FFFFFFF) else Color(0x14000000)
    val shadowAmbient = if (cs.isDark) Color(0x59000000) else Color(0x12000000)
    val shadowSpot = if (cs.isDark) Color(0x7A000000) else Color(0x24000000)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 主胶囊：四个动作（33.5 定稿）
        Row(
            modifier = Modifier
                .height(56.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = MochiCapsule,
                    clip = false,
                    ambientColor = shadowAmbient,
                    spotColor = shadowSpot,
                )
                .background(barColor, MochiCapsule)
                .border(0.8.dp, barEdge, MochiCapsule)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 四个动作：后退 / 前进 / 书签 / 菜单。
            // 刷新已经搬到顶栏（AddressBar 右侧），底栏不重复，点击区放大到 52dp。
            MochiBarIconButton(onClick = onBack, enabled = state.canBack, modifier = Modifier.size(52.dp)) {
                MochiIonicon("chevron-back", contentDescription = stringResource(R.string.cd_back))
            }
            MochiBarIconButton(onClick = onForward, enabled = state.canForward, modifier = Modifier.size(52.dp)) {
                MochiIonicon("chevron-forward", contentDescription = stringResource(R.string.cd_forward))
            }
            MochiBarIconButton(onClick = onBookmarks, modifier = Modifier.size(52.dp)) {
                MochiIonicon("bookmark", contentDescription = stringResource(R.string.menu_bookmarks))
            }
            // 点它从按钮位置向上长出 PageMenu（35.2 定稿），不再用系统下拉。
            MochiBarIconButton(onClick = onOpenMenu, modifier = Modifier.size(52.dp)) {
                MochiIonicon("ellipsis-vertical", contentDescription = stringResource(R.string.cd_more))
            }
        }

        Spacer(Modifier.weight(1f))

        // 独立圆钮：标签页
        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = shadowAmbient,
                    spotColor = shadowSpot,
                )
                .background(barColor, CircleShape)
                .border(0.8.dp, barEdge, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            MochiBarIconButton(onClick = onTabs) {
                MochiIonicon("albums", contentDescription = stringResource(R.string.cd_tabs))
            }
            MochiBadge(
                text = if (tabCount > 1) tabCount.toString() else null,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }
    }
}

// ───────────────────────── 加载骨架屏 ─────────────────────────

/**
 * 页面加载占位：模仿一张网页的排版（大标题 + 头图 + 几行正文），
 * 灰块上一道柔光慢慢扫过。干掉"纯白屏 + 转圈"。
 */
@Composable
private fun LoadingSkeleton() {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 站点名 / 大标题
            MochiSkeleton(loading = true, modifier = Modifier.fillMaxWidth(0.55f)) {
                Box(Modifier.fillMaxWidth().height(26.dp))
            }
            // 头图
            MochiSkeleton(
                loading = true,
                modifier = Modifier.fillMaxWidth(),
                shape = MochiRoundedRectangle(14.dp),
            ) {
                Box(Modifier.fillMaxWidth().height(180.dp))
            }
            // 正文行：一行比一行短，更像真实排版
            listOf(1f, 0.92f, 0.96f, 0.7f).forEach { width ->
                MochiSkeleton(loading = true, modifier = Modifier.fillMaxWidth(width)) {
                    Box(Modifier.fillMaxWidth().height(15.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            MochiSkeleton(loading = true, modifier = Modifier.fillMaxWidth(0.4f)) {
                Box(Modifier.fillMaxWidth().height(22.dp))
            }
            listOf(1f, 0.88f, 0.6f).forEach { width ->
                MochiSkeleton(loading = true, modifier = Modifier.fillMaxWidth(width)) {
                    Box(Modifier.fillMaxWidth().height(15.dp))
                }
            }
        }
    }
}

/** 只给人看的大小，1024 进制，保留一位小数。 */
private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format("%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format("%.1f MB", mb)
    return String.format("%.2f GB", mb / 1024.0)
}
