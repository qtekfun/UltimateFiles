package com.alforjadigital.ultimatefiles.ui.browser

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import com.alforjadigital.ultimatefiles.ui.theme.LocalPanelTone
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.alforjadigital.ultimatefiles.R
import com.alforjadigital.ultimatefiles.ui.components.PanelTopBar
import com.alforjadigital.ultimatefiles.core.model.BreadcrumbSegment
import com.alforjadigital.ultimatefiles.core.model.SortField
import com.alforjadigital.ultimatefiles.core.model.SortOrder
import com.alforjadigital.ultimatefiles.core.model.ViewMode
import com.alforjadigital.ultimatefiles.ui.components.BreadcrumbBar
import com.alforjadigital.ultimatefiles.ui.components.labelRes

/**
 * Top of the folder at rest: its name and how many items it shows, new folder, search and the overflow menu, with the
 * path and the order of the list underneath.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserTopBar(
    segments: List<BreadcrumbSegment>,
    sortOrder: SortOrder,
    viewMode: ViewMode,
    searchQuery: String?,
    onSegmentClick: (BreadcrumbSegment) -> Unit,
    onSearchClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onNewFolder: () -> Unit,
    onNewFile: () -> Unit,
    onSortSelected: (SortField) -> Unit,
    onSelectAll: () -> Unit,
    onToggleViewMode: () -> Unit,
    modifier: Modifier = Modifier,
    /** Null where the folder cannot be analysed (a server, an archive). */
    onAnalyze: (() -> Unit)? = null,
    /** Entries in the list; null while they are not known. */
    itemCount: Int? = null,
    /** False where the order is fixed, which hides the button to change it. */
    sortable: Boolean = true,
    /** False where nothing can be created, which hides new folder and new file. */
    canCreate: Boolean = true,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
) {
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    val content = LocalPanelTone.current.onContainer
    Surface(color = Color.Transparent, contentColor = content, modifier = modifier) {
        Column {
            PanelTopBar(
                windowInsets = windowInsets,
                containerColor = Color.Transparent,
                titleColor = content,
                navigationIconColor = content,
                actionIconColor = content,
                title = {
                    if (searchQuery == null) {
                        FolderTitle(segments.lastOrNull()?.label.orEmpty(), itemCount)
                    } else {
                        val focus = remember { FocusRequester() }
                        LaunchedEffect(Unit) { focus.requestFocus() }
                        TextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            placeholder = { Text(stringResource(R.string.search_hint)) },
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = content,
                                unfocusedTextColor = content,
                                cursorColor = content,
                                focusedPlaceholderColor = content,
                                unfocusedPlaceholderColor = content,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            modifier = Modifier.fillMaxWidth().focusRequester(focus),
                        )
                    }
                },
                navigationIcon = {
                    if (searchQuery != null) {
                        IconButton(onClick = onSearchClick) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close_search))
                        }
                    }
                },
                actions = {
                    if (searchQuery == null) {
                        if (canCreate) {
                            IconButton(onClick = onNewFolder) {
                                Icon(Icons.Filled.CreateNewFolder, contentDescription = stringResource(R.string.action_new_folder))
                            }
                        }
                        IconButton(onClick = onSearchClick) {
                            Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.action_search))
                        }
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.action_more))
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            if (canCreate) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.action_new_file)) },
                                    onClick = { menuOpen = false; onNewFile() },
                                )
                                HorizontalDivider()
                            }
                            DropdownMenuItem(
                                text = {
                                    Text(stringResource(if (viewMode == ViewMode.LIST) R.string.action_view_grid else R.string.action_view_list))
                                },
                                onClick = { menuOpen = false; onToggleViewMode() },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_select_all)) },
                                onClick = { menuOpen = false; onSelectAll() },
                            )
                            if (onAnalyze != null) {
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.action_analyze_size)) },
                                    onClick = { menuOpen = false; onAnalyze() },
                                )
                            }
                        }
                    }
                },
            )
            PathRow(segments, onSegmentClick, sortOrder = sortOrder.takeIf { sortable }, onSortSelected = onSortSelected)
        }
    }
}

/**
 * The way to this folder and, at the end, the order the list is in, which can be changed from here. It stays put while
 * items are selected, so that the list does not move, but then it does nothing.
 */
@Composable
internal fun PathRow(
    segments: List<BreadcrumbSegment>,
    onSegmentClick: (BreadcrumbSegment) -> Unit,
    /** Null where the order is fixed or cannot be changed now. */
    sortOrder: SortOrder?,
    onSortSelected: (SortField) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(modifier.fillMaxWidth().height(44.dp).padding(start = 12.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        BreadcrumbBar(segments = segments, onSegmentClick = onSegmentClick, enabled = enabled, modifier = Modifier.weight(1f))
        if (sortOrder != null) {
            val arrow = if (sortOrder.ascending) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward
            Box {
                TextButton(
                    onClick = { menuOpen = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = LocalPanelTone.current.onContainer),
                ) {
                    Text(stringResource(sortOrder.field.labelRes()))
                    Icon(
                        arrow,
                        contentDescription = stringResource(R.string.action_sort_by),
                        modifier = Modifier.padding(start = 4.dp).size(16.dp),
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    SortField.entries.forEach { field ->
                        DropdownMenuItem(
                            text = { Text(stringResource(field.labelRes())) },
                            trailingIcon = { if (field == sortOrder.field) Icon(arrow, contentDescription = null) },
                            onClick = { menuOpen = false; onSortSelected(field) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderTitle(name: String, itemCount: Int?) {
    Column {
        Text(
            text = name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (itemCount != null) {
            Text(pluralStringResource(R.plurals.item_count, itemCount, itemCount), style = MaterialTheme.typography.bodySmall, maxLines = 1)
        }
    }
}
