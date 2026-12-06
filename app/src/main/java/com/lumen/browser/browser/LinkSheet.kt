package com.lumen.browser.browser

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumen.browser.R
import com.lumen.browser.core.UrlDisplay
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.theme.MochiTheme

/**
 * 长按网页元素后能做什么。
 *
 * 只传数据不传回调，回调由 [LinkSheet] 用参数拿，方便上层接到
 * 标签管理 / 下载器 / 剪贴板上去。
 *
 * @param type 见 [LinkKind]
 * @param url 链接地址或图片/视频源地址
 * @param text 链接文字 / 被选中的文字
 * @param title 元素标题（通常就是 alt 或文字内容）
 */
data class LongPressTarget(
    val kind: LinkKind,
    val url: String?,
    val text: String?,
    val title: String?,
)

enum class LinkKind { LINK, IMAGE, VIDEO, TEXT }

/**
 * 长按菜单。
 *
 * 从屏幕底部升起来一张卡片，四类元素给不同的动作组合：
 * 链接四条、图片三条、视频两条、文字两条。
 *
 * 为什么不是从手指位置弹出气泡：气泡在长内容页里经常被屏幕边缘切掉一半，
 * iOS Safari / Eddy 也都用底部卡片，手指离得远但每条都能点准。
 */
@Composable
fun LinkSheet(
    target: LongPressTarget,
    onDismiss: () -> Unit,
    onOpenNewTab: (String) -> Unit,
    onCopy: (String) -> Unit,
    onDownload: (String) -> Unit,
    onShare: (String) -> Unit,
    onSearch: (String) -> Unit,
) {
    val cs = MochiTheme.colorScheme
    val cardColor = if (cs.isDark) Color(0xFF232B2F) else Color.White
    val edge = if (cs.isDark) Color(0x1FFFFFFF) else Color(0x0F000000)

    val rise = remember { Animatable(0f) }
    LaunchedEffect(Unit) { rise.animateTo(1f, tween(240, easing = FastOutSlowInEasing)) }
    var closing by remember { mutableStateOf(false) }
    LaunchedEffect(closing) {
        if (closing) {
            rise.animateTo(0f, tween(150))
            onDismiss()
        }
    }

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.20f * rise.value))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { closing = true },
        )

        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .graphicsLayer {
                    translationY = (1f - rise.value) * 260.dp.toPx()
                    alpha = rise.value
                },
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .shadow(22.dp, RoundedCornerShape(16.dp), clip = false)
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardColor)
                    .border(0.8.dp, edge, RoundedCornerShape(16.dp)),
            ) {
                // 顶部：这是什么东西
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(cs.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        MochiIonicon(
                            name = when (target.kind) {
                                LinkKind.IMAGE -> "image"
                                LinkKind.VIDEO -> "play"
                                LinkKind.LINK -> "link"
                                LinkKind.TEXT -> "text"
                            },
                            size = 17.dp,
                            tint = cs.primary,
                            contentDescription = null,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = target.url?.let { UrlDisplay.mainDomain(it) }
                                ?: target.title?.take(40)
                                ?: stringResource(R.string.link_sheet_title),
                            fontSize = 14.sp,
                            color = cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val sub = target.title?.takeIf { it.isNotBlank() } ?: target.text
                        if (sub != null) {
                            Text(
                                text = sub,
                                fontSize = 11.sp,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Box(Modifier.fillMaxWidth().padding(start = 14.dp).height(0.5.dp).background(edge))

                Column(
                    Modifier
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    // 文字类：只有复制和搜索
                    if (target.kind == LinkKind.TEXT) {
                        val text = target.text ?: target.title.orEmpty()
                        SheetAction("copy", stringResource(R.string.action_copy)) { onCopy(text); closing = true }
                        SheetAction("search", stringResource(R.string.action_search_text)) { onSearch(text); closing = true }
                    }

                    // 链接类
                    if (target.kind == LinkKind.LINK && !target.url.isNullOrBlank()) {
                        val url = target.url
                        SheetAction("add", stringResource(R.string.action_open_new_tab)) { onOpenNewTab(url); closing = true }
                        SheetAction("link", stringResource(R.string.action_copy_link)) { onCopy(url); closing = true }
                        SheetAction("download", stringResource(R.string.action_download_link)) { onDownload(url); closing = true }
                        SheetAction("share", stringResource(R.string.action_share)) { onShare(url); closing = true }
                    }

                    // 图片类
                    if (target.kind == LinkKind.IMAGE && !target.url.isNullOrBlank()) {
                        val url = target.url
                        SheetAction("download", stringResource(R.string.action_save_image)) { onDownload(url); closing = true }
                        SheetAction("image", stringResource(R.string.action_open_image)) { onOpenNewTab(url); closing = true }
                        SheetAction("copy", stringResource(R.string.action_copy_image_link)) { onCopy(url); closing = true }
                    }

                    // 视频类
                    if (target.kind == LinkKind.VIDEO && !target.url.isNullOrBlank()) {
                        val url = target.url
                        SheetAction("download", stringResource(R.string.action_download_video)) { onDownload(url); closing = true }
                        SheetAction("copy", stringResource(R.string.action_copy_link)) { onCopy(url); closing = true }
                    }
                }
            }

            // 取消：单独一条，和上面隔 8dp（iOS 的 action sheet 就是这个排法）
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(16.dp, RoundedCornerShape(16.dp), clip = false)
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardColor)
                    .border(0.8.dp, edge, RoundedCornerShape(16.dp))
                    .clickable { closing = true },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    fontSize = 16.sp,
                    color = cs.primary,
                )
            }
        }
    }
}

@Composable
private fun SheetAction(icon: String, label: String, onClick: () -> Unit) {
    val cs = MochiTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        MochiIonicon(name = icon, size = 19.dp, tint = cs.onSurface, contentDescription = null)
        Spacer(Modifier.width(14.dp))
        Text(text = label, fontSize = 16.sp, color = cs.onSurface)
    }
}
