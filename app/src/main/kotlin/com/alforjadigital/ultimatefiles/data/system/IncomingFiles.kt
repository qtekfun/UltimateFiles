package com.alforjadigital.ultimatefiles.data.system

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import com.alforjadigital.ultimatefiles.core.model.FileItem
import com.alforjadigital.ultimatefiles.core.util.MimeTypes
import com.alforjadigital.ultimatefiles.domain.clipboard.ClipboardManager
import com.alforjadigital.ultimatefiles.domain.usecase.ArchiveFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

/** What the app shows for files another app handed over. */
sealed interface Incoming {
    /** An archive opened with UltimateFiles: shown as a folder. */
    data class Browse(val path: String) : Incoming

    /** Files to keep: they wait on the clipboard until the user picks a folder. */
    data object Save : Incoming
}

/**
 * Files other apps hand to UltimateFiles ("open with" or "share"). Another app's `content://` URI is only readable
 * through the resolver, and only for a while, so each file is copied to the cache first. An opened archive is then
 * browsed like any local file; any other file waits on the clipboard to be saved in the folder the user chooses.
 */
class IncomingFiles(
    private val context: Context,
    private val clipboard: ClipboardManager,
) {
    private val _pending = MutableStateFlow<Incoming?>(null)

    /** Files that arrived and have not been shown yet. */
    val pending: StateFlow<Incoming?> = _pending.asStateFlow()

    /** An archive opened here is browsed; anything else, or a share, is offered for saving. */
    suspend fun accept(uris: List<Uri>, browseArchives: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (uris.isEmpty()) throw IOException("Nothing to save")
            if (!uris.all(::isFromAnotherApp)) throw IOException("Not a file of another app")
            val root = File(context.cacheDir, "incoming").apply { mkdirs() }
            val cutoff = System.currentTimeMillis() - MAX_AGE_MILLIS
            root.listFiles()?.filter { it.lastModified() < cutoff }?.forEach { it.deleteRecursively() }
            val folder = File(root, UUID.randomUUID().toString()).apply { mkdirs() }
            val names = mutableSetOf<String>()
            val files = uris.map { uri ->
                val name = unique(withExtension(displayName(uri), context.contentResolver.getType(uri)), names)
                val target = File(folder, name)
                val input = context.contentResolver.openInputStream(uri) ?: throw IOException("Cannot read $uri")
                input.use { source -> target.outputStream().use { source.copyTo(it) } }
                target
            }
            val single = files.singleOrNull()
            if (browseArchives && single != null && ArchiveFormat.of(single.name) != null) {
                _pending.value = Incoming.Browse(single.path)
            } else {
                clipboard.save(folder.path, files.map { it.toItem() })
                _pending.value = Incoming.Save
            }
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun consume() {
        _pending.value = null
    }

    /**
     * This app can read its own private folder, so a path inside it or a URI of its own provider would let another app
     * have it copy its own data.
     */
    private fun isFromAnotherApp(uri: Uri): Boolean {
        if (uri.scheme == "content") {
            val authority = uri.authority.orEmpty().substringAfterLast('@')
            return authority.isNotEmpty() && !authority.startsWith(context.packageName)
        }
        val file = File(uri.path ?: return false).canonicalFile
        return uri.scheme == "file" && !file.startsWith(context.dataDir.canonicalFile) && !file.startsWith("/data/data")
    }

    private fun File.toItem() = FileItem(path, name, false, length(), lastModified(), MimeTypes.fromName(name))

    /** Two shared files may carry the same name; the second gets a number so neither overwrites the other. */
    private fun unique(name: String, taken: MutableSet<String>): String {
        var candidate = name
        var n = 2
        while (!taken.add(candidate)) {
            val dot = name.lastIndexOf('.').takeIf { it > 0 } ?: name.length
            candidate = "${name.substring(0, dot)} ($n)${name.substring(dot)}"
            n++
        }
        return candidate
    }

    private fun displayName(uri: Uri): String {
        if (uri.scheme == "content") {
            try {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0)?.takeIf { it.isNotBlank() }?.let { return it.substringAfterLast('/') }
                }
            } catch (_: Exception) {
                // Another app answers: without a name from it, the address has one.
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() } ?: "file"
    }

    /** Apps often send a name without a usable extension; the MIME type then says what it is. */
    private fun withExtension(name: String, mime: String?): String {
        val archive = when (mime?.lowercase()) {
            "application/zip", "application/x-zip-compressed" -> ".zip"
            "application/x-7z-compressed" -> ".7z"
            "application/x-tar" -> ".tar"
            "application/gzip", "application/x-gzip", "application/x-gtar", "application/x-compressed-tar" -> ".tar.gz"
            else -> null
        }
        if (archive != null) return if (ArchiveFormat.of(name) != null) name else name + archive
        if (name.contains('.') || mime == null) return name
        return MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.let { "$name.$it" } ?: name
    }

    private companion object {
        const val MAX_AGE_MILLIS = 3L * 24 * 60 * 60 * 1000
    }
}
