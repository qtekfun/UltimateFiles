package com.alforjadigital.ultimatefiles.domain.repository

import com.alforjadigital.ultimatefiles.core.model.Favorite
import com.alforjadigital.ultimatefiles.core.model.AccentColor
import com.alforjadigital.ultimatefiles.core.model.PanelBarPosition
import com.alforjadigital.ultimatefiles.core.model.PanelId
import com.alforjadigital.ultimatefiles.core.model.SortOrder
import com.alforjadigital.ultimatefiles.core.model.ThemeMode
import com.alforjadigital.ultimatefiles.core.model.UserPreferences
import com.alforjadigital.ultimatefiles.core.model.ViewMode
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun setViewMode(mode: ViewMode)

    suspend fun setSortOrder(order: SortOrder)

    suspend fun setLastDirectory(panel: PanelId, directoryPath: String)

    /** Stores which panels are open; the saved directories of panels no longer listed are forgotten. */
    suspend fun setPanelIds(panels: List<PanelId>)

    suspend fun setPanelBarPosition(position: PanelBarPosition)

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setDynamicColor(enabled: Boolean)

    suspend fun setAccentColor(accent: AccentColor)

    /** Adds [favorite] at the end, or removes the one with its path when [on] is false. */
    suspend fun setFavorite(favorite: Favorite, on: Boolean)

    suspend fun setVerifyCopies(enabled: Boolean)

    suspend fun setThumbnailsOnNetwork(enabled: Boolean)
}
