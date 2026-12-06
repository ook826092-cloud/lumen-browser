package com.lumen.browser.browser

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lumen.browser.R
import com.lumen.browser.core.search.CustomEngine
import com.lumen.browser.core.search.SearchProvider
import com.lumen.browser.core.store.AppSettings
import com.lumen.browser.core.store.Bookmark
import com.lumen.browser.core.store.HistoryEntry
import com.lumen.browser.core.store.RedirectMode

// ───────────────────────── 面板外壳 ─────────────────────────

@Composable
internal fun PanelScaffold(
    title: String,
    onDismiss: () -> Unit,
    actions: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                actions()
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close))
                }
            }
            HorizontalDivider()
            content()
        }
    }
}

// ───────────────────────── 标签页 ─────────────────────────

@Composable
fun TabsPanel(
    tabs: TabManager,
    onSelect: (Int) -> Unit,
    onNew: () -> Unit,
    onClose: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    PanelScaffold(
        title = stringResource(R.string.tabs_title),
        onDismiss = onDismiss,
        actions = {
            IconButton(onClick = onNew) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.tab_new))
            }
        },
    ) {
        LazyColumn(Modifier.fillMaxSize()) {
            itemsIndexed(tabs.tabs) { index, tab ->
                val selected = index == tabs.currentIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (selected) MaterialTheme.colorScheme.surfaceVariant
                            else MaterialTheme.colorScheme.background
                        )
                        .clickable { onSelect(index) }
                        .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = tab.state.title.ifBlank {
                                tab.state.url.ifBlank { stringResource(R.string.tab_new) }
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (tab.state.url.isNotBlank()) {
                            Text(
                                text = tab.state.url,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    IconButton(onClick = { onClose(index) }) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = stringResource(R.string.tab_close),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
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
            LazyColumn(Modifier.fillMaxSize()) {
                items(bookmarks, key = { it.url }) { bookmark ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(bookmark.url) }
                            .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = bookmark.title,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = bookmark.url,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(onClick = { onDelete(bookmark.url) }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.action_delete),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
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
                TextButton(onClick = onClear) { Text(stringResource(R.string.history_clear)) }
            }
        },
    ) {
        if (entries.isEmpty()) {
            EmptyHint(stringResource(R.string.history_empty))
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(entries, key = { it.url }) { entry ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(entry.url) }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = entry.title.ifBlank { entry.url },
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = entry.url,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                }
            }
        }
    }
}

// ───────────────────────── 设置 ─────────────────────────

@Composable
fun SettingsPanel(
    settings: AppSettings,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var showAdd by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newUrl by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }

    PanelScaffold(title = stringResource(R.string.settings_title), onDismiss = onDismiss) {
        LazyColumn(Modifier.fillMaxSize()) {
            item { SectionTitle(stringResource(R.string.set_search_engine)) }
            items(settings.engines, key = { it.id }) { engine ->
                RadioRow(
                    label = engine.label(context),
                    selected = settings.searchEngine.id == engine.id,
                    onClick = { settings.applySearchEngine(engine) },
                    trailing = if (engine is CustomEngine) {
                        {
                            IconButton(onClick = { settings.removeCustomEngine(engine.id) }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = stringResource(R.string.action_delete),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    } else null,
                )
            }
            item {
                TextButton(
                    onClick = {
                        newName = ""
                        newUrl = ""
                        invalid = false
                        showAdd = true
                    },
                    modifier = Modifier.padding(start = 12.dp),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(stringResource(R.string.set_search_custom_add))
                }
            }

            item { SectionTitle(stringResource(R.string.set_redirect)) }
            items(RedirectMode.entries.toList()) { mode ->
                RadioRow(
                    label = stringResource(
                        when (mode) {
                            RedirectMode.SMART -> R.string.redirect_smart
                            RedirectMode.STRICT -> R.string.redirect_strict
                            RedirectMode.OFF -> R.string.redirect_off
                        }
                    ),
                    selected = settings.redirectMode == mode,
                    onClick = { settings.applyRedirectMode(mode) },
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.set_max_redirects),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = { settings.applyMaxRedirects(settings.maxRedirects - 1) },
                        enabled = settings.maxRedirects > 1,
                    ) { Text("−") }
                    Text(
                        text = settings.maxRedirects.toString(),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    TextButton(
                        onClick = { settings.applyMaxRedirects(settings.maxRedirects + 1) },
                        enabled = settings.maxRedirects < 20,
                    ) { Text("+") }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.set_unwrap),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                    Switch(
                        checked = settings.unwrapTracking,
                        onCheckedChange = { settings.applyUnwrapTracking(it) },
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(stringResource(R.string.set_search_custom_add)) },
            text = {
                Column {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text(stringResource(R.string.set_search_custom_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newUrl,
                        onValueChange = { newUrl = it; invalid = false },
                        label = { Text(stringResource(R.string.set_search_custom_url)) },
                        placeholder = { Text(stringResource(R.string.set_search_custom_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (invalid) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.set_search_custom_invalid),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (settings.addCustomEngine(newName, newUrl)) {
                        showAdd = false
                    } else {
                        invalid = true
                    }
                }) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 4.dp),
    )
}

@Composable
private fun RadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        trailing?.invoke()
        RadioButton(selected = selected, onClick = onClick)
    }
}

@Composable
private fun EmptyHint(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
