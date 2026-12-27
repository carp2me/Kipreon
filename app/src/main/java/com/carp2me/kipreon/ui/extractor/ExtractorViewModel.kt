package com.carp2me.kipreon.ui.extractor

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import com.carp2me.kipreon.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONTokener

class ExtractorViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ExtractorUiState())
    val uiState: StateFlow<ExtractorUiState> = _uiState.asStateFlow()

    fun onUrlChange(newUrl: String) {
        _uiState.update { it.copy(urlInput = newUrl) }
    }

    fun onPageLoadStarted() {
        _uiState.update { it.copy(isExtractEnabled = false) }
    }

    fun onPageLoadFinished(){
        _uiState.update { it.copy(isExtractEnabled = true) }
    }

    fun onRawJsResult(rawResult: String?, errmsg: String?) {
        val decoded = decodeJsString(rawResult, errmsg)
        _uiState.update { it.copy(extractedText = decoded) }
    }

    private fun decodeJsString(rawResult: String?, errmsg: String?): String {
        if (rawResult.isNullOrBlank() || rawResult == "null") return errmsg ?: ""
        return runCatching {
            (JSONTokener(rawResult).nextValue() as? String) ?: errmsg ?: ""
        }.getOrDefault(rawResult)
    }
}