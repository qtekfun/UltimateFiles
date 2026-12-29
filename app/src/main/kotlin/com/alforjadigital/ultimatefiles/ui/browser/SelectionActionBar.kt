package com.alforjadigital.ultimatefiles.ui.browser

import com.alforjadigital.ultimatefiles.ui.components.dockBottomInsets
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.Alignment
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.alforjadigital.ultimatefiles.R
import com.alforjadigital.ultimatefiles.core.util.formatBytes
import com.alforjadigital.ultimatefiles.ui.dualpanel.CopyTarget
import com.alforjadigital.ultimatefiles.ui.theme.LocalPanelTone
import com.alforjadigital.ultimatefiles.ui.components.PanelTopBar

/** Contextual action bar that replaces the top bar while items are selected: close, counter and select all. */
@Composable
fun SelectionActionBar(
    selectedCount: Int,
    onClearSelection: () -> Unit,
    onSelectAll: () -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    /** What the selected files add up to; null when that is not known, as with folders. */
    selectedBytes: Long? = null,
) {
    val content = LocalPanelTone.current.onContainer
    PanelTopBar(
        modifier = modifier,
        windowInsets = windowInsets,
        containerColor = Color.Transparent,
        titleColor = content,
        navigationIconColor = content,
        actionIconColor = content,
        title = {
            Column {
                Text(stringResource(R.string.selection_count, selectedCount), maxLines = 1, overflow = TextOverflow.Ellipsis)
                selectedBytes?.let { Text(formatBytes(it), style = MaterialTheme.typography.bodySmall) }
            }
        },
        navigationIcon = {
            IconButton(onClick = onClearSelection) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_clear_selection))
            }
        },
        actions = {
            IconButton(onClick = onSelectAll) {
                Icon(Icons.Filled.SelectAll, contentDescription = stringResource(R.string.action_select_all))
            }
        },
    )
}

/**
 * The actions on the selected items, docked under the list: the usual ones in sight and an overflow with the rest,
 * some of which only make sense for a single item. Above them, a button in the colour of another panel copies straight
 * to the folder open there.
 */
@Composable
fun SelectionDockBar(
    selectedCount: Int,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onDelete: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onProperties: () -> Unit,
    onCompress: () -> Unit,
    onExtract: () -> Unit,
    canExtract: Boolean,
    modifier: Modifier = Modifier,
    copyTargets: List<CopyTarget> = emptyList(),
    onCopyTo: (CopyTarget) -> Unit = {},
) {
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = modifier.fillMaxWidth().windowInsetsPadding(dockBottomInsets).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (copyTargets.isNotEmpty()) CopyToButton(copyTargets, onCopyTo)
        Row(
            modifier = Modifier.clip(RoundedCornerShape(24.dp)),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            DockAction(Icons.Filled.ContentCopy, R.string.action_copy, onCopy)
            DockAction(Icons.Filled.ContentCut, R.string.action_cut, onCut)
            DockAction(Icons.Filled.Delete, R.string.action_delete, onDelete)
            DockAction(Icons.Filled.Share, R.string.action_share, onShare)
            Box(Modifier.weight(1f)) {
                Row { DockAction(Icons.Filled.MoreVert, R.string.action_more_short, { menuOpen = true }) }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    val single = selectedCount == 1
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_rename)) },
                        enabled = single,
                        onClick = { menuOpen = false; onRename() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_compress)) },
                        onClick = { menuOpen = false; onCompress() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_extract)) },
                        enabled = canExtract,
                        onClick = { menuOpen = false; onExtract() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_properties)) },
                        enabled = single,
                        onClick = { menuOpen = false; onProperties() },
                    )
                }
            }
        }
    }
}

/** Copies to the first of [targets]; with more than one, a second button lets you choose another. */
@Composable
private fun CopyToButton(targets: List<CopyTarget>, onCopyTo: (CopyTarget) -> Unit) {
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    val first = targets.first()
    val colors = ButtonDefaults.buttonColors(containerColor = first.tone.container, contentColor = first.tone.onContainer)
    Row(Modifier.height(52.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        val more = targets.size > 1
        Button(
            onClick = { onCopyTo(first) },
            colors = colors,
            shape = if (more) RoundedCornerShape(20.dp, 4.dp, 4.dp, 20.dp) else RoundedCornerShape(20.dp),
            modifier = Modifier.weight(1f).fillMaxHeight(),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Text(
                text = stringResource(R.string.action_copy_to, first.name),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (more) {
            Box {
                Button(
                    onClick = { menuOpen = true },
                    colors = colors,
                    shape = RoundedCornerShape(4.dp, 20.dp, 20.dp, 4.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = stringResource(R.string.action_copy_to_other))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    targets.drop(1).forEach { target ->
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_copy_to, target.name)) },
                            leadingIcon = { Box(Modifier.size(20.dp).background(target.tone.container, CircleShape)) },
                            onClick = { menuOpen = false; onCopyTo(target) },
                        )
                    }
                }
            }
        }
    }
}

/** An icon with its name under it, sharing the width of the bar equally; read out once, by the name. */
@Composable
private fun RowScope.DockAction(icon: ImageVector, label: Int, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
        Text(stringResource(label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
