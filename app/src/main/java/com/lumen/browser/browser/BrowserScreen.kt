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
import com.lumen.browser.core.store.AppSettings
import com.lumen.browser.core.store.BookmarkStore
import com.lumen.browser.core.UrlDisplay
import com.lumen.browser.core.store.HistoryStore
import kotlinx.collections.immutable.persistentListOf
import org.mozilla.geckoview.GeckoView
import ui.feice.mochi.basic.MochiBadge
import ui.feice.mochi.basic.MochiBarIconButton
import ui.feice.mochi.basic.MochiBarIconDropdown
import ui.feice.mochi.basic.MochiItem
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
            onReload = { tab.reloadOrStop() },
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
                // 首帧未出：骨架屏盖住内核，避免闪一下桌面版大字。
                // 之前这里是纯白底 + 转圈，丑；现在画成"网页骨架"的样子，一道柔光慢慢扫过。
                LoadingSkeleton()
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

            // 悬浮栏：压在网页之上，不占页面高度
            FloatingBar(
                modifier = Modifier.align(Alignment.BottomCenter),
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
    onReload: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var field by remember { mutableStateOf(TextFieldValue("")) }

    // 进入编辑态：把完整地址填进去并全选，用户一打字就替换掉
    LaunchedEffect(state.editing) {
        if (state.editing) {
            val text = state.input.ifBlank { state.url }
            field = TextFieldValue(text, selection = TextRange(0, text.length))
            focusRequester.requestFocus()
        }
    }

    Box(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        if (state.editing) {
            // ── 编辑态：整条变成输入框 + 取消 ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(cs.surfaceContainerLowest)
                        .border(0.8.dp, cs.outline.copy(alpha = 0.28f), CircleShape)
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
                            state.input = it.text
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = cs.onSurface,
                            fontSize = 15.sp,
                        ),
                        cursorBrush = SolidColor(cs.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = {
                            state.editing = false
                            focusManager.clearFocus()
                            onSubmit()
                        }),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester),
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.action_cancel),
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.primary,
                    modifier = Modifier
                        .clickable {
                            state.editing = false
                            state.input = ""
                            focusManager.clearFocus()
                        }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                )
            }
        } else {
            // ── 常态：白色胶囊，域名居中（照 Via 的形制）──
            val secure = state.url.startsWith("https://")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(cs.surfaceContainerLowest)
                    .border(0.8.dp, cs.outline.copy(alpha = 0.22f), CircleShape)
                    .clickable {
                        state.input = state.url
                        state.editing = true
                    }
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
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { onReload() },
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

// ───────────────────────── 底部悬浮栏 ─────────────────────────

/**
 * 底部悬浮胶囊 + 独立圆钮（照 Safari / mochi 标签栏的形制）。
 *
 * 左边一颗胶囊装四个常用动作（后退、前进、书签、菜单），右边单独一颗圆钮管标签页，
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
    onReload: () -> Unit,
    onHome: () -> Unit,
    onBookmarks: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    onAbout: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }

    // 浮在网页上的栏做不了真玻璃（GeckoView 不能当取样源），
    // 但可以靠「几乎不透明的纯色 + 一圈描边 + 两层投影」把层次做出来：
    // 描边给出边界，投影给出高度，比死白压死白清楚得多。
    val cs = MochiTheme.colorScheme
    val barColor = if (cs.isDark) Color(0xF22B3337) else Color(0xF7FFFFFF)
    val barEdge = if (cs.isDark) Color(0x1FFFFFFF) else Color(0x14000000)
    val shadowAmbient = if (cs.isDark) Color(0x59000000) else Color(0x12000000)
    val shadowSpot = if (cs.isDark) Color(0x7A000000) else Color(0x24000000)

    val menuItems = persistentListOf(
        MochiItem(
            label = stringResource(R.string.menu_home),
            icon = { tint -> MochiIonicon("home", tint = tint, size = 20.dp) },
        ),
        MochiItem(
            label = stringResource(R.string.menu_bookmarks),
            icon = { tint -> MochiIonicon("bookmark", tint = tint, size = 20.dp) },
        ),
        MochiItem(
            label = stringResource(R.string.menu_history),
            icon = { tint -> MochiIonicon("time", tint = tint, size = 20.dp) },
        ),
        MochiItem(
            label = stringResource(R.string.menu_settings),
            icon = { tint -> MochiIonicon("cog", tint = tint, size = 20.dp) },
        ),
        MochiItem(
            label = stringResource(R.string.menu_about),
            icon = { tint -> MochiIonicon("information-circle", tint = tint, size = 20.dp) },
        ),
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 主胶囊：五个动作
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
            MochiBarIconButton(onClick = onBack, enabled = state.canBack) {
                MochiIonicon("chevron-back", contentDescription = stringResource(R.string.cd_back))
            }
            MochiBarIconButton(onClick = onForward, enabled = state.canForward) {
                MochiIonicon("chevron-forward", contentDescription = stringResource(R.string.cd_forward))
            }
            MochiBarIconButton(onClick = onReload) {
                MochiIonicon(
                    name = if (state.loading) "close" else "reload",
                    contentDescription = if (state.loading) stringResource(R.string.cd_stop)
                    else stringResource(R.string.cd_reload),
                )
            }
            MochiBarIconButton(onClick = onBookmarks) {
                MochiIonicon("bookmark", contentDescription = stringResource(R.string.menu_bookmarks))
            }
            MochiBarIconDropdown(
                expanded = menuOpen,
                onExpandedChange = { menuOpen = it },
                items = menuItems,
                onItemClick = { index ->
                    menuOpen = false
                    when (index) {
                        0 -> onHome()
                        1 -> onBookmarks()
                        2 -> onHistory()
                        3 -> onSettings()
                        4 -> onAbout()
                    }
                },
            ) {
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
