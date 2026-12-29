package com.alforjadigital.ultimatefiles

import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat
import android.graphics.Color
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.alforjadigital.ultimatefiles.data.system.IncomingFiles
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alforjadigital.ultimatefiles.core.model.AccentColor
import com.alforjadigital.ultimatefiles.core.model.ThemeMode
import com.alforjadigital.ultimatefiles.ui.main.MainScreen
import com.alforjadigital.ultimatefiles.ui.main.StoragePermissionGate
import com.alforjadigital.ultimatefiles.ui.settings.SettingsViewModel
import com.alforjadigital.ultimatefiles.ui.theme.UltimateFilesTheme
import com.alforjadigital.ultimatefiles.ui.theme.resolveDarkTheme
import org.koin.mp.KoinPlatform

class MainActivity : ComponentActivity() {
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncoming(intent)
    }

    /**
     * "Open with" or "Share" from another app (an e-mail attachment, say): an archive opened here is shown as a
     * folder; any other file is offered for saving in the folder the user picks.
     */
    private fun handleIncoming(intent: Intent?) {
        intent ?: return
        val view = intent.action == Intent.ACTION_VIEW
        val uris = when (intent.action) {
            Intent.ACTION_VIEW -> listOfNotNull(intent.data)
            Intent.ACTION_SEND -> listOfNotNull(intent.streamExtra())
            Intent.ACTION_SEND_MULTIPLE -> intent.streamsExtra()
            else -> return
        }
        lifecycleScope.launch {
            KoinPlatform.getKoin().get<IncomingFiles>().accept(uris, browseArchives = view).onFailure {
                Toast.makeText(this@MainActivity, getString(R.string.incoming_failed, it.message.orEmpty()), Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun Intent.streamExtra(): Uri? = IntentCompat.getParcelableExtra(this, Intent.EXTRA_STREAM, Uri::class.java)

    private fun Intent.streamsExtra(): List<Uri> =
        IntentCompat.getParcelableArrayListExtra(this, Intent.EXTRA_STREAM, Uri::class.java).orEmpty().filterNotNull()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // A restored activity already handled the intent that started it.
        if (savedInstanceState == null) handleIncoming(intent)
        setContent {
            val koin = remember { KoinPlatform.getKoin() }
            val settings = viewModel<SettingsViewModel>(
                factory = viewModelFactory { initializer { koin.get<SettingsViewModel>() } },
            )
            val preferences by settings.preferences.collectAsStateWithLifecycle()
            val themeMode = preferences?.themeMode ?: ThemeMode.SYSTEM
            val darkTheme = resolveDarkTheme(themeMode, isSystemInDarkTheme())

            // The chosen theme may differ from the system one, so the bar icons must follow it.
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                )
                onDispose {}
            }

            UltimateFilesTheme(
                themeMode = themeMode,
                dynamicColor = preferences?.dynamicColor ?: false,
                accent = preferences?.accentColor ?: AccentColor.GREEN,
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    // Wait for the stored theme so the app does not flash the default one at start.
                    if (preferences != null) StoragePermissionGate { MainScreen() }
                }
            }
        }
    }
}
