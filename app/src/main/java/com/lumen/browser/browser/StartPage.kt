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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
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
 * 起始页。
 *
 * 排版照 Safari：**没有品牌大字**，一上来就是内容。
 *  1. 收藏：4 列图标，一屏 8 个
 *  2. 隐私报告：一条卡，盾牌 + 数字
 *  3. 最近访问：同样是 4 列图标网格，一屏 8 个（不是竖排大卡片）
 *
 * 上一版把最近访问做成"横条大卡竖排"，一屏只放得下 4 个，翻起来又长又空，
 * 和 Safari 的网格观感差得最远，这一版全部改成网格。
 */
@Composable
fun StartPage(
    bookmarks: List<Bookmark>,
    history: List<HistoryEntry>,
    trackerCount: Int,
    onOpen: (String) -> Unit,
    onSearch: (String) -> Unit,
) {
    val cs = MochiTheme.colorScheme
    val pageColor = if (cs.isDark) Color(0xFF14191B) else Color(0xFFF3F6F7)
    val cardColor = if (cs.isDark) Color(0xFF232B2F) else Color.White
    val edge = if (cs.isDark) Color(0x1FFFFFFF) else Color(0x0F000000)
    val shadowAmbient = if (cs.isDark) Color(0x33000000) else Color(0x0A000000)
    val shadowSpot = if (cs.isDark) Color(0x40000000) else Color(0x14000000)

    val favorites = bookmarks.take(8)
    val recents = history.distinctBy { it.url }.take(8)

    Column(
        Modifier
            .fillMaxSize()
            .background(pageColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(16.dp))

        // ── 1. 收藏 ──────────────────────────────
        if (favorites.isNotEmpty()) {
            SectionLabel(stringResource(R.string.start_bookmarks))
            Spacer(Modifier.height(10.dp))
            TileGrid(
                items = favorites.map { it.url to it.title },
                cardColor = cardColor,
                edge = edge,
                onOpen = onOpen,
            )
            Spacer(Modifier.height(22.dp))
        }

        // ── 2. 隐私报告 ──────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = MochiRoundedRectangle(14.dp),
                    clip = false,
                    ambientColor = shadowAmbient,
                    spotColor = shadowSpot,
                )
                .background(cardColor, MochiRoundedRectangle(14.dp))
                .border(0.8.dp, edge, MochiRoundedRectangle(14.dp))
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0x1A34C759)),
                contentAlignment = Alignment.Center,
            ) {
                MochiIonicon(
                    name = "shield-checkmark",
                    tint = Color(0xFF34C759),
                    size = 19.dp,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.start_privacy_title),
                    fontSize = 15.sp,
                    color = cs.onSurface,
                )
                Text(
                    text = if (trackerCount > 0) {
                        stringResource(R.string.start_privacy_count, trackerCount)
                    } else {
                        stringResource(R.string.start_privacy_empty)
                    },
                    fontSize = 12.sp,
                    color = cs.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        // ── 3. 最近访问（4 列图标网格） ──────────────
        SectionLabel(stringResource(R.string.start_recent))
        Spacer(Modifier.height(10.dp))

        if (recents.isEmpty()) {
            Text(
                text = stringResource(R.string.start_empty),
                fontSize = 13.sp,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 6.dp),
            )
        } else {
            TileGrid(
                items = recents.map { it.url to it.title.ifBlank { it.url } },
                cardColor = cardColor,
                edge = edge,
                onOpen = onOpen,
            )
        }

        Spacer(Modifier.height(110.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        color = MochiTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 2.dp, bottom = 8.dp),
    )
}

/** 4 列图标网格，一行 4 个，行与行之间 16dp。 */
@Composable
private fun TileGrid(
    items: List<Pair<String, String>>,
    cardColor: Color,
    edge: Color,
    onOpen: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items.chunked(4).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { (url, title) ->
                    SiteTile(
                        url = url,
                        title = title,
                        cardColor = cardColor,
                        edge = edge,
                        onClick = { onOpen(url) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/**
 * 一个站点图标。
 *
 * 现在没有 favicon 缓存（要等内核把 icon 交出来，排 0.5），所以用
 * 「域名首字母 + 按域名算出来的固定浅色底」——同一站点每次进来颜色一样，
 * 比一片死灰或者一片同色的青字母有识别度。
 */
@Composable
private fun SiteTile(
    url: String,
    title: String,
    cardColor: Color,
    edge: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MochiTheme.colorScheme
    Column(
        modifier = modifier
            .clip(MochiRoundedRectangle(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .fillMaxWidth()
                .clip(MochiRoundedRectangle(14.dp))
                .background(if (cs.isDark) cardColor else tintOf(url))
                .border(0.8.dp, edge, MochiRoundedRectangle(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = letterOf(url, title),
                fontSize = 22.sp,
                color = if (cs.isDark) cs.onSurface else inkOf(url),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = cs.onSurface,
        )
    }
}

// ───────────────────────── 小工具 ─────────────────────────

private val pastel = listOf(
    Color(0xFFDCEBFF) to Color(0xFF17427A),
    Color(0xFFE3F2DE) to Color(0xFF215A22),
    Color(0xFFFFE7D6) to Color(0xFF7A3B12),
    Color(0xFFF3E2F7) to Color(0xFF5B2170),
    Color(0xFFFFE0E0) to Color(0xFF7A1E1E),
    Color(0xFFDDF1F0) to Color(0xFF13534F),
    Color(0xFFF1EAD9) to Color(0xFF5A4715),
)

private fun pick(url: String): Pair<Color, Color> {
    val host = runCatching { android.net.Uri.parse(url).host.orEmpty() }.getOrDefault("")
    var h = 0
    for (c in host) h = (h * 31 + c.code) and 0x7FFFFFFF
    return pastel[h % pastel.size]
}

private fun tintOf(url: String): Color = pick(url).first

private fun inkOf(url: String): Color = pick(url).second

private fun letterOf(url: String, title: String): String {
    val host = runCatching { android.net.Uri.parse(url).host.orEmpty() }.getOrDefault("")
    // 去掉 www. 再取首字母，不然一半站点都是 w
    val core = host.removePrefix("www.")
    val pick = core.firstOrNull { it.isLetterOrDigit() } ?: title.firstOrNull() ?: 'L'
    return pick.uppercase()
}
