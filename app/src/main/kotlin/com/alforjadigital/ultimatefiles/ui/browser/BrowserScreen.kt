package com.alforjadigital.ultimatefiles.ui.browser

import androidx.compose.foundation.layout.Column
import android.content.ActivityNotFoundException
import com.alforjadigital.ultimatefiles.domain.usecase.ArchiveFormat
import com.alforjadigital.ultimatefiles.domain.usecase.SizeAnalyzer
import com.alforjadigital.ultimatefiles.domain.usecase.ArchivePaths
import androidx.activity.compose.BackHandler
import com.alforjadigital.ultimatefiles.ui.components.InstallPermissionDialog
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.SearchOff
import com.alforjadigital.ultimatefiles.ui.components.PlaceholderTone
import com.alforjadigital.ultimatefiles.ui.components.StatePlaceholder
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import com.alforjadigital.ultimatefiles.ui.components.dockBottomInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alforjadigital.ultimatefiles.R
import com.alforjadigital.ultimatefiles.core.model.FileItem
import com.alforjadigital.ultimatefiles.data.system.IntentFactory
import com.alforjadigital.ultimatefiles.ui.components.ConfirmDeleteDialog
import com.alforjadigital.ultimatefiles.ui.components.ConnectionAwareSnackbar
import com.alforjadigital.ultimatefiles.ui.components.ConnectionSnackbarVisuals
import com.alforjadigital.ultimatefiles.ui.components.connectionMessage
import com.alforjadigital.ultimatefiles.ui.components.DockedPasteBar
import com.alforjadigital.ultimatefiles.ui.components.NameInputDialog
import com.alforjadigital.ultimatefiles.ui.components.PropertiesBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatefiles.ui.dualpanel.CopyTarget
import com.alforjadigital.ultimatefiles.ui.dualpanel.accepting
import com.alforjadigital.ultimatefiles.ui.dualpanel.isLowWindow
import androidx.compose.ui.platform.LocalConfiguration
import com.alforjadigital.ultimatefiles.ui.theme.LocalPanelTone
import org.koin.mp.KoinPlatform

/**
 * One file panel, drawn as a folder in its own colour: its name and path (or the CAB while selecting), the file list
 * with pull-to-refresh, and the docked paste bar. Two instances make up the dual panel.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    isActive: Boolean,
    dragAndDropEnabled: Boolean,
    modifier: Modifier = Modifier,
    /** Set when something docked under this panel already takes care of the navigation bar inset. */
    consumeNavigationBar: Boolean = false,
    /** Folders open in other panels, offered as destinations while items are selected. */
    copyTargets: List<CopyTarget> = emptyList(),
    onCopyTo: (items: List<FileItem>, targetPath: String) -> Unit = { _, _ -> },
    /** Starts the size analysis of the current folder, given its path and name; null disables the entry. */
    onAnalyze: ((path: String, label: String) -> Unit)? = null,
    /** Opens the form to edit the account with this id (from the notice of a server that could not be used). */
    onEditAccount: (accountId: String) -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val clipboard by viewModel.clipboard.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val intents = remember { KoinPlatform.getKoin().get<IntentFactory>() }
    val snackbar = remember { SnackbarHostState() }
    val onEvent = viewModel::onEvent
    val scope = rememberCoroutineScope()
    val installSettings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        // The settings page reports no result: what counts is whether the permission is there now.
        onEvent(BrowserEvent.InstallPermissionResult(intents.canInstallPackages()))
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is BrowserEffect.OpenFile -> try {
                    if (intents.needsInstallPermission(effect.item)) {
                        onEvent(BrowserEvent.RequestInstallPermission(effect.item, effect.chooser))
                    } else {
                        context.startActivity(intents.view(effect.item, effect.chooser))
                    }
                } catch (e: ActivityNotFoundException) {
                    snackbar.showSnackbar(resources.getString(R.string.error_no_app))
                } catch (e: RuntimeException) {
                    snackbar.showSnackbar(resources.getString(R.string.error_open_failed, e.message.orEmpty()))
                }
                is BrowserEffect.OpenViewer -> try {
                    val viewer = intents.viewer(effect.item)
                    if (viewer != null) context.startActivity(viewer) else context.startActivity(intents.view(effect.item, false))
                } catch (e: ActivityNotFoundException) {
                    snackbar.showSnackbar(resources.getString(R.string.error_no_app))
                } catch (e: RuntimeException) {
                    snackbar.showSnackbar(resources.getString(R.string.error_open_failed, e.message.orEmpty()))
                }
                is BrowserEffect.ShareFiles -> try {
                    context.startActivity(intents.share(effect.items))
                } catch (e: ActivityNotFoundException) {
                    snackbar.showSnackbar(resources.getString(R.string.error_no_app))
                }
                is BrowserEffect.ConnectionNotice -> {
                    val accountId = effect.problem.accountId
                    val result = snackbar.showSnackbar(
                        ConnectionSnackbarVisuals(
                            message = resources.connectionMessage(effect.problem.kind, effect.accountLabel, effect.problem.detail),
                            retryLabel = resources.getString(R.string.connection_retry),
                            editLabel = resources.getString(R.string.connection_edit_account),
                            accountId = accountId,
                        ),
                    )
                    if (result == SnackbarResult.ActionPerformed) onEvent(BrowserEvent.Navigate(effect.retryPath))
                }
                is BrowserEffect.Message -> snackbar.showSnackbar(
                    listOfNotNull(resources.getString(effect.resId), effect.detail).joinToString(": "),
                )
            }
        }
    }

    BackHandler(enabled = isActive && (state.isSelecting || state.searchQuery != null || state.parentPath != null)) {
        onEvent(
            when {
                state.isSelecting -> BrowserEvent.ClearSelection
                state.searchQuery != null -> BrowserEvent.ToggleSearch
                else -> BrowserEvent.NavigateUp
            },
        )
    }

    val panelDropTarget = remember(viewModel) {
        object : DragAndDropTarget {
            override fun onDrop(event: DragAndDropEvent): Boolean {
                state.currentPath?.let { onEvent(BrowserEvent.DropItems(it)) }
                return true
            }
        }
    }
    var panelModifier = modifier
    if (dragAndDropEnabled) {
        panelModifier = panelModifier.dragAndDropTarget(
            shouldStartDragAndDrop = { it.isOurDrag() },
            target = panelDropTarget,
        )
    }

    val tone = LocalPanelTone.current
    // In a low window (a phone on its side) the list keeps the height the path and the copy button would take.
    val low = isLowWindow(LocalConfiguration.current.screenHeightDp)
    Scaffold(
        containerColor = tone.container,
        contentColor = tone.onContainer,
        modifier = if (consumeNavigationBar) panelModifier.consumeWindowInsets(dockBottomInsets) else panelModifier,
        contentWindowInsets = if (consumeNavigationBar) {
            WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)
        } else {
            ScaffoldDefaults.contentWindowInsets
        },
        topBar = {
            if (state.isSelecting) {
                Column {
                    val selected = state.selectedItems
                    SelectionActionBar(
                        selectedCount = selected.size,
                        onClearSelection = { onEvent(BrowserEvent.ClearSelection) },
                        onSelectAll = { onEvent(BrowserEvent.SelectAll) },
                        windowInsets = NoInsets,
                        selectedBytes = if (selected.any { it.isDirectory }) null else selected.sumOf { it.sizeBytes },
                    )
                    if (!low) PathRow(state.breadcrumb, onSegmentClick = {}, sortOrder = null, onSortSelected = {}, enabled = false)
                }
            } else {
                BrowserTopBar(
                    segments = state.breadcrumb,
                    itemCount = state.visibleItems.size.takeUnless { state.isLoading && it == 0 },
                    sortable = state.isSortable,
                    sortOrder = state.sortOrder,
                    viewMode = state.viewMode,
                    onToggleViewMode = { onEvent(BrowserEvent.ToggleViewMode) },
                    onSegmentClick = { onEvent(BrowserEvent.Navigate(it.path)) },
                    searchQuery = state.searchQuery,
                    onSearchClick = { onEvent(BrowserEvent.ToggleSearch) },
                    onSearchQueryChange = { onEvent(BrowserEvent.SetSearchQuery(it)) },
                    onNewFolder = { onEvent(BrowserEvent.RequestNewFolder) },
                    onNewFile = { onEvent(BrowserEvent.RequestNewFile) },
                    canCreate = !state.isCategory,
                    onSortSelected = { onEvent(BrowserEvent.SortBy(it)) },
                    onSelectAll = { onEvent(BrowserEvent.SelectAll) },
                    onAnalyze = state.currentPath?.takeIf { onAnalyze != null && SizeAnalyzer.supports(it) }?.let { path ->
                        { onAnalyze?.invoke(path, state.breadcrumb.lastOrNull()?.label.orEmpty()) }
                    },
                    windowInsets = NoInsets,
                )
            }
        },
        bottomBar = {
            if (state.isSelecting) {
                val selected = state.selectedItems
                SelectionDockBar(
                    selectedCount = selected.size,
                    onCopy = { onEvent(BrowserEvent.Copy(selected)) },
                    onCut = { onEvent(BrowserEvent.Cut(selected)) },
                    onDelete = { onEvent(BrowserEvent.RequestDelete(selected)) },
                    onShare = { onEvent(BrowserEvent.Share(selected)) },
                    onRename = { selected.singleOrNull()?.let { onEvent(BrowserEvent.RequestRename(it)) } },
                    onProperties = { selected.singleOrNull()?.let { onEvent(BrowserEvent.ShowProperties(it)) } },
                    onCompress = { onEvent(BrowserEvent.RequestCompress(selected)) },
                    onExtract = { onEvent(BrowserEvent.Extract(selected)) },
                    copyTargets = if (low) emptyList() else copyTargets.accepting(selected, state.currentPath),
                    onCopyTo = { target ->
                        onCopyTo(selected, target.path)
                        onEvent(BrowserEvent.ClearSelection)
                    },
                    canExtract = selected.all { !it.isDirectory && !ArchivePaths.isArchivePath(it.path) && ArchiveFormat.of(it.name) != null },
                )
            } else {
                DockedPasteBar(
                    clipboard = clipboard.takeUnless { state.isCategory },
                    onPaste = { onEvent(BrowserEvent.Paste) },
                    onCancel = { onEvent(BrowserEvent.CancelClipboard) },
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbar) { data -> ConnectionAwareSnackbar(data, onEditAccount) } },
    ) { padding ->
        // With nothing docked under it, the list runs to the edge of the screen and its last row stays clear of the dock.
        val dockSpace = if ((clipboard == null || state.isCategory) && !state.isSelecting && !consumeNavigationBar) {
            dockBottomInsets.asPaddingValues().calculateBottomPadding()
        } else {
            0.dp
        }
        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = { onEvent(BrowserEvent.Refresh) },
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            when {
                state.errorMessage != null -> Sheet { ErrorMessage(state.errorMessage) { onEvent(BrowserEvent.Refresh) } }
                state.visibleItems.isEmpty() && !state.isLoading -> Sheet {
                    val query = state.searchQuery?.takeIf { it.isNotBlank() }
                    if (query != null) {
                        StatePlaceholder(
                            icon = Icons.Filled.SearchOff,
                            title = stringResource(R.string.search_no_results),
                            message = stringResource(R.string.search_no_results_hint, query),
                        )
                    } else {
                        StatePlaceholder(
                            icon = Icons.Filled.FolderOpen,
                            title = stringResource(R.string.folder_empty),
                            message = stringResource(R.string.folder_empty_hint),
                        )
                    }
                }
                else -> FileList(
                    items = state.visibleItems,
                    folderCounts = state.folderCounts,
                    favoritePaths = state.favoritePaths,
                    viewMode = state.viewMode,
                    selectedPaths = state.selectedPaths,
                    isSelecting = state.isSelecting,
                    dragAndDropEnabled = dragAndDropEnabled,
                    onItemClick = { onEvent(BrowserEvent.OpenItem(it)) },
                    onToggleSelection = { onEvent(BrowserEvent.ToggleSelection(it)) },
                    onAction = { action, item -> onEvent(action.toEvent(item)) },
                    onDragStart = { onEvent(BrowserEvent.StartDrag(it)) },
                    onDropInside = { onEvent(BrowserEvent.DropItems(it)) },
                    contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 8.dp + dockSpace),
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    when (val dialog = state.dialog) {
        null -> Unit
        BrowserDialog.NewFolder -> NameInputDialog(
            title = R.string.action_new_folder,
            initialName = "",
            onConfirm = { onEvent(BrowserEvent.ConfirmName(it)) },
            onDismiss = { onEvent(BrowserEvent.DismissDialog) },
        )
        BrowserDialog.NewFile -> NameInputDialog(
            title = R.string.action_new_file,
            initialName = "",
            onConfirm = { onEvent(BrowserEvent.ConfirmName(it)) },
            onDismiss = { onEvent(BrowserEvent.DismissDialog) },
        )
        is BrowserDialog.Compress -> NameInputDialog(
            title = R.string.action_compress,
            initialName = (dialog.items.singleOrNull()?.name?.substringBeforeLast('.') ?: "archive") + ".zip",
            onConfirm = { onEvent(BrowserEvent.ConfirmName(it)) },
            onDismiss = { onEvent(BrowserEvent.DismissDialog) },
        )
        is BrowserDialog.Rename -> NameInputDialog(
            title = R.string.action_rename,
            initialName = dialog.item.name,
            onConfirm = { onEvent(BrowserEvent.ConfirmName(it)) },
            onDismiss = { onEvent(BrowserEvent.DismissDialog) },
        )
        is BrowserDialog.ConfirmDelete -> ConfirmDeleteDialog(
            items = dialog.items,
            onConfirm = { onEvent(BrowserEvent.ConfirmDelete) },
            onDismiss = { onEvent(BrowserEvent.DismissDialog) },
        )
        is BrowserDialog.InstallPermission -> InstallPermissionDialog(
            fileName = dialog.item.name,
            onConfirm = {
                onEvent(BrowserEvent.ConfirmInstallPermission)
                try {
                    installSettings.launch(intents.installPermissionSettings())
                } catch (e: ActivityNotFoundException) {
                    scope.launch { snackbar.showSnackbar(resources.getString(R.string.error_no_app)) }
                }
            },
            onDismiss = { onEvent(BrowserEvent.DismissDialog) },
        )
        is BrowserDialog.Properties -> PropertiesBottomSheet(
            item = dialog.item,
            hashState = dialog.hash,
            onComputeHash = { onEvent(BrowserEvent.ComputeHash) },
            onDismiss = { onEvent(BrowserEvent.DismissDialog) },
        )
    }
}

/** The blank sheet a message is written on when there are no rows to show. */
@Composable
private fun Sheet(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize().padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        content = content,
    )
}

/** What is above the panels already keeps clear of the status bar. */
private val NoInsets = WindowInsets(0, 0, 0, 0)

@Composable
private fun ErrorMessage(message: String?, onRetry: () -> Unit) {
    val noStorage = message == BrowserViewModel.NO_STORAGE
    StatePlaceholder(
        icon = if (noStorage) Icons.Filled.SdStorage else Icons.Filled.ErrorOutline,
        title = stringResource(if (noStorage) R.string.error_no_storage else R.string.error_load_folder_title),
        message = if (noStorage) stringResource(R.string.error_no_storage_hint) else message,
        tone = PlaceholderTone.ERROR,
        actionLabel = stringResource(R.string.action_retry),
        onAction = onRetry,
    )
}

private fun FileItemAction.toEvent(item: FileItem): BrowserEvent = when (this) {
    FileItemAction.SELECT -> BrowserEvent.ToggleSelection(item)
    FileItemAction.OPEN_WITH -> BrowserEvent.OpenWith(item)
    FileItemAction.COPY -> BrowserEvent.Copy(listOf(item))
    FileItemAction.CUT -> BrowserEvent.Cut(listOf(item))
    FileItemAction.EXTRACT -> BrowserEvent.Extract(listOf(item))
    FileItemAction.COMPRESS -> BrowserEvent.RequestCompress(listOf(item))
    FileItemAction.RENAME -> BrowserEvent.RequestRename(item)
    FileItemAction.DELETE -> BrowserEvent.RequestDelete(listOf(item))
    FileItemAction.PROPERTIES -> BrowserEvent.ShowProperties(item)
    FileItemAction.FAVORITE, FileItemAction.UNFAVORITE -> BrowserEvent.ToggleFavorite(item)
}
