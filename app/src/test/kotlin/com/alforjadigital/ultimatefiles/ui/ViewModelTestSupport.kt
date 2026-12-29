package com.alforjadigital.ultimatefiles.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout

/**
 * Cancels the view model's coroutines and waits for them to end. Cancelling alone is not enough: one
 * that is inside `withContext(Dispatchers.IO)` still resumes on Main afterwards, and if that happens
 * after `Dispatchers.resetMain()` the exception is reported by whichever test runs next.
 */
fun ViewModel.cancelAndWait() = runBlocking {
    withTimeout(10_000) { viewModelScope.coroutineContext.job.cancelAndJoin() }
}
