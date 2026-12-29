package com.alforjadigital.ultimatefiles.ui.browser

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.ui.graphics.Shape
import com.alforjadigital.ultimatefiles.ui.theme.LocalPanelTone
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatefiles.R
import com.alforjadigital.ultimatefiles.core.model.FileItem
import com.alforjadigital.ultimatefiles.core.util.FileKind
import com.alforjadigital.ultimatefiles.core.util.kind
import com.alforjadigital.ultimatefiles.data.thumbnail.ThumbnailLoader
import com.alforjadigital.ultimatefiles.data.thumbnail.ThumbnailPolicy

/** Where thumbnails come from; null (previews, tests) simply keeps the icons. */
val LocalThumbnailLoader = staticCompositionLocalOf<ThumbnailLoader?> { null }

private val ListThumbnailSize = 48.dp
private val ListTileSize = 42.dp
private val GridThumbnailSize = 120.dp
private val ThumbnailShape = RoundedCornerShape(14.dp)

/**
 * What a list row shows at its start: the file's thumbnail if it is a photo or video, otherwise its icon.
 * [modifier] carries the gestures (tap to select, drag source); the size is set here.
 */
@Composable
fun FileLeading(item: FileItem, selected: Boolean, modifier: Modifier = Modifier) {
    if (ThumbnailPolicy.mayHaveThumbnail(item)) {
        MediaThumbnail(item, selected, ListThumbnailSize, modifier.size(ListThumbnailSize))
    } else {
        IconTile(item, selected, modifier.size(ListThumbnailSize), tileSize = ListTileSize, iconSize = 22.dp)
    }
}

/** The grid counterpart: a thumbnail filling the cell's width for photos and videos, the icon otherwise. */
@Composable
fun FileTile(item: FileItem, selected: Boolean, modifier: Modifier = Modifier) {
    if (ThumbnailPolicy.mayHaveThumbnail(item)) {
        MediaThumbnail(item, selected, GridThumbnailSize, modifier.fillMaxWidth().aspectRatio(1f))
    } else {
        IconTile(item, selected, modifier.size(56.dp), tileSize = 56.dp, iconSize = 28.dp)
    }
}

/** The fixed colour of each kind's tile; null for folders, which take the accent. All carry white at 4.5:1 or more. */
internal fun FileKind.tileColor(): Color? = when (this) {
    FileKind.FOLDER -> null
    FileKind.PDF -> Color(0xFFC62828)
    FileKind.TEXT, FileKind.OTHER -> Color(0xFF455A64)
    FileKind.IMAGE -> Color(0xFF2E7D32)
    FileKind.VIDEO -> Color(0xFFAD1457)
    FileKind.AUDIO -> Color(0xFF6A3FA0)
    FileKind.ARCHIVE -> Color(0xFF8D5A00)
    FileKind.APK -> Color(0xFF00796B)
}

/** The outline of each kind's tile, so that kinds can be told apart by more than their colour. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FileKind.tileShape(): Shape = when (this) {
    FileKind.AUDIO -> MaterialShapes.Cookie12Sided.toShape()
    FileKind.PDF -> MaterialShapes.Cookie6Sided.toShape()
    FileKind.ARCHIVE -> MaterialShapes.Pentagon.toShape()
    FileKind.APK -> MaterialShapes.Cookie9Sided.toShape()
    else -> RoundedCornerShape(14.dp)
}

/** The icon of a file kind on a coloured tile (each kind has its own shape); [modifier] sets the cell, [tileSize] the tile. */
@Composable
private fun IconTile(item: FileItem, selected: Boolean, modifier: Modifier, tileSize: Dp, iconSize: Dp) {
    val kind = item.kind()
    val fixed = kind.tileColor()
    val tone = LocalPanelTone.current
    val container by animateColorAsState(
        when {
            // On a selected row, which has the strong colour itself, the tile takes the opposite one.
            selected -> tone.onStrong
            else -> fixed ?: tone.container
        },
        label = "tile",
    )
    val content = when {
        selected -> tone.strong
        fixed == null -> tone.onContainer
        else -> Color.White
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(tileSize)
                .clip(if (selected) CircleShape else kind.tileShape())
                .background(container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (selected) Icons.Filled.Check else kind.icon(),
                contentDescription = null,
                modifier = Modifier.size(iconSize),
                tint = content,
            )
        }
    }
}

@Composable
private fun MediaThumbnail(item: FileItem, selected: Boolean, requestSize: Dp, modifier: Modifier) {
    val thumbnail by rememberThumbnail(item, requestSize)
    Box(
        modifier = modifier.clip(ThumbnailShape).background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Crossfade(targetState = thumbnail, label = "thumbnail") { bitmap ->
            if (bitmap != null) {
                Image(bitmap = bitmap, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Icon(item.kind().icon(), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (item.kind() == FileKind.VIDEO) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .size(20.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = stringResource(R.string.thumbnail_video),
                    modifier = Modifier.size(14.dp),
                    tint = Color.White,
                )
            }
        }
        if (selected) {
            Box(Modifier.fillMaxSize().background(LocalPanelTone.current.strong.copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = LocalPanelTone.current.onStrong)
            }
        }
    }
}

/** Loads off the main thread; leaving the screen (scrolling away) cancels the work. */
@Composable
private fun rememberThumbnail(item: FileItem, size: Dp): State<ImageBitmap?> {
    val loader = LocalThumbnailLoader.current
    val sizePx = with(LocalDensity.current) { size.roundToPx() }
    return produceState(
        initialValue = loader?.cached(item, sizePx)?.asImageBitmap(),
        item.path, item.lastModifiedMillis, item.sizeBytes, sizePx, loader,
    ) {
        value = loader?.load(item, sizePx)?.asImageBitmap()
    }
}
