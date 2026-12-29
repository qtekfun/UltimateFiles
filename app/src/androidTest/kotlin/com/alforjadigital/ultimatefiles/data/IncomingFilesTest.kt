package com.alforjadigital.ultimatefiles.data

import android.net.Uri
import androidx.core.content.FileProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.alforjadigital.ultimatefiles.data.system.IncomingFiles
import com.alforjadigital.ultimatefiles.domain.clipboard.ClipboardManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class IncomingFilesTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    /** Another app must not get this one to hand out its own private files. */
    @Test
    fun filesOfTheAppItselfAreRefused() = runBlocking {
        val secret = File(context.filesDir, "secret.txt").apply { writeText("secret") }
        try {
            val incoming = IncomingFiles(context, ClipboardManager())
            listOf(
                Uri.fromFile(secret),
                Uri.parse("file:///data/data/${context.packageName}/files/secret.txt"),
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", secret),
            ).forEach { uri ->
                assertTrue(uri.toString(), incoming.accept(listOf(uri), browseArchives = true).isFailure)
                assertNull(incoming.pending.value)
            }
        } finally {
            secret.delete()
        }
    }
}
