package com.brechq.voicely

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.brechq.voicely.core.design.theme.VoicelyTheme
import com.brechq.voicely.ui.VoicelyApp

class MainActivity : ComponentActivity() {

    private val requestedTab = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestedTab.value = intent?.getStringExtra(EXTRA_START_TAB)

        val container = (application as VoicelyApplication).container
        setContent {
            VoicelyTheme {
                VoicelyApp(
                    container = container,
                    requestedTab = requestedTab.value,
                    onConsumeRequestedTab = { requestedTab.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedTab.value = intent.getStringExtra(EXTRA_START_TAB)
    }

    companion object {
        const val EXTRA_START_TAB = "com.brechq.voicely.EXTRA_START_TAB"
        const val TAB_RECORD = "record"
        const val TAB_NOTES = "notes"
        const val TAB_MODELS = "models"
        const val TAB_ABOUT = "about"
    }
}
