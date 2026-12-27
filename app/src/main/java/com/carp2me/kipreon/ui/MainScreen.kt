package com.carp2me.kipreon.ui

import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carp2me.kipreon.R
import com.carp2me.kipreon.ui.about.AboutScreen
import com.carp2me.kipreon.ui.components.KipreonBottomMenu
import com.carp2me.kipreon.ui.extractor.ChatWebView
import com.carp2me.kipreon.ui.extractor.ExtractorScreen
import com.carp2me.kipreon.ui.extractor.ExtractorViewModel
import com.carp2me.kipreon.ui.navigation.AppScreen
import com.carp2me.kipreon.ui.settings.SettingsScreen
import com.carp2me.kipreon.ui.settings.SettingsViewModel
import com.carp2me.kipreon.ui.theme.LocalizedApp

@Composable
fun MainScreen(
    extractorViewModel: ExtractorViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val extractorState by extractorViewModel.uiState.collectAsState()
    val settingsState by settingsViewModel.uiState.collectAsState()
    val emptyResultErrMsg = stringResource(R.string.empty_result)

    var currentScreen by remember { mutableStateOf(AppScreen.Extractor) }
    val tabHistory = remember { mutableStateListOf<AppScreen>() }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var canWebViewGoBack by remember { mutableStateOf(false) }

    val visibleScreens = remember(settingsState.showWebViewTab) {
        AppScreen.entries.filter { it != AppScreen.WebView || settingsState.showWebViewTab }
    }

    fun navigateTo(newScreen: AppScreen) {
        if (newScreen != currentScreen) {
            tabHistory.add(currentScreen)
            currentScreen = newScreen
        }
    }

    val isBackHandlerEnabled = (currentScreen == AppScreen.WebView && canWebViewGoBack) || tabHistory.isNotEmpty()

    BackHandler(enabled = isBackHandlerEnabled) {
        if (currentScreen == AppScreen.WebView && webView?.canGoBack() == true) {
            webView?.goBack()
        } else if (tabHistory.isNotEmpty()) {
            currentScreen = tabHistory.removeAt(tabHistory.lastIndex)
        }
    }

    LaunchedEffect(settingsState.showWebViewTab) {
        if (!settingsState.showWebViewTab) {
            tabHistory.removeAll { it == AppScreen.WebView }
            if (currentScreen == AppScreen.WebView) {
                currentScreen = AppScreen.Extractor
            }
        }
    }

    LocalizedApp(languageTag = settingsState.languageTag) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                KipreonBottomMenu(
                    screens = visibleScreens,
                    currentScreen = currentScreen,
                    onScreenSelected = { navigateTo(it) }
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
                    onCanGoBackChanged = { canWebViewGoBack = it },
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
                                extractorViewModel.onRawJsResult(result, emptyResultErrMsg)
                            }
                        }
                    )

                    AppScreen.WebView -> {}
                    AppScreen.Settings -> SettingsScreen(
                        state = settingsState,
                        onToggleVersionCode = settingsViewModel::toggleShowVersionCode,
                        onToggleWebViewTab = settingsViewModel::toggleShowWebViewTab,
                        onLanguageSelected = settingsViewModel::setLanguage
                    )

                    AppScreen.About -> AboutScreen(
                        showVersionCode = settingsState.showVersionCode
                    )
                }
            }
        }
    }
}