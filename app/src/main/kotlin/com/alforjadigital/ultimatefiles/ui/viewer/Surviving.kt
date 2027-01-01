package com.alforjadigital.ultimatefiles.ui.viewer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Runs [block] to its end, even if the screen is being destroyed or already is. For short writes that must not be lost. */
internal fun ViewModel.launchSurviving(block: suspend CoroutineScope.() -> Unit) {
    CoroutineScope(viewModelScope.coroutineContext.minusKey(Job)).launch(block = block)
}
