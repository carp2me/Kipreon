package com.carp2me.kipreon.ui.extractor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carp2me.kipreon.data.parser.ChatUrlParser
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONTokener
import kotlin.time.Duration.Companion.milliseconds

class ExtractorViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ExtractorUiState())
    val uiState: StateFlow<ExtractorUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null
    private var loadRequestId = 0

    fun setLoadStatusIndicator(newStatus: PageLoadStatus){
        _uiState.update { it.copy(loadStatus = newStatus) }
    }

    fun onUrlChange(newUrl: String) {
        _uiState.update { it.copy(urlInput = newUrl) }
    }

    fun onPageLoadStarted() {
        loadRequestId++
        loadJob?.cancel()
        _uiState.update { it.copy(loadStatus = PageLoadStatus.Loading, loadedUrl = "") }
    }

    fun onPageLoadFinished(url: String?){
        val currentRequestId = loadRequestId
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val targetUrl = url ?: _uiState.value.urlInput
            val delayMs = if (ChatUrlParser.isDeepSeekUrl(url ?: _uiState.value.urlInput)) 1500L else 150L
            delay(delayMs.milliseconds)
            if (currentRequestId == loadRequestId && _uiState.value.loadStatus == PageLoadStatus.Loading) {
                _uiState.update { it.copy(loadStatus = PageLoadStatus.Success, loadedUrl = targetUrl) }
            }
        }
    }

    fun onPageLoadError(errorStatus: PageLoadStatus) {
        loadJob?.cancel()
        _uiState.update { it.copy(loadStatus = errorStatus, loadedUrl = "") }
    }

    fun onRawJsResult(rawResult: String?, errmsg: String?, cleanForChat: Boolean = false) {
        val decoded = decodeJsString(rawResult, errmsg)
        val finalText = if (cleanForChat && decoded != errmsg) {
            ChatUrlParser.cleanDeepSeekText(decoded)
        } else {
            decoded
        }
        _uiState.update { it.copy(extractedText = finalText) }
    }

    private fun decodeJsString(rawResult: String?, errmsg: String?): String {
        if (rawResult.isNullOrBlank() || rawResult == "null") return errmsg ?: ""
        return runCatching {
            (JSONTokener(rawResult).nextValue() as? String) ?: errmsg ?: ""
        }.getOrDefault(rawResult)
    }
}