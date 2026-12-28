package com.alforjadigital.ultimatefiles.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatefiles.core.model.BreadcrumbSegment
import androidx.compose.ui.text.font.FontWeight
import com.alforjadigital.ultimatefiles.ui.theme.LocalPanelTone

/** The path as text, in the colour of the panel; tapping any segment but the last jumps to that directory. */
@Composable
fun BreadcrumbBar(
    segments: List<BreadcrumbSegment>,
    onSegmentClick: (BreadcrumbSegment) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val listState = rememberLazyListState()
    // Keep the current directory visible when the path is longer than the bar.
    LaunchedEffect(segments) {
        if (segments.isNotEmpty()) listState.scrollToItem(segments.lastIndex)
    }
    LazyRow(state = listState, modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        itemsIndexed(segments, key = { _, segment -> segment.path }) { index, segment ->
            val isCurrent = index == segments.lastIndex
            val content = LocalPanelTone.current.onContainer
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (index > 0) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = content,
                    )
                }
                Text(
                    text = segment.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    color = content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(enabled = enabled && !isCurrent) { onSegmentClick(segment) }
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                )
            }
        }
    }
}
