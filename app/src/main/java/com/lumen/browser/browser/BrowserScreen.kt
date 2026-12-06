package com.lumen.browser.browser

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.lumen.browser.BuildConfig
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

/**
 * 浏览器主界面。
 *
 * 布局照 Safari：地址栏在最上面，工具栏在最下面，中间全是网页。
 * M0 只有一个标签页，所以状态直接挂在 composable 上。
 */
@Composable
fun BrowserScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val runtime = remember { Gecko.runtime(context) }
    val state = remember { BrowserUiState() }

    val session = remember {
        GeckoSession().apply {
            progressDelegate = object : GeckoSession.ProgressDelegate {
                override fun onPageStart(session: GeckoSession, url: String) {
                    state.loading = true
                }

                override fun onPageStop(session: GeckoSession, success: Boolean) {
                    state.loading = false
                    state.progress = 0
                }

                override fun onProgressChange(session: GeckoSession, progress: Int) {
                    state.progress = progress
                }
            }

            navigationDelegate = object : GeckoSession.NavigationDelegate {
                override fun onLocationChange(
                    session: GeckoSession,
                    url: String?,
                    perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>,
                    hasUserGesture: Boolean,
                ) {
                    if (url.isNullOrBlank()) return
                    state.url = url
                    // 用户正在敲地址栏时别抢输入框
                    if (!state.editing) state.input = url
                }

                // GeckoView 161 起，前进/后退能力只能从回调拿，session 上没有 canGoBack()
                override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                    state.canBack = canGoBack
                }

                override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                    state.canForward = canGoForward
                }
            }

            contentDelegate = object : GeckoSession.ContentDelegate {
                override fun onTitleChange(session: GeckoSession, title: String?) {
                    state.title = title.orEmpty()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        session.open(runtime)
        session.loadUri(state.url)
    }

    DisposableEffect(Unit) {
        onDispose {
            session.close()
        }
    }

    BackHandler(enabled = state.canBack) {
        session.goBack()
    }

    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AddressBar(
            state = state,
            onSubmit = {
                val target = state.normalize(state.input)
                state.editing = false
                state.input = target
                session.loadUri(target)
            },
        )

        Box(Modifier.weight(1f)) {
            AndroidView(
                factory = { ctx ->
                    GeckoView(ctx).apply { setSession(session) }
                },
                modifier = Modifier.fillMaxSize(),
            )

            if (state.progress in 1..99) {
                LinearProgressIndicator(
                    progress = { state.progress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .align(Alignment.TopCenter),
                )
            }
        }

        BottomToolbar(
            state = state,
            onBack = { session.goBack() },
            onForward = { session.goForward() },
            onHome = {
                state.editing = false
                state.input = state.homepage
                session.loadUri(state.homepage)
            },
            onReload = { if (state.loading) session.stop() else session.reload() },
        )
    }
}

// ───────────────────────── 地址栏 ─────────────────────────

@Composable
private fun AddressBar(state: BrowserUiState, onSubmit: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val secure = state.url.startsWith("https://")
            Icon(
                imageVector = if (secure) Icons.Filled.Lock else Icons.Filled.LockOpen,
                contentDescription = if (secure) "安全连接" else "非安全连接",
                modifier = Modifier.size(15.dp),
                tint = if (secure) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline,
            )

            Spacer(Modifier.width(10.dp))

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
                        text = "搜索或输入网址",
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

            IconButton(onClick = onSubmit) {
                Icon(
                    imageVector = if (state.loading) Icons.Filled.Close else Icons.Filled.Refresh,
                    contentDescription = if (state.loading) "停止" else "刷新",
                )
            }
        }

        // 页面标题，有就显示一行，没有就不占地方
        if (state.title.isNotBlank()) {
            Text(
                text = state.title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 6.dp),
            )
        }
    }
}

// ───────────────────────── 底部工具栏 ─────────────────────────

@Composable
private fun BottomToolbar(
    state: BrowserUiState,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onHome: () -> Unit,
    onReload: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    var aboutOpen by remember { mutableStateOf(false) }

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
                    contentDescription = "后退",
                    tint = tint(state.canBack),
                )
            }
            IconButton(onClick = onForward, enabled = state.canForward) {
                Icon(
                    Icons.Filled.ArrowForward,
                    contentDescription = "前进",
                    tint = tint(state.canForward),
                )
            }
            IconButton(onClick = onHome) {
                Icon(Icons.Filled.Home, contentDescription = "主页")
            }
            IconButton(onClick = onReload) {
                Icon(Icons.Filled.Refresh, contentDescription = "刷新")
            }

            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "更多")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("主页") },
                        onClick = {
                            menuOpen = false
                            onHome()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("关于 Lumen") },
                        onClick = {
                            menuOpen = false
                            aboutOpen = true
                        },
                    )
                }
            }
        }
    }

    if (aboutOpen) {
        AlertDialog(
            onDismissRequest = { aboutOpen = false },
            title = { Text("Lumen / 流光") },
            text = {
                Column {
                    Text("版本 ${BuildConfig.VERSION_NAME}")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "内核 GeckoView ${BuildConfig.GECKO_VERSION}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Apache-2.0 · 开源浏览器",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { aboutOpen = false }) { Text("好") }
            },
        )
    }
}

@Composable
private fun tint(enabled: Boolean) =
    if (enabled) MaterialTheme.colorScheme.onSurface
    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
