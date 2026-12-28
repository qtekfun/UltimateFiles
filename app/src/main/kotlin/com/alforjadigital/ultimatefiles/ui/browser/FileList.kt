package com.alforjadigital.ultimatefiles.ui.browser

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatefiles.core.model.FileItem
import com.alforjadigital.ultimatefiles.core.model.ViewMode

@Composable
fun FileList(
    items: List<FileItem>,
    viewMode: ViewMode,
    selectedPaths: Set<String>,
    isSelecting: Boolean,
    dragAndDropEnabled: Boolean,
    onItemClick: (FileItem) -> Unit,
    onToggleSelection: (FileItem) -> Unit,
    onAction: (FileItemAction, FileItem) -> Unit,
    onDragStart: (FileItem) -> Unit,
    onDropInside: (String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    folderCounts: Map<String, Int> = emptyMap(),
    favoritePaths: Set<String> = emptySet(),
) {
    if (viewMode == ViewMode.GRID) {
        LazyVerticalGrid(columns = GridCells.Adaptive(GRID_CELL_MIN_WIDTH), modifier = modifier, contentPadding = contentPadding) {
            gridItems(items, key = { it.path }) { item ->
                FileGridItem(
                    item = item,
                    selected = item.path in selectedPaths,
                    dragAndDropEnabled = dragAndDropEnabled,
                    onClick = { if (isSelecting) onToggleSelection(item) else onItemClick(item) },
                    onToggleSelection = { onToggleSelection(item) },
                    onAction = { onAction(it, item) },
                    onDragStart = { onDragStart(item) },
                    onDropInside = onDropInside,
                    entryCount = folderCounts[item.path],
                    favorite = item.path in favoritePaths,
                    modifier = Modifier.animateItem(),
                )
            }
        }
        return
    }
    LazyColumn(modifier = modifier, contentPadding = contentPadding, verticalArrangement = Arrangement.spacedBy(ROW_GAP)) {
        itemsIndexed(items, key = { _, item -> item.path }) { index, item ->
            FileItemRow(
                item = item,
                selected = item.path in selectedPaths,
                dragAndDropEnabled = dragAndDropEnabled,
                // While selecting, a tap toggles the row instead of opening it.
                onClick = { if (isSelecting) onToggleSelection(item) else onItemClick(item) },
                onToggleSelection = { onToggleSelection(item) },
                onAction = { onAction(it, item) },
                onDragStart = { onDragStart(item) },
                onDropInside = onDropInside,
                entryCount = folderCounts[item.path],
                favorite = item.path in favoritePaths,
                shape = rowShape(first = index == 0, last = index == items.lastIndex),
                modifier = Modifier.animateItem(),
            )
        }
    }
}

private fun rowShape(first: Boolean, last: Boolean): Shape {
    val top = if (first) BLOCK_CORNER else ROW_CORNER
    val bottom = if (last) BLOCK_CORNER else ROW_CORNER
    return RoundedCornerShape(topStart = top, topEnd = top, bottomEnd = bottom, bottomStart = bottom)
}

private val ROW_GAP = 2.dp
private val ROW_CORNER = 4.dp
private val BLOCK_CORNER = 20.dp
private val GRID_CELL_MIN_WIDTH = 104.dp
