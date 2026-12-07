package com.muslimhub.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muslimhub.app.core.theme.MuslimHubTheme
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.ui.MuslimHubApp

class MainActivity : AppCompatActivity() {

    private var deepLinkRequest by mutableStateOf<DeepLinkRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        deepLinkRequest = parseDeepLink(intent)

        val container = (application as MuslimHubApplication).container
        setContent {
            val settings by container.preferences.settingsFlow.collectAsStateWithLifecycle(
                initialValue = container.preferences.getSyncSettings()
            )
            MuslimHubTheme(settings = settings) {
                MuslimHubApp(
                    container = container,
                    settings = settings,
                    deepLinkRequest = deepLinkRequest,
                    onConsumeDeepLink = { deepLinkRequest = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLinkRequest = parseDeepLink(intent)
    }

    private fun parseDeepLink(intent: Intent?): DeepLinkRequest? {
        val dest = intent?.getStringExtra(EXTRA_NAV_DEST) ?: return null
        val hadithId = intent.getStringExtra(EXTRA_HADITH_ID)
        return DeepLinkRequest(dest, hadithId, System.nanoTime())
    }

    data class DeepLinkRequest(
        val destination: String,
        val hadithId: String?,
        val token: Long
    )

    companion object {
        const val EXTRA_NAV_DEST = "extra_nav_dest"
        const val EXTRA_HADITH_ID = "extra_hadith_id"
        const val DEST_HOME = "home"
        const val DEST_AZKAR = "azkar"
        const val DEST_HADITH_DETAIL = "hadith_detail"
    }
}
