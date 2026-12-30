package com.carp2me.kipreon.ui.extractor

import com.carp2me.kipreon.data.parser.ChatUrlParser

data class ExtractorUiState(
    val urlInput: String = "https://example.com",
    val loadedUrl: String = "",
    val extractedText: String = "",
    val loadStatus: PageLoadStatus = PageLoadStatus.Idle
) {
    val canCopy: Boolean
        get() = extractedText.isNotBlank()
    val isExtractEnabled: Boolean
        get() = loadStatus == PageLoadStatus.Success
    val isChatExtractAvailable: Boolean
        get() = isExtractEnabled && ChatUrlParser.isDeepSeekUrl(loadedUrl)
}