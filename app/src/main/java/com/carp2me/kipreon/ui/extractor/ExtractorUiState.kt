package com.carp2me.kipreon.ui.extractor

data class ExtractorUiState(
    val urlInput: String = "https://example.com",
    val extractedText: String = "",
    val isExtractEnabled: Boolean = false
) {
    val canCopy: Boolean
        get() = extractedText.isNotBlank()
}