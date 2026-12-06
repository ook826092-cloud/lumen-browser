package com.lumen.browser.browser

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumen.browser.R
import com.lumen.browser.core.store.Bookmark
import com.lumen.browser.core.store.HistoryEntry
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiTheme

/**
 * 起始页（照 34.4 的定稿：纵向卡片流，不是列表）。
 *
 * 从上到下：
 *   1. 收藏（4 列圆角图标）
 *   2. 隐私报告（盾牌 + 具体数字）
 *   3. 最近访问（横条大卡：左图标 + 右标题和域名）
 *
 * Safari 的搜索框在起始页底部；我们的搜索入口是顶部那条胶囊（点开进输入态），
 * 位置不同但作用一样，不再在页面里重复放一个搜索框。
 */
@Composable
fun StartPage(
    bookmarks: List<Bookmark>,
    history: List<HistoryEntry>,
    trackerCount: Int,
    onOpen: (String) -> Unit,
    onSearch: (String) -> Unit,
) {
    val dark = MochiTheme.colorScheme.isDark
    val pageColor = if (dark) MaterialTheme.colorScheme.background else Color(0xFFF3F7F8)
    val cardColor = if (dark) Color(0xFF23282B) else Color.White
    val edge = if (dark) Color(0x1FFFFFFF) else Color(0x0F000000)
    val shadowAmbient = if (dark) Color(0x33000000) else Color(0x0A000000)
    val shadowSpot = if (dark) Color(0x40000000) else Color(0x14000000)

    Surface(
        color = pageColor,
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
        ) {
            // 品牌只留一行小字，把上半屏让给内容（Safari 起始页没有大字标题）
            Text(
                text = "Lumen",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )

            Spacer(Modifier.height(24.dp))

            // ── 1. 收藏 ──────────────────────────────
            if (bookmarks.isNotEmpty()) {
                SectionLabel(stringResource(R.string.start_bookmarks))
                Spacer(Modifier.height(14.dp))
                bookmarks.take(8).chunked(4).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        row.forEach { bookmark ->
                            FavoriteTile(
                                bookmark = bookmark,
                                onClick = { onOpen(bookmark.url) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                    Spacer(Modifier.height(18.dp))
                }
                Spacer(Modifier.height(6.dp))
            }

            // ── 2. 隐私报告 ──────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 10.dp,
                        shape = MochiRoundedRectangle(18.dp),
                        clip = false,
                        ambientColor = shadowAmbient,
                        spotColor = shadowSpot,
                    )
                    .background(cardColor, MochiRoundedRectangle(18.dp))
                    .border(0.8.dp, edge, MochiRoundedRectangle(18.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0x1A34C759)),
                    contentAlignment = Alignment.Center,
                ) {
                    MochiIonicon(
                        name = "shield-checkmark",
                        tint = Color(0xFF34C759),
                        size = 20.dp,
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.start_privacy_title),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = if (trackerCount > 0) {
                            stringResource(R.string.start_privacy_count, trackerCount)
                        } else {
                            stringResource(R.string.start_privacy_empty)
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // ── 3. 最近访问 ──────────────────────────
            SectionLabel(stringResource(R.string.start_recent))
            Spacer(Modifier.height(14.dp))

            if (history.isEmpty()) {
                Text(
                    text = stringResource(R.string.start_empty),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 10.dp),
                )
            } else {
                history.take(6).forEach { entry ->
                    RecentCard(
                        entry = entry,
                        cardColor = cardColor,
                        edge = edge,
                        shadowAmbient = shadowAmbient,
                        shadowSpot = shadowSpot,
                        onClick = { onOpen(entry.url) },
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }

            Spacer(Modifier.height(90.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

/** 4 列收藏图标：圆角方块 + 两行小字，照 Safari 的 Favorites。 */
@Composable
private fun FavoriteTile(
    bookmark: Bookmark,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(MochiRoundedRectangle(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .fillMaxWidth(0.86f)
                .clip(MochiRoundedRectangle(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = bookmark.title.take(1).uppercase(),
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = bookmark.title,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** 最近访问：横条大卡，左边一个圆角站标，右边标题 + 域名。 */
@Composable
private fun RecentCard(
    entry: HistoryEntry,
    cardColor: Color,
    edge: Color,
    shadowAmbient: Color,
    shadowSpot: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = MochiRoundedRectangle(16.dp),
                clip = false,
                ambientColor = shadowAmbient,
                spotColor = shadowSpot,
            )
            .background(cardColor, MochiRoundedRectangle(16.dp))
            .border(0.8.dp, edge, MochiRoundedRectangle(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(MochiRoundedRectangle(11.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = (entry.title.ifBlank { entry.url }).take(1).uppercase(),
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = entry.title.ifBlank { entry.url },
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = hostOf(entry.url),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun hostOf(url: String): String =
    runCatching { android.net.Uri.parse(url).host ?: url }.getOrDefault(url)
