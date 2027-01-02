package com.alforjadigital.ultimatefiles.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.alforjadigital.ultimatefiles.R
import com.alforjadigital.ultimatefiles.ui.dualpanel.ClosePanelButton
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ClosePanelButtonTest {
    @get:Rule val compose = createComposeRule()

    private var closed = 0

    private fun string(id: Int, vararg args: Any) =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)

    private fun tapTheX() {
        compose.setContent { MaterialTheme { ClosePanelButton("Photos", Color.Black, onClose = { closed++ }) } }
        compose.onNodeWithContentDescription(string(R.string.panel_close)).performClick()
        compose.onNodeWithText(string(R.string.panel_close_message, "Photos")).assertIsDisplayed()
        assertEquals(0, closed)
    }

    @Test
    fun theXClosesThePanelOnlyAfterConfirming() {
        tapTheX()
        compose.onNodeWithText(string(R.string.action_close)).performClick()
        compose.onNodeWithText(string(R.string.panel_close_title)).assertDoesNotExist()
        assertEquals(1, closed)
    }

    @Test
    fun cancellingKeepsThePanel() {
        tapTheX()
        compose.onNodeWithText(string(R.string.action_cancel)).performClick()
        compose.onNodeWithText(string(R.string.panel_close_title)).assertDoesNotExist()
        assertEquals(0, closed)
    }
}
