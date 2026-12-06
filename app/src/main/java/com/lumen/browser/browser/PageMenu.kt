package com.lumen.browser.browser

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumen.browser.R
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.theme.MochiTheme

/**
 * 页面菜单（对应 Safari 的 `aA` 菜单）。
 *
 * 结构照 35.2 定稿：**分组卡片**，不是一长条列表。
 *   ┌ 第一组：桌面版 / 隐私报告 / 翻译 / 隐藏干扰项
 *   ├ 第二组：网站设置 / 内容拦截
 *   ├ 第三组：字号条
 *   └ 第四组：显示阅读器（唯一蓝色主按钮）
 *
 * 从底栏"菜单"按钮的位置向上长出，背景压一层浅黑，点空白关掉。
 */
@Composable
fun PageMenu(
    visible: Boolean,
    onDismiss: () -> Unit,
    desktopMode: Boolean,
    onToggleDesktop: () -> Unit,
    trackerCount: Int,
    blockersOn: Boolean,
    onToggleBlockers: () -> Unit,
    textScale: Int,
    onTextScale: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHistory: () -> Unit,
    onAction: (PageMenuAction) -> Unit,
) {
    val cs = MochiTheme.colorScheme
    val cardColor = if (cs.isDark) Color(0xFF23282B) else Color(0xFFFFFFFF)
    val edge = if (cs.isDark) Color(0x1FFFFFFF) else Color(0x12000000)
    val shadowAmbient = if (cs.isDark) Color(0x66000000) else Color(0x14000000)
    val shadowSpot = if (cs.isDark) Color(0x8A000000) else Color(0x26000000)

    Box(Modifier.fillMaxSize()) {
        // 点空白关掉。indication = null 免掉那圈灰色水波纹。
        AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0x33000000))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )
        }

        AnimatedVisibility(
            visible = visible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // 第一组
                MenuCard(cardColor, edge, shadowAmbient, shadowSpot) {
                    MenuRow(
                        icon = "desktop",
                        title = stringResource(R.string.menu_desktop_site),
                        value = if (desktopMode) stringResource(R.string.menu_on) else null,
                        onClick = onToggleDesktop,
                    )
                    MenuDivider(edge)
                    MenuRow(
                        icon = "shield-checkmark",
                        title = stringResource(R.string.menu_privacy_report),
                        value = trackerCount.toString(),
                        onClick = { onAction(PageMenuAction.PRIVACY_REPORT) },
                    )
                    MenuDivider(edge)
                    MenuRow(
                        icon = "language",
                        title = stringResource(R.string.menu_translate),
                        onClick = { onAction(PageMenuAction.TRANSLATE) },
                    )
                    MenuDivider(edge)
                    MenuRow(
                        icon = "eye-off",
                        title = stringResource(R.string.menu_hide_distractions),
                        onClick = { onAction(PageMenuAction.HIDE_DISTRACTIONS) },
                    )
                }

                // 第二组
                MenuCard(cardColor, edge, shadowAmbient, shadowSpot) {
                    MenuRow(
                        icon = "options",
                        title = stringResource(R.string.menu_site_settings),
                        onClick = { onAction(PageMenuAction.SITE_SETTINGS) },
                    )
                    MenuDivider(edge)
                    MenuRow(
                        icon = "ban",
                        title = stringResource(R.string.menu_content_blockers),
                        value = stringResource(if (blockersOn) R.string.menu_on else R.string.menu_off),
                        onClick = onToggleBlockers,
                    )
                    MenuDivider(edge)
                    MenuRow(
                        icon = "cog",
                        title = stringResource(R.string.menu_browser_settings),
                        onClick = onOpenSettings,
                    )
                    MenuDivider(edge)
                    MenuRow(
                        icon = "time",
                        title = stringResource(R.string.menu_history),
                        onClick = onOpenHistory,
                    )
                }

                // 第三组：字号条。Safari 是常驻的，不是二级菜单。
                MenuCard(cardColor, edge, shadowAmbient, shadowSpot) {
                    TextScaleRow(
                        scale = textScale,
                        onScale = onTextScale,
                        tint = cs.onSurface,
                    )
                }

                // 第四组：唯一的主按钮
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(
                            elevation = 12.dp,
                            shape = CircleShape,
                            clip = false,
                            ambientColor = shadowAmbient,
                            spotColor = shadowSpot,
                        )
                        .background(Color(0xFF0A84FF), CircleShape)
                        .border(0.8.dp, Color(0x33FFFFFF), CircleShape)
                        .clickable { onAction(PageMenuAction.SHOW_READER) },
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MochiIonicon("book", tint = Color.White, size = 19.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.menu_show_reader),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuCard(
    color: Color,
    edge: Color,
    shadowAmbient: Color,
    shadowSpot: Color,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(18.dp),
                clip = false,
                ambientColor = shadowAmbient,
                spotColor = shadowSpot,
            )
            .background(color, RoundedCornerShape(18.dp))
            .border(0.8.dp, edge, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp)),
    ) {
        content()
    }
}

@Composable
private fun MenuRow(
    icon: String,
    title: String,
    value: String? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MochiIonicon(icon, tint = MochiTheme.colorScheme.onSurfaceVariant, size = 20.dp)
        Spacer(Modifier.width(14.dp))
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
            color = MochiTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        if (value != null) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = MochiTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MenuDivider(edge: Color) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = 50.dp)
            .height(0.7.dp)
            .background(edge),
    )
}

/** 字号条：小 A —— 滑块 —— 大 A，5 档。 */
@Composable
private fun TextScaleRow(
    scale: Int,
    onScale: (Int) -> Unit,
    tint: Color,
) {
    val steps = listOf(80, 90, 100, 110, 125)
    val index = steps.indexOfFirst { it >= scale }.let { if (it < 0) steps.lastIndex else it }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "A",
            fontSize = 13.sp,
            color = tint.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.width(10.dp))

        // 五段刻度，点哪段跳哪档，比 Slider 更好按。
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            steps.forEachIndexed { i, value ->
                val selected = i == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) tint
                            else tint.copy(alpha = 0.18f),
                        )
                        .clickable { onScale(value) },
                )
            }
        }

        Spacer(Modifier.width(10.dp))
        Text(
            text = "$scale%",
            fontSize = 12.sp,
            color = tint.copy(alpha = 0.55f),
            textAlign = TextAlign.End,
            modifier = Modifier.width(40.dp),
        )
        Text(
            text = "A",
            fontSize = 19.sp,
            color = tint,
            fontWeight = FontWeight.Medium,
        )
    }
}

/** 菜单里点下去的动作，交给 BrowserScreen 分发。 */
enum class PageMenuAction {
    PRIVACY_REPORT,
    TRANSLATE,
    HIDE_DISTRACTIONS,
    SITE_SETTINGS,
    SHOW_READER,
}
