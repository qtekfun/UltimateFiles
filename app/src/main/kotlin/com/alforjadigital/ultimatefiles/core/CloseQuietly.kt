package com.alforjadigital.ultimatefiles.core

/** Closes something that is no longer needed. A failure changes nothing: what mattered is done or has already failed. */
internal fun AutoCloseable.closeQuietly() {
    try {
        close()
    } catch (_: Exception) {
        // Nothing to do about it.
    }
}
