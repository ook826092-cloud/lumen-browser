package com.lumen.browser.browser

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.lumen.browser.R
import com.lumen.browser.core.UrlDisplay
import com.lumen.browser.core.download.DownloadManager
import com.lumen.browser.core.download.DownloadSpec
import com.lumen.browser.core.net.RedirectGuard
import com.lumen.browser.core.store.AppSettings
import com.lumen.browser.core.store.BookmarkStore
import com.lumen.browser.core.store.HistoryStore
import com.lumen.browser.core.store.ShortcutStore
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView
import ui.feice.mochi.basic.MochiBadge
import ui.feice.mochi.basic.MochiBarIconButton
import ui.feice.mochi.effect.content.mochiBlur
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.shape.MochiCapsule
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiTheme

/** 第 1 层的全屏面板。 */
private enum class Panel { NONE, TABS, BOOKMARKS, HISTORY, SETTINGS }

/**
 * 浏览器主界面。
 *
 * 层级（照文档 4.1）：
 * ```
 * 第 0 层  浏览器壳：顶栏 + 网页 + 底栏
 * 第 1 层  全屏面板：标签墙 / 书签 / 历史 / 设置
 * 第 2 层  输入态：压暗网页，地址栏原地长大
 * 第 3 层  浮层：页面菜单 / 长按菜单 / 弹窗
 * ```
 * 顺序就是 z 序：后画的盖前面。面板一旦打开，第 0 层的顶栏底栏就完全看不见了。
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
    val typingRef = remember { mutableStateOf(false) }

    // 长按网页元素后要弹的那张卡
    var longPress by remember { mutableStateOf<LongPressTarget?>(null) }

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
                downloads.offer(spec, typing = typingRef.value)
            },
            onLongPress = { element -> longPress = element.toTarget() },
        ).also { it.newTab() }
    }

    val tab = tabs.current
    var panel by remember { mutableStateOf(Panel.NONE) }
    var editorOpen by remember { mutableStateOf(false) }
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

    // 返回键：后注册的优先（见文档 4.9）
    BackHandler(enabled = panel == Panel.NONE && !editorOpen && !menuOpen && longPress == null && tab.state.canBack) {
        tab.session.goBack()
    }
    BackHandler(enabled = panel != Panel.NONE) { panel = Panel.NONE }
    BackHandler(enabled = menuOpen) { menuOpen = false }
    BackHandler(enabled = longPress != null) { longPress = null }
    BackHandler(enabled = editorOpen) { editorOpen = false }

    LaunchedEffect(editorOpen) { typingRef.value = editorOpen }

    // 规则 2 / 10：页面导航走，把上一页挂着的待确认下载全部作废
    var lastPageUrl by remember { mutableStateOf("") }
    LaunchedEffect(tab.state.url) {
        if (tab.state.url != lastPageUrl) {
            downloads.dropPendingFor(lastPageUrl)
            lastPageUrl = tab.state.url
        }
    }

    val geckoView = remember { GeckoView(context) }
    val coverColor = MaterialTheme.colorScheme.background.toArgbCompat()

    /**
     * 抓当前标签的一帧，同时留作两份用：
     *  - `lastShot`（宽 720）给下次加载做模糊垫底
     *  - `thumb`（宽 480）给标签墙
     *
     * 关键限制：`capturePixels` 在 **GeckoView** 上，不在 GeckoSession 上，
     * 一个 GeckoView 又只能挂一个 session——所以只有"当前显示的标签"能抓。
     * 对策是**页面一落定就抓**（而不是跳转前抓），切走之前再补一张，
     * 这样每个标签手里都留着它自己上一帧，加载时直接拿来糊。
     */
    fun grabFrame(target: BrowserTab) {
        if (target.state.showStart && target.state.url.isBlank()) return
        runCatching {
            geckoView.capturePixels().accept(
                { bmp ->
                    if (bmp != null) {
                        target.state.lastShot = scaleTo(bmp, 720)
                        target.state.thumb = scaleTo(bmp, 480)
                    }
                },
                { /* 抓不到就留着旧的 */ },
            )
        }
    }
    // setSession 只在切标签时挂一次，绝不能放 SideEffect（每次重组都跑会把内核重挂）
    DisposableEffect(tab.id) {
        geckoView.setSession(tab.session)
        onDispose { }
    }

    // coverUntilFirstPaint 只能在发起新文档时调一次；见 TabManager 里的说明
    val loadGen = tab.state.loadGen
    val covered = remember { mutableMapOf<Long, Int>() }
    LaunchedEffect(tab.id, loadGen) {
        if (loadGen > 0 && covered[tab.id] != loadGen) {
            covered[tab.id] = loadGen
            geckoView.coverUntilFirstPaint(coverColor)
        }
    }

    // 首帧后多盖 260ms，等 CSS 落定再揭幕（配合模糊层的淡出）
    val paintAt = tab.state.firstPaintAt
    var settled by remember(tab.id) { mutableStateOf(false) }
    LaunchedEffect(paintAt, tab.id) {
        if (paintAt == 0L) {
            settled = false
        } else {
            kotlinx.coroutines.delay(260)
            settled = true
            // 页面落定后留一帧：缩略图 + 下次加载的模糊底
            grabFrame(tab)
        }
    }

    val state = tab.state

    Box(modifier.fillMaxSize()) {

        // ═══════════ 第 0 层：浏览器壳 ═══════════
        Column(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            AddressBar(
                state = state,
                collapsed = state.chromeCollapsed && !editorOpen,
                onStartSearch = { editorOpen = true },
                onReload = { tab.reloadOrStop() },
            )

            Box(Modifier.weight(1f)) {
                AndroidView(
                    factory = { geckoView },
                    modifier = Modifier.fillMaxSize(),
                )

                // 加载过渡：旧页面截图糊开垫底 → 首帧后 260ms 收到 0
                if (settings.blurTransition) {
                    LoadCover(
                        shot = state.lastShot,
                        cover = !state.showStart && (state.loading || !state.firstPaint || !settled),
                    )
                }

                if (state.showStart) {
                    StartPage(
                        bookmarks = bookmarks.items,
                        history = history.items,
                        trackerCount = 0,
                        onOpen = { tab.load(it) },
                        onSearch = { query -> tab.load(settings.searchEngine.searchUrl(query)) },
                    )
                }

                if (state.progress in 1..99 && !state.showStart) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .align(Alignment.TopCenter)
                            .background(Color.Transparent),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(state.progress / 100f)
                                .height(2.dp)
                                .background(MochiTheme.colorScheme.primary),
                        )
                    }
                }
            }
        }

        // 底栏：一条完整胶囊，浮在网页上。向下滚整条淡出
        FloatingBar(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .graphicsLayer {
                    val t = if (state.chromeCollapsed) 1f else 0f
                    translationY = t * 92.dp.toPx()
                    alpha = 1f - t * 0.9f
                },
            state = state,
            tabCount = tabs.tabs.size,
            onBack = { tab.session.goBack() },
            onForward = { tab.session.goForward() },
            onBookmarks = { panel = Panel.BOOKMARKS },
            onOpenMenu = { menuOpen = true },
            onTabs = { panel = Panel.TABS },
        )

        // ═══════════ 第 1 层：全屏面板 ═══════════
        if (panel != Panel.NONE) {
            PanelEnter {
                when (panel) {
                    Panel.TABS -> TabsPanel(
                        tabs = tabs,
                        onRefreshThumbs = { grabFrame(tab) },
                        onSelect = { index ->
                            // 切走之前先给当前标签留一张，回来还是真截图
                            grabFrame(tab)
                            tabs.select(index)
                            panel = Panel.NONE
                        },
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
        }

        // ═══════════ 第 2 层：输入态 ═══════════
        if (editorOpen) {
            OmniboxEditor(
                initialQuery = if (state.url.isBlank()) "" else state.url,
                engine = settings.searchEngine,
                bookmarks = bookmarks.items,
                shortcuts = shortcuts.items,
                history = history.items,
                currentTitle = state.title,
                currentUrl = state.url,
                onSubmit = { raw ->
                    val target = state.normalize(
                        raw = raw,
                        engine = settings.searchEngine,
                        unwrapTracking = settings.unwrapTracking,
                    )
                    if (target == null) tab.goHome() else tab.load(target)
                    editorOpen = false
                },
                onCancel = { editorOpen = false },
                onOpenUrl = { url ->
                    when {
                        url.startsWith("lumen://bookmarks") -> panel = Panel.BOOKMARKS
                        url.startsWith("lumen://history") -> panel = Panel.HISTORY
                        url.startsWith("lumen://settings") -> panel = Panel.SETTINGS
                        url.startsWith("lumen://about") -> panel = Panel.SETTINGS
                        else -> tab.load(url)
                    }
                },
            )
        }

        // ═══════════ 第 3 层：浮层 ═══════════

        longPress?.let { target ->
            LinkSheet(
                target = target,
                onDismiss = { longPress = null },
                onOpenNewTab = { url ->
                    tabs.newTab().load(url)
                    longPress = null
                },
                onCopy = { text -> copyToClipboard(context, text) },
                onDownload = { url ->
                    downloads.offer(
                        DownloadSpec(
                            url = url,
                            fileName = fileNameOf(url),
                            totalBytes = -1,
                            mime = null,
                            pageUrl = state.url.takeIf { it.isNotBlank() },
                        ),
                        typing = false,
                    )
                },
                onShare = { url -> shareLink(context, url) },
                onSearch = { text ->
                    tab.load(settings.searchEngine.searchUrl(text))
                    longPress = null
                },
            )
        }

        PageMenu(
            visible = menuOpen,
            onDismiss = { menuOpen = false },
            desktopMode = desktopMode,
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

        // 下载确认框：单例、输入态下不弹（规则 9）
        val pendingDownload = if (editorOpen || menuOpen || panel != Panel.NONE) null else downloads.currentPrompt()
        if (pendingDownload != null) {
            val unknownSize = stringResource(R.string.download_unknown_size)
            val host = remember(pendingDownload.url) {
                runCatching { android.net.Uri.parse(pendingDownload.url).host }.getOrNull().orEmpty()
            }
            val sizeText = if (pendingDownload.totalBytes > 0) {
                formatBytes(pendingDownload.totalBytes)
            } else {
                unknownSize
            }
            val message = buildString {
                append(pendingDownload.fileName)
                append("\n\n")
                if (host.isNotBlank()) {
                    append("来自 ")
                    append(host)
                    append("\n")
                }
                append("大小 ")
                append(sizeText)
                append("\n存到 Download/Lumen")
            }
            LumenAlert(
                title = stringResource(R.string.download_title),
                message = message,
                confirmText = stringResource(R.string.download_start),
                dismissText = stringResource(R.string.download_cancel),
                onConfirm = { downloads.confirm(pendingDownload) },
                onDismiss = { downloads.dismiss(pendingDownload) },
            )
        }
    }

    // 下载完成/失败给一条提示
    val latestTask = downloads.tasks.firstOrNull()
    val doneMsg = stringResource(R.string.download_done, latestTask?.fileName.orEmpty())
    val failMsg = stringResource(R.string.download_failed, latestTask?.fileName.orEmpty())
    LaunchedEffect(latestTask?.status, latestTask?.id) {
        when (latestTask?.status) {
            com.lumen.browser.core.download.DownloadStatus.DONE ->
                Toast.makeText(context, doneMsg, Toast.LENGTH_SHORT).show()
            com.lumen.browser.core.download.DownloadStatus.FAILED ->
                Toast.makeText(context, failMsg, Toast.LENGTH_SHORT).show()
            else -> Unit
        }
    }
}

// ───────────────────────── 面板入场 ─────────────────────────

/** 面板的出现：淡入 + 从下方 16dp 升上来。不做"啪"一下。 */
@Composable
private fun PanelEnter(content: @Composable () -> Unit) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(220, easing = FastOutSlowInEasing)) }
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = t.value
                translationY = (1f - t.value) * 20.dp.toPx()
            },
    ) {
        content()
    }
}

// ───────────────────────── 地址栏 ─────────────────────────

/**
 * 顶栏胶囊。
 *
 * 展开态：48dp 高，域名居中。
 * 收起态（向下滚）：压成 28dp 的细条，只剩域名，宽度收窄——这是 Safari 的呼吸感。
 *
 * 注意这里是"缩"不是"藏"：留着一条，随时知道自己在哪个站，向上滚立刻长回来。
 */
@Composable
private fun AddressBar(
    state: BrowserUiState,
    collapsed: Boolean,
    onStartSearch: () -> Unit,
    onReload: () -> Unit,
) {
    val cs = MochiTheme.colorScheme
    val secure = state.url.startsWith("https://")
    val t by animateFloatAsState(if (collapsed) 1f else 0f, tween(180))
    val barHeight by animateDpAsState(if (collapsed) 30.dp else 48.dp, tween(180))
    val outerHeight by animateDpAsState(if (collapsed) 46.dp else 64.dp, tween(180))

    Box(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(outerHeight)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(1f - 0.28f * t)
                .height(barHeight)
                .clip(MochiCapsule)
                .background(cs.surfaceContainerLowest)
                .border(0.8.dp, cs.outline.copy(alpha = 0.22f), MochiCapsule)
                .clickable(onClick = onStartSearch)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MochiIonicon(
                name = if (secure) "lock-closed" else "globe",
                size = if (collapsed) 13.dp else 17.dp,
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
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = if (collapsed) 13.sp else 15.sp,
                    ),
                    color = if (state.url.isBlank()) cs.onSurfaceVariant else cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // 收起时不显示刷新：细条上挂个按钮太挤，向上滚一下就回来了
            if (t < 0.9f) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .graphicsLayer { alpha = 1f - t }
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
}

// ───────────────────────── 底栏 ─────────────────────────

/**
 * 底栏：**一整条**胶囊。
 *
 * rc1 是"长白条 + 独立圆钮"两块，看着像两个东西拼的，这是用户说"非常简陋"的直接来源。
 * 现在五个动作装在同一条里：后退 / 前进 / 书签 / 菜单 │ 标签页（带角标）。
 *
 * 不能把 GeckoView 当玻璃取样源（离屏录制会崩渲染进程），所以是
 * 「近乎不透明的纯色 + 0.8dp 描边 + 两层投影」。
 */
@Composable
private fun FloatingBar(
    modifier: Modifier = Modifier,
    state: BrowserUiState,
    tabCount: Int,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onBookmarks: () -> Unit,
    onOpenMenu: () -> Unit,
    onTabs: () -> Unit,
) {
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
        Row(
            modifier = Modifier
                .weight(1f)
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
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BarAction(onBack, "chevron-back", stringResource(R.string.cd_back), state.canBack)
            BarAction(onForward, "chevron-forward", stringResource(R.string.cd_forward), state.canForward)
            BarAction(onBookmarks, "bookmark", stringResource(R.string.menu_bookmarks), true, Modifier.weight(1f))
            BarAction(onOpenMenu, "ellipsis-vertical", stringResource(R.string.cd_more), true, Modifier.weight(1f))

            // 分隔线：把"页面动作"和"标签页"分开，一条 1dp、20dp 高就够
            Box(
                Modifier
                    .width(1.dp)
                    .height(20.dp)
                    .background(if (cs.isDark) Color(0x2EFFFFFF) else Color(0x1A000000)),
            )

            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onTabs),
                    contentAlignment = Alignment.Center,
                ) {
                    MochiIonicon(
                        name = "albums",
                        size = 22.dp,
                        tint = cs.onSurface,
                        contentDescription = stringResource(R.string.cd_tabs),
                    )
                    if (tabCount > 1) {
                        MochiBadge(
                            text = tabCount.toString(),
                            modifier = Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarAction(
    onClick: () -> Unit,
    icon: String,
    description: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        MochiBarIconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.size(52.dp),
        ) {
            MochiIonicon(name = icon, contentDescription = description)
        }
    }
}

// ───────────────────────── 加载过渡 ─────────────────────────

/**
 * 加载时垫一张糊掉的旧页面。
 *
 * 顺序：导航前抓一张（TabManager.captureBeforeNavigate）→ 这里铺满 + 模糊 26dp →
 * 新页面画出首帧后 260ms 内半径收到 0、整层淡出。视觉上是从糊里清晰起来，不是白屏。
 *
 * 抓不到截图（冷启动、起始页、内核还没画）时整层不出现，
 * 剩下的就是底色 + 顶部 2dp 进度条——不做白骨架，骨架屏比白屏还像卡住。
 */
@Composable
private fun LoadCover(shot: android.graphics.Bitmap?, cover: Boolean) {
    if (shot == null) return
    val alpha by animateFloatAsState(if (cover) 1f else 0f, tween(260))
    val radius: Dp by animateDpAsState(if (cover) 26.dp else 0.dp, tween(260))
    if (alpha <= 0.01f) return

    val veil = if (MochiTheme.colorScheme.isDark) Color(0xFF14191B) else Color.White

    Box(Modifier.fillMaxSize()) {
        Image(
            bitmap = shot.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .mochiBlur { radius },
        )
        // 12% 的页面底色，压住截图里过亮的区域，也给"这不是真实页面"一个暗示
        Box(
            Modifier
                .fillMaxSize()
                .background(veil.copy(alpha = 0.12f)),
        )
    }
}

// ───────────────────────── 系统弹窗（iOS 形制） ─────────────────────────

/**
 * 两键弹窗。
 *
 * 不用 Material 的 AlertDialog：那个圆角、按钮分割线、字重全是安卓味，
 * 一出现就把整个 App 的质感拉回 Material Design。这里照 iOS：
 * 270dp 宽、14dp 圆角、标题 17 半粗、按钮被 0.5dp 细线隔开、主键用主色。
 */
@Composable
private fun LumenAlert(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MochiTheme.colorScheme
    val card = if (cs.isDark) Color(0xFF2A3236) else Color(0xFFFDFDFD)
    val line = if (cs.isDark) Color(0x33FFFFFF) else Color(0x1F000000)

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable(interactionSource = null, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .width(272.dp)
                .shadow(28.dp, RoundedCornerShape(14.dp), clip = false, ambientColor = Color(0x33000000), spotColor = Color(0x44000000))
                .clip(RoundedCornerShape(14.dp))
                .background(card),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
            ) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    color = cs.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = message,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = cs.onSurfaceVariant,
                )
            }
            Box(Modifier.fillMaxWidth().height(0.5.dp).background(line))
            Row(Modifier.fillMaxWidth().height(46.dp)) {
                Box(
                    Modifier.weight(1f).fillMaxSize().clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(dismissText, fontSize = 16.sp, color = cs.primary)
                }
                Box(Modifier.width(0.5.dp).height(46.dp).background(line))
                Box(
                    Modifier.weight(1f).fillMaxSize().clickable(onClick = onConfirm),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(confirmText, fontSize = 16.sp, color = cs.primary)
                }
            }
        }
    }
}

// ───────────────────────── 小工具 ─────────────────────────

/**
 * 内核给的长按元素 → 我们自己的长按目标。
 *
 * 注意：这一版内核只暴露 TYPE_IMAGE / TYPE_VIDEO / TYPE_AUDIO 三个常量，
 * 没有 TYPE_LINK，链接靠 `linkUri` 是否为空来判断——反而更可靠，
 * 因为长按一张同时是链接的图片时，linkUri 和 srcUri 都有值，优先当链接处理。
 */
private fun GeckoSession.ContentDelegate.ContextElement.toTarget(): LongPressTarget? {
    val kind = when (type) {
        GeckoSession.ContentDelegate.ContextElement.TYPE_IMAGE -> LinkKind.IMAGE
        GeckoSession.ContentDelegate.ContextElement.TYPE_VIDEO -> LinkKind.VIDEO
        else -> if (!linkUri.isNullOrBlank()) LinkKind.LINK else LinkKind.TEXT
    }
    return when (kind) {
        LinkKind.LINK ->
            LongPressTarget(LinkKind.LINK, linkUri, linkText, title)

        LinkKind.IMAGE ->
            LongPressTarget(LinkKind.IMAGE, srcUri ?: linkUri, null, altText ?: title)

        LinkKind.VIDEO ->
            LongPressTarget(LinkKind.VIDEO, srcUri ?: linkUri, null, title)

        LinkKind.TEXT -> {
            val text = linkText?.takeIf { it.isNotBlank() } ?: title?.takeIf { it.isNotBlank() }
            if (text == null) null else LongPressTarget(LinkKind.TEXT, null, text, null)
        }
    }
}

/**
 * 把整屏截图缩到指定宽度。
 *
 * 不缩的话一张 1080×2400 的 ARGB 就是 10MB，12 个标签能把内存吃穿；
 * 缩到 480 后一张 1MB 出头，网格和模糊都够用（candy 用的也是这个量级）。
 */
private fun scaleTo(src: android.graphics.Bitmap, targetW: Int): android.graphics.Bitmap {
    if (src.width <= targetW) return src
    val h = (src.height.toFloat() * targetW / src.width).toInt().coerceAtLeast(1)
    return android.graphics.Bitmap.createScaledBitmap(src, targetW, h, true)
}

private fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("Lumen", text))
    Toast.makeText(context, context.getString(R.string.toast_copied), Toast.LENGTH_SHORT).show()
}

private fun shareLink(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, url)
    }
    runCatching { context.startActivity(Intent.createChooser(intent, null)) }
}

/** 从地址最后一段猜个文件名，猜不到就用时间戳。 */
private fun fileNameOf(url: String): String {
    val last = url.substringBefore('#').substringBefore('?').trimEnd('/').substringAfterLast('/')
    val clean = runCatching { java.net.URLDecoder.decode(last, "UTF-8") }.getOrDefault(last)
    return if (clean.contains('.')) clean.take(120) else "lumen_${System.currentTimeMillis()}.bin"
}

private fun Color.toArgbCompat(): Int = android.graphics.Color.argb(
    (alpha * 255).toInt(),
    (red * 255).toInt(),
    (green * 255).toInt(),
    (blue * 255).toInt(),
)

/** 只给人看的大小，1024 进制，保留一位小数。 */
private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format("%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format("%.1f MB", mb)
    return String.format("%.2f GB", mb / 1024.0)
}
