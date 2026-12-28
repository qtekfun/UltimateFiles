package com.alforjadigital.ultimatefiles.ui.dualpanel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alforjadigital.ultimatefiles.core.model.FileItem
import com.alforjadigital.ultimatefiles.core.model.PanelId
import com.alforjadigital.ultimatefiles.domain.usecase.ArchivePaths
import com.alforjadigital.ultimatefiles.ui.theme.PanelTone

/** A folder open in another panel, where the selected items can be copied in one tap. */
data class CopyTarget(val name: String, val path: String, val tone: PanelTone)

/** The folders the other panels show, the one of [preferred] first. */
@Composable
internal fun copyTargets(panels: List<PanelEntry>, from: PanelId, preferred: PanelId?): List<CopyTarget> =
    panels.filter { it.id != from }.sortedByDescending { it.id == preferred }.mapNotNull { entry ->
        key(entry.id.value) {
            val state by entry.viewModel.state.collectAsStateWithLifecycle()
            val name = entry.folderName()
            state.currentPath
                ?.takeUnless { state.isCategory || ArchivePaths.isArchivePath(it) }
                ?.let { CopyTarget(name, it, entry.tone) }
        }
    }

/** Leaves out the folder the [items] are already in, repeated folders, and those inside one of the items. */
internal fun List<CopyTarget>.accepting(items: List<FileItem>, sourcePath: String?): List<CopyTarget> =
    distinctBy { it.path }.filter { target ->
        target.path != sourcePath &&
            items.none { it.isDirectory && (target.path == it.path || target.path.startsWith(it.path.trimEnd('/') + "/")) }
    }
