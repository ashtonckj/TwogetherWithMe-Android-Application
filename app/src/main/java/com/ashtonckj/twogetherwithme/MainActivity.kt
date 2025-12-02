package com.ashtonckj.twogetherwithme

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import com.ashtonckj.twogetherwithme.core.navigation.AppNavHost
import com.ashtonckj.twogetherwithme.core.ui.theme.TwogetherWithMeTheme
import com.ashtonckj.twogetherwithme.core.ui.theme.UserType
import com.ashtonckj.twogetherwithme.core.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MyApplication : Application()

@AndroidEntryPoint
class WithMe : ComponentActivity() {

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Create a state that forces recomposition when changed
            var refreshTrigger by remember { mutableStateOf(0) }

            // Get user type from session manager (will re-read when refreshTrigger changes)
            val userType = remember(refreshTrigger) {
                when {
                    sessionManager.isElderly() -> UserType.ELDERLY
                    sessionManager.isChildren() -> UserType.CHILDREN
                    else -> UserType.ELDERLY // Default
                }
            }

            TwogetherWithMeTheme(
                userType = userType,
                darkTheme = isSystemInDarkTheme()
            ) {
                val context = this

                // Provide a way for child composables to trigger refresh
                CompositionLocalProvider(
                    LocalRefreshTrigger provides { refreshTrigger++ }
                ) {
                    AppNavHost(
                        context = context
                    )
                }
            }
        }
    }
}

// CompositionLocal to trigger theme refresh from anywhere
val LocalRefreshTrigger = compositionLocalOf<() -> Unit> {
    error("No refresh trigger provided")
}