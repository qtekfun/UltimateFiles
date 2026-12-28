package com.alforjadigital.ultimatefiles.ui.dualpanel

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alforjadigital.ultimatefiles.R
import com.alforjadigital.ultimatefiles.core.model.FileItem
import com.alforjadigital.ultimatefiles.core.model.PanelBarPosition
import com.alforjadigital.ultimatefiles.core.model.PanelId
import com.alforjadigital.ultimatefiles.core.util.formatBytes
import com.alforjadigital.ultimatefiles.ui.browser.BrowserScreen
import com.alforjadigital.ultimatefiles.ui.browser.BrowserViewModel
import com.alforjadigital.ultimatefiles.ui.components.dockBottomInsets
import com.alforjadigital.ultimatefiles.ui.main.PanelSlot
import com.alforjadigital.ultimatefiles.ui.theme.LocalPageColor
import com.alforjadigital.ultimatefiles.ui.theme.LocalPanelTone
import com.alforjadigital.ultimatefiles.ui.theme.PanelTone

/** Width (dp) from which two panels are shown side by side; mirrors the Medium window size class. */
const val SPLIT_MIN_WIDTH_DP = 600

fun isSplitLayout(widthDp: Int): Boolean = widthDp >= SPLIT_MIN_WIDTH_DP

/** Windows lower than this (dp), such as a phone on its side, keep the height for the list. */
private const val LOW_WINDOW_HEIGHT_DP = 480

fun isLowWindow(heightDp: Int): Boolean = heightDp < LOW_WINDOW_HEIGHT_DP

/** An open panel together with the state holder behind it and the colour it is told apart by. */
data class PanelEntry(val id: PanelId, val viewModel: BrowserViewModel, val tone: PanelTone)

/**
 * The open panels as folders, each with a tab in its own colour. Compact widths (portrait phones): one panel at a time,
 * swiped through like pages. Wider windows (landscape, tablets): two fixed slots, each with its own [PanelTabs] to choose
 * which of the open panels it shows; this is also where drag and drop between panels works.
 */
@Composable
fun DualPanelScaffold(
    panels: List<PanelEntry>,
    startPanel: PanelId,
    endPanel: PanelId,
    activePanel: PanelId,
    barPosition: PanelBarPosition,
    onActivePanelChange: (PanelId) -> Unit,
    onShowPanel: (PanelId, PanelSlot) -> Unit,
    onAddPanel: () -> Unit,
    onClosePanel: (PanelId) -> Unit,
    onOpenDrawer: () -> Unit,
    onCopyTo: (items: List<FileItem>, targetPath: String) -> Unit,
    onAnalyze: (path: String, label: String) -> Unit,
    onEditAccount: (accountId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (panels.size < MIN_PANELS) return
    val horizontalInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Column(modifier.fillMaxSize().background(LocalPageColor.current).windowInsetsPadding(horizontalInsets)) {
            val split = isSplitLayout(LocalConfiguration.current.screenWidthDp)
            val headerInTabs = split && isLowWindow(LocalConfiguration.current.screenHeightDp)
            if (headerInTabs) {
                Spacer(Modifier.statusBarsPadding())
            } else {
                PanelsHeader(panels.firstOrNull { it.id == activePanel } ?: panels.first(), onOpenDrawer)
            }
            val content = Modifier.weight(1f).padding(horizontal = 8.dp)
            if (split) {
                SplitPanels(panels, startPanel, endPanel, activePanel, barPosition, onOpenDrawer.takeIf { headerInTabs }, onActivePanelChange, onShowPanel, onAddPanel, onClosePanel, onCopyTo, onAnalyze, onEditAccount, content)
            } else {
                PagedPanels(panels, activePanel, barPosition, onActivePanelChange, onAddPanel, onClosePanel, onCopyTo, onAnalyze, onEditAccount, content)
            }
        }
    }
}

/** Above the folders: the drawer button, and the volume of the active panel with its free space. */
@Composable
private fun PanelsHeader(active: PanelEntry, onOpenDrawer: () -> Unit) {
    val state by active.viewModel.state.collectAsStateWithLifecycle()
    Row(
        modifier = Modifier.statusBarsPadding().fillMaxWidth().height(48.dp).padding(start = 4.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DrawerButton(onOpenDrawer)
        Text(
            text = state.volume?.label ?: state.breadcrumb.firstOrNull()?.label.orEmpty(),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
        )
        state.volume?.freeBytes?.let {
            Text(
                text = stringResource(R.string.browser_space_free, formatBytes(it)),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DrawerButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) { Icon(Icons.Filled.Menu, contentDescription = stringResource(R.string.action_open_drawer)) }
}

@Composable
private fun SplitPanels(
    panels: List<PanelEntry>,
    startPanel: PanelId,
    endPanel: PanelId,
    activePanel: PanelId,
    barPosition: PanelBarPosition,
    /** Set when the drawer button goes with the tabs because there is no header. */
    onOpenDrawer: (() -> Unit)?,
    onActivePanelChange: (PanelId) -> Unit,
    onShowPanel: (PanelId, PanelSlot) -> Unit,
    onAddPanel: () -> Unit,
    onClosePanel: (PanelId) -> Unit,
    onCopyTo: (items: List<FileItem>, targetPath: String) -> Unit,
    onAnalyze: (path: String, label: String) -> Unit,
    onEditAccount: (accountId: String) -> Unit,
    modifier: Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(PanelSlot.START to startPanel, PanelSlot.END to endPanel).forEach { (slot, id) ->
            val entry = panels.firstOrNull { it.id == id } ?: return@forEach
            val otherId = if (slot == PanelSlot.START) endPanel else startPanel
            // The panel on the other side has its tab there; swapping the two has its own button.
            val choices = panels.filter { it.id != otherId }
            val index = choices.indexOf(entry)
            val tabsState = rememberLazyListState()
            val drawerButton = onOpenDrawer.takeIf { slot == PanelSlot.START }
            val tabs = @Composable {
                PanelTabs(
                    panels = choices,
                    shownIndex = index,
                    isActive = activePanel == id,
                    position = barPosition,
                    listState = tabsState,
                    canClose = panels.size > MIN_PANELS,
                    onSelect = { onShowPanel(it, slot) },
                    onAdd = onAddPanel,
                    onClose = { onClosePanel(id) },
                    leading = drawerButton?.let { { DrawerButton(it) } },
                    onSwap = { onShowPanel(otherId, slot) },
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .activateOnTouch(id) { onActivePanelChange(id) },
            ) {
                if (barPosition == PanelBarPosition.TOP) tabs()
                // A slot that switches to another panel starts from a fresh composition (scroll position, dialogs).
                key(id) {
                    CompositionLocalProvider(LocalPanelTone provides entry.tone) {
                        BrowserScreen(
                            viewModel = entry.viewModel,
                            isActive = activePanel == id,
                            dragAndDropEnabled = true,
                            modifier = Modifier.weight(1f).clip(rememberFolderShape(tabsState, index, barPosition, flush = drawerButton == null)),
                            consumeNavigationBar = barPosition == PanelBarPosition.BOTTOM,
                            copyTargets = copyTargets(panels, from = id, preferred = otherId),
                            onCopyTo = onCopyTo,
                            onAnalyze = onAnalyze,
                            onEditAccount = onEditAccount,
                        )
                    }
                }
                if (barPosition == PanelBarPosition.BOTTOM) Box(Modifier.windowInsetsPadding(dockBottomInsets)) { tabs() }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PagedPanels(
    panels: List<PanelEntry>,
    activePanel: PanelId,
    barPosition: PanelBarPosition,
    onActivePanelChange: (PanelId) -> Unit,
    onAddPanel: () -> Unit,
    onClosePanel: (PanelId) -> Unit,
    onCopyTo: (items: List<FileItem>, targetPath: String) -> Unit,
    onAnalyze: (path: String, label: String) -> Unit,
    onEditAccount: (accountId: String) -> Unit,
    modifier: Modifier,
) {
    val activeIndex = panels.indexOfFirst { it.id == activePanel }.coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = activeIndex) { panels.size }
    // The tabs, adding and closing move the active panel; the pager follows it, and the other way round.
    LaunchedEffect(activeIndex, panels.size) {
        if (pagerState.currentPage != activeIndex) pagerState.animateScrollToPage(activeIndex)
    }
    LaunchedEffect(pagerState.settledPage) {
        panels.getOrNull(pagerState.settledPage)?.let { onActivePanelChange(it.id) }
    }
    // Copying offers the panel you come from first: usually the one you have just prepared as the destination.
    var current by rememberSaveable { mutableIntStateOf(activePanel.value) }
    var previous by rememberSaveable { mutableIntStateOf(activePanel.value) }
    LaunchedEffect(activePanel) {
        if (current != activePanel.value) {
            previous = current
            current = activePanel.value
        }
    }
    val tabsState = rememberLazyListState()
    val tabs = @Composable {
        PanelTabs(
            panels = panels,
            shownIndex = activeIndex,
            isActive = false,
            position = barPosition,
            listState = tabsState,
            canClose = panels.size > MIN_PANELS,
            onSelect = onActivePanelChange,
            onAdd = onAddPanel,
            onClose = { onClosePanel(panels[activeIndex].id) },
        )
    }
    Column(modifier = modifier.fillMaxWidth()) {
        if (barPosition == PanelBarPosition.TOP) tabs()
        HorizontalPager(
            state = pagerState,
            key = { panels[it].id.value },
            pageSpacing = 8.dp,
            modifier = Modifier.weight(1f),
        ) { page ->
            val entry = panels[page]
            CompositionLocalProvider(LocalPanelTone provides entry.tone) {
                BrowserScreen(
                    viewModel = entry.viewModel,
                    isActive = pagerState.currentPage == page,
                    dragAndDropEnabled = false,
                    modifier = Modifier.clip(rememberFolderShape(tabsState, page, barPosition)),
                    consumeNavigationBar = barPosition == PanelBarPosition.BOTTOM,
                    copyTargets = copyTargets(panels, from = entry.id, preferred = PanelId(previous)),
                    onCopyTo = onCopyTo,
                    onAnalyze = onAnalyze,
                    onEditAccount = onEditAccount,
                )
            }
        }
        if (barPosition == PanelBarPosition.BOTTOM) Box(Modifier.windowInsetsPadding(dockBottomInsets)) { tabs() }
    }
}

/**
 * Marks a panel as the one the drawer and back button act on as soon as it is touched. [panel] restarts
 * the listener when a slot starts showing another panel; otherwise it would keep activating the old one.
 */
private fun Modifier.activateOnTouch(panel: PanelId, onActivate: () -> Unit): Modifier =
    pointerInput(panel) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.type == PointerEventType.Press) onActivate()
            }
        }
    }
