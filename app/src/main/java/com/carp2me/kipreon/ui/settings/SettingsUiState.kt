package com.carp2me.kipreon.ui.settings

data class SettingsUiState(
    val showVersionCode: Boolean = false,
    val showWebViewTab: Boolean = true,
    val languageTag: String = "",
    val saveLocationMode: String = SaveLocationMode.AskEveryTime.key,
    val enableChatExtractExperimental: Boolean = false
)
