package com.alforjadigital.ultimatefiles.ui.dualpanel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alforjadigital.ultimatefiles.R
import com.alforjadigital.ultimatefiles.core.model.PanelBarPosition
import com.alforjadigital.ultimatefiles.core.model.PanelId

const val MIN_PANELS = 2

/** Name shown for a panel: the folder it is in, or "Panel N" while it has not loaded one yet. */
@Composable
internal fun PanelEntry.folderName(): String {
    val state by viewModel.state.collectAsStateWithLifecycle()
    return state.breadcrumb.lastOrNull()?.label ?: stringResource(R.string.panel_tab_format, id.value + 1)
}

/**
 * The open panels as folder tabs, each in the colour of its panel. The chosen one is taller and joins the folder it
 * belongs to, and has an X to close it. The button at the end adds a panel; side by side, another one swaps the two
 * sides.
 */
@Composable
fun PanelTabs(
    panels: List<PanelEntry>,
    shownIndex: Int,
    /** Whether the panel shown is the one the drawer acts on; side by side, only one of the two is. */
    isActive: Boolean,
    position: PanelBarPosition,
    listState: LazyListState,
    canClose: Boolean,
    onSelect: (PanelId) -> Unit,
    onAdd: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    /** Drawn before the tabs; used for the drawer button where there is no room for a header. */
    leading: (@Composable () -> Unit)? = null,
    /** Null when there is no other side to swap with. */
    onSwap: (() -> Unit)? = null,
) {
    val atTop = position == PanelBarPosition.TOP
    LaunchedEffect(shownIndex, panels.size) {
        val info = listState.layoutInfo
        val inSight = info.visibleItemsInfo.any {
            it.index == shownIndex && it.offset >= info.viewportStartOffset && it.offset + it.size <= info.viewportEndOffset
        }
        // Leave the row still when the tab is already in sight.
        if (!inSight) listState.animateScrollToItem(shownIndex)
    }
    Row(modifier.fillMaxWidth().height(TAB_HEIGHT), verticalAlignment = Alignment.CenterVertically) {
        leading?.invoke()
        LazyRow(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxHeight().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = if (atTop) Alignment.Bottom else Alignment.Top,
        ) {
            itemsIndexed(panels, key = { _, entry -> entry.id.value }) { index, entry ->
                FolderTab(
                    entry = entry,
                    selected = index == shownIndex,
                    marked = index == shownIndex && isActive,
                    atTop = atTop,
                    onClick = { onSelect(entry.id) },
                    onClose = onClose.takeIf { index == shownIndex && canClose },
                )
            }
        }
        IconButton(onClick = onAdd) { Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.panel_new)) }
        if (onSwap != null) {
            IconButton(onClick = onSwap) { Icon(Icons.Filled.SwapHoriz, contentDescription = stringResource(R.string.panel_swap)) }
        }
    }
}

@Composable
private fun FolderTab(
    entry: PanelEntry,
    selected: Boolean,
    marked: Boolean,
    atTop: Boolean,
    onClick: () -> Unit,
    /** Null when the tab has no X: it is not the chosen one, or no more panels can be closed. */
    onClose: (() -> Unit)?,
) {
    val state by entry.viewModel.state.collectAsStateWithLifecycle()
    val tone = entry.tone
    Row(
        modifier = Modifier
            .widthIn(min = 72.dp, max = if (onClose == null) 200.dp else 232.dp)
            .height(if (selected) TAB_HEIGHT else LOW_TAB_HEIGHT)
            .clip(tabShape(atTop))
            .background(tone.container)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(start = 16.dp, end = if (onClose == null) 16.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        if (marked) Box(Modifier.size(8.dp).background(tone.strong, CircleShape))
        if (isOnServer(state.currentPath)) {
            Icon(Icons.Filled.CloudQueue, contentDescription = null, tint = tone.onContainer, modifier = Modifier.size(16.dp))
        }
        Text(
            text = entry.folderName(),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tone.onContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (onClose != null) ClosePanelButton(entry.folderName(), tone.onContainer, onClose)
    }
}

/** The X of a panel's tab. It asks first: it is next to the tab's own touch area, and easy to hit by mistake. */
@Composable
internal fun ClosePanelButton(folder: String, tint: Color, onClose: () -> Unit, modifier: Modifier = Modifier) {
    var asking by rememberSaveable { mutableStateOf(false) }
    IconButton(onClick = { asking = true }, modifier = modifier) {
        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.panel_close), tint = tint, modifier = Modifier.size(18.dp))
    }
    if (asking) {
        AlertDialog(
            onDismissRequest = { asking = false },
            title = { Text(stringResource(R.string.panel_close_title)) },
            text = { Text(stringResource(R.string.panel_close_message, folder)) },
            confirmButton = {
                TextButton(onClick = { asking = false; onClose() }) { Text(stringResource(R.string.action_close)) }
            },
            dismissButton = { TextButton(onClick = { asking = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

internal fun isOnServer(path: String?): Boolean = path != null && REMOTE_SCHEMES.any(path::startsWith)

/**
 * The outline of the folder under (or over) its tab. The corner next to the first tab goes from square, when the chosen
 * tab is right on it, to round as that tab moves away. [flush] is false when something is drawn before the tabs.
 */
@Composable
internal fun rememberFolderShape(tabs: LazyListState, shownIndex: Int, position: PanelBarPosition, flush: Boolean = true): Shape {
    val density = LocalDensity.current
    val corner: Dp by remember(tabs, shownIndex, density, flush) {
        derivedStateOf {
            val tab = tabs.layoutInfo.visibleItemsInfo.firstOrNull { it.index == shownIndex }
            if (tab == null || !flush) FOLDER_CORNER else with(density) { tab.offset.toDp() }.coerceIn(0.dp, FOLDER_CORNER)
        }
    }
    return if (position == PanelBarPosition.TOP) {
        RoundedCornerShape(topStart = corner, topEnd = FOLDER_CORNER)
    } else {
        RoundedCornerShape(topStart = FOLDER_CORNER, topEnd = FOLDER_CORNER, bottomEnd = FOLDER_CORNER, bottomStart = corner)
    }
}

private fun tabShape(atTop: Boolean): Shape =
    if (atTop) RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp) else RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp)

private val REMOTE_SCHEMES = listOf("dav://", "sftp://", "smb://")
private val TAB_HEIGHT = 48.dp
private val LOW_TAB_HEIGHT = 42.dp
private val FOLDER_CORNER = 24.dp
