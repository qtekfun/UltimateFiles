package com.alforjadigital.ultimatefiles.ui.browser

import androidx.compose.ui.res.pluralStringResource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import com.alforjadigital.ultimatefiles.ui.theme.LocalPanelTone
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import android.content.ClipData
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatefiles.R
import com.alforjadigital.ultimatefiles.core.model.FileItem
import com.alforjadigital.ultimatefiles.domain.usecase.ArchiveFormat
import com.alforjadigital.ultimatefiles.domain.usecase.ArchivePaths
import com.alforjadigital.ultimatefiles.core.util.FileKind
import com.alforjadigital.ultimatefiles.core.util.formatBytes
import com.alforjadigital.ultimatefiles.core.util.kind
import com.alforjadigital.ultimatefiles.ui.dualpanel.DragDropState
import java.text.DateFormat
import java.util.Date

/** Quick actions offered by the per-row menu (long press or the three-dot button). */
enum class FileItemAction { SELECT, OPEN_WITH, COPY, CUT, EXTRACT, COMPRESS, FAVORITE, UNFAVORITE, RENAME, DELETE, PROPERTIES }

/**
 * Whether [this] makes sense for [item]: archives are only extracted outside archives, and nothing is packed from
 * inside one. Starting a selection from the menu is pointless for an item that is already selected.
 */
internal fun FileItemAction.appliesTo(item: FileItem, selected: Boolean = false, favorite: Boolean = false): Boolean {
    val insideArchive = ArchivePaths.isArchivePath(item.path)
    return when (this) {
        FileItemAction.SELECT -> !selected
        FileItemAction.OPEN_WITH -> !item.isDirectory
        FileItemAction.EXTRACT -> !item.isDirectory && !insideArchive && ArchiveFormat.of(item.name) != null
        FileItemAction.COMPRESS -> !insideArchive
        FileItemAction.FAVORITE -> !favorite && !insideArchive
        FileItemAction.UNFAVORITE -> favorite
        else -> true
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileItemRow(
    item: FileItem,
    selected: Boolean,
    dragAndDropEnabled: Boolean,
    onClick: () -> Unit,
    onToggleSelection: () -> Unit,
    onAction: (FileItemAction) -> Unit,
    onDragStart: () -> Unit,
    onDropInside: (String) -> Unit,
    modifier: Modifier = Modifier,
    /** Entries in the folder, when known. */
    entryCount: Int? = null,
    favorite: Boolean = false,
    /** Rounder at the two ends of the list, so that the rows read as one block. */
    shape: Shape = RoundedCornerShape(4.dp),
) {
    var menuOpen by remember { mutableStateOf(false) }

    val dropTarget = remember(item.path) {
        object : DragAndDropTarget {
            override fun onDrop(event: DragAndDropEvent): Boolean {
                onDropInside(item.path)
                return true
            }
        }
    }
    val colors = MaterialTheme.colorScheme
    val tone = LocalPanelTone.current
    // The item the menu is about stays highlighted while the menu is open.
    val container by animateColorAsState(
        when {
            selected -> tone.strong
            menuOpen -> lerp(colors.surface, tone.strong, 0.18f)
            else -> colors.surface
        },
        label = "row",
    )
    val content = if (selected) tone.onStrong else colors.onSurface
    val secondary = if (selected) tone.onStrong else colors.onSurfaceVariant
    var rowModifier = Modifier
        .fillMaxWidth()
        .clip(if (selected) RoundedCornerShape(20.dp) else shape)
        .background(container)
        .combinedClickable(onClick = onClick, onLongClick = { menuOpen = true })
    if (dragAndDropEnabled && item.isDirectory) {
        rowModifier = rowModifier.dragAndDropTarget(
            shouldStartDragAndDrop = { it.isOurDrag() },
            target = dropTarget,
        )
    }

    var leadingModifier: Modifier = Modifier
    if (dragAndDropEnabled) {
        leadingModifier = leadingModifier.dragAndDropSource { _ ->
            onDragStart()
            DragAndDropTransferData(ClipData.newPlainText(DragDropState.CLIP_LABEL, item.name))
        }
    }

    Box(modifier) {
        Row(
            modifier = rowModifier.heightIn(min = 64.dp).padding(start = 12.dp, top = 6.dp, end = 4.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FileLeading(item, selected, leadingModifier.clickable(onClick = onToggleSelection))
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(item.name, style = MaterialTheme.typography.bodyLarge, color = content, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row {
                    Text(
                        text = item.amount(entryCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = secondary,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = item.date(),
                        style = MaterialTheme.typography.bodySmall,
                        color = secondary,
                        maxLines = 1,
                    )
                }
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.action_more), tint = secondary)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    FileItemAction.entries
                        .filter { it.appliesTo(item, selected, favorite) }
                        .forEach { action ->
                            DropdownMenuItem(
                                text = { Text(stringResource(action.labelRes())) },
                                onClick = {
                                    menuOpen = false
                                    onAction(action)
                                },
                            )
                        }
                }
            }
        }
    }
}

/** True when the drag was started by one of our rows (as opposed to another app). */
@OptIn(ExperimentalFoundationApi::class)
fun DragAndDropEvent.isOurDrag(): Boolean =
    toAndroidDragEvent().clipDescription?.label?.toString() == DragDropState.CLIP_LABEL

internal fun FileItemAction.labelRes(): Int = when (this) {
    FileItemAction.SELECT -> R.string.action_select
    FileItemAction.OPEN_WITH -> R.string.action_open_with
    FileItemAction.COPY -> R.string.action_copy
    FileItemAction.CUT -> R.string.action_cut
    FileItemAction.EXTRACT -> R.string.action_extract
    FileItemAction.COMPRESS -> R.string.action_compress
    FileItemAction.RENAME -> R.string.action_rename
    FileItemAction.DELETE -> R.string.action_delete
    FileItemAction.PROPERTIES -> R.string.action_properties
    FileItemAction.FAVORITE -> R.string.action_add_favorite
    FileItemAction.UNFAVORITE -> R.string.action_remove_favorite
}

internal fun FileKind.icon(): ImageVector = when (this) {
    FileKind.FOLDER -> Icons.Filled.Folder
    FileKind.IMAGE -> Icons.Filled.Image
    FileKind.VIDEO -> Icons.Filled.Movie
    FileKind.AUDIO -> Icons.Filled.AudioFile
    FileKind.PDF -> Icons.Filled.PictureAsPdf
    FileKind.TEXT -> Icons.Filled.Description
    FileKind.ARCHIVE -> Icons.Filled.FolderZip
    FileKind.APK -> Icons.Filled.Android
    FileKind.OTHER -> Icons.AutoMirrored.Filled.InsertDriveFile
}

/** Size of a file, or how many entries a folder holds when that is known. */
@Composable
internal fun FileItem.amount(entryCount: Int?): String = when {
    !isDirectory -> formatBytes(sizeBytes)
    entryCount != null -> pluralStringResource(R.plurals.item_count, entryCount, entryCount)
    else -> ""
}

private fun FileItem.date(): String =
    if (lastModifiedMillis > 0) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(lastModifiedMillis))
    } else {
        ""
    }
