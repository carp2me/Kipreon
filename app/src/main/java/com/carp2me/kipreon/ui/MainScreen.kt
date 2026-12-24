package com.carp2me.kipreon.ui

import android.webkit.WebView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carp2me.kipreon.ui.about.AboutScreen
import com.carp2me.kipreon.ui.components.KipreonBottomMenu
import com.carp2me.kipreon.ui.extractor.ChatWebView
import com.carp2me.kipreon.ui.extractor.ExtractorScreen
import com.carp2me.kipreon.ui.extractor.ExtractorViewModel
import com.carp2me.kipreon.ui.navigation.AppScreen
import com.carp2me.kipreon.ui.settings.SettingsScreen
import com.carp2me.kipreon.ui.settings.SettingsViewModel

@Composable
fun MainScreen(
    extractorViewModel: ExtractorViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val extractorState by extractorViewModel.uiState.collectAsState()
    val settingsState by settingsViewModel.uiState.collectAsState()

    var currentScreen by remember { mutableStateOf(AppScreen.Extractor) }
    var webView by remember { mutableStateOf<WebView?>(null) }

    val visibleScreens = remember(settingsState.showWebViewTab) {
        AppScreen.entries.filter { it != AppScreen.WebView || settingsState.showWebViewTab }
    }

    LaunchedEffect(settingsState.showWebViewTab) {
        if (!settingsState.showWebViewTab && currentScreen == AppScreen.WebView) {
            currentScreen = AppScreen.Extractor
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            KipreonBottomMenu(
                screens = visibleScreens,
                currentScreen = currentScreen,
                onScreenSelected = { currentScreen = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWebViewActive = currentScreen == AppScreen.WebView
            ChatWebView(
                onWebViewReady = { webView = it },
                onPageStarted = extractorViewModel::onPageLoadStarted,
                onPageFinished = extractorViewModel::onPageLoadFinished,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(if (isWebViewActive) 1f else -1f)
                    .alpha(if (isWebViewActive) 1f else 0f)
            )

            when (currentScreen) {
                AppScreen.Extractor -> ExtractorScreen(
                    state = extractorState,
                    onUrlChange = extractorViewModel::onUrlChange,
                    onLoadClick = {
                        webView?.loadUrl(extractorState.urlInput)
                        extractorViewModel.onPageLoadStarted()
                    },
                    onExtractClick = {
                        webView?.evaluateJavascript("document.body.innerText") { result ->
                            extractorViewModel.onRawJsResult(result)
                        }
                    }
                )
                AppScreen.WebView -> {}
                AppScreen.Settings -> SettingsScreen(
                    state = settingsState,
                    onToggleVersionCode = settingsViewModel::toggleShowVersionCode,
                    onToggleWebViewTab = settingsViewModel::toggleShowWebViewTab
                )
                AppScreen.About -> AboutScreen(
                    showVersionCode = settingsState.showVersionCode
                )
            }
        }
    }
}