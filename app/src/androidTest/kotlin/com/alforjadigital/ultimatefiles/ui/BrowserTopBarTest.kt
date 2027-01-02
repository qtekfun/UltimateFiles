package com.alforjadigital.ultimatefiles.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.alforjadigital.ultimatefiles.R
import com.alforjadigital.ultimatefiles.core.model.BreadcrumbSegment
import com.alforjadigital.ultimatefiles.core.model.SortOrder
import com.alforjadigital.ultimatefiles.core.model.ViewMode
import com.alforjadigital.ultimatefiles.ui.browser.BrowserTopBar
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BrowserTopBarTest {
    @get:Rule val compose = createComposeRule()

    private fun text(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    private val calls = mutableListOf<String>()

    private fun show() = compose.setContent {
        MaterialTheme {
            BrowserTopBar(
                segments = listOf(BreadcrumbSegment("Internal", "/")),
                sortOrder = SortOrder(),
                viewMode = ViewMode.LIST,
                searchQuery = null,
                onSegmentClick = {},
                onSearchClick = {},
                onSearchQueryChange = {},
                onNewFolder = { calls += "folder" },
                onNewFile = { calls += "file" },
                onSortSelected = {},
                onSelectAll = {},
                onToggleViewMode = {},
            )
        }
    }

    @Test
    fun newFolderIsInTheBarAndNewFileInTheMenu() {
        show()
        compose.onNodeWithContentDescription(text(R.string.action_new_folder)).performClick()
        compose.onNodeWithContentDescription(text(R.string.action_more)).performClick()
        compose.onNodeWithText(text(R.string.action_new_file)).performClick()
        assertEquals(listOf("folder", "file"), calls)
    }
}
