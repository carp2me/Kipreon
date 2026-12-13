package com.carp2me.kipreon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.carp2me.kipreon.ui.extractor.ExtractorScreen
import com.carp2me.kipreon.ui.extractor.ExtractorViewModel
import com.carp2me.kipreon.ui.theme.KipreonTheme
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KipreonTheme {
                val extractorViewModel: ExtractorViewModel = viewModel()
                val state by extractorViewModel.uiState.collectAsState()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExtractorScreen(
                        state = state,
                        contentPadding = innerPadding,
                        onUrlChange = extractorViewModel::onUrlChange,
                        onLoadStarted = extractorViewModel::onPageLoadStarted,
                        onLoadFinished = extractorViewModel::onPageLoadFinished,
                        onRawJsResult = extractorViewModel::onRawJsResult
                    )
                }
            }
        }
    }
}