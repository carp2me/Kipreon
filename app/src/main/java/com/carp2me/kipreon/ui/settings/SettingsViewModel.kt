package com.carp2me.kipreon.ui.settings

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import androidx.core.content.edit

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("kipreon_settings", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            showVersionCode = prefs.getBoolean("show_version_code", false),
            showWebViewTab = prefs.getBoolean("show_webview_tab", true),
            languageTag = prefs.getString("language_tag", "") ?: "",
            saveLocationMode = prefs.getString("save_location_mode", "ask") ?: "ask",
            enableChatExtractExperimental = prefs.getBoolean("enable_chat_extract_experimental", false)
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun toggleShowVersionCode(enabled: Boolean) {
        prefs.edit { putBoolean("show_version_code", enabled) }
        _uiState.update { it.copy(showVersionCode = enabled) }
    }

    fun toggleShowWebViewTab(enabled: Boolean) {
        prefs.edit { putBoolean("show_webview_tab", enabled) }
        _uiState.update { it.copy(showWebViewTab = enabled) }
    }

    fun toggleEnableChatExtractExperimental(enabled: Boolean){
        prefs.edit { putBoolean("enable_chat_extract_experimental", enabled) }
        _uiState.update { it.copy(enableChatExtractExperimental = enabled) }
    }

    fun setLanguage(tag: String) {
        prefs.edit { putString("language_tag", tag) }
        _uiState.update { it.copy(languageTag = tag) }
    }

    fun setSaveLocationMode(key: String) {
        prefs.edit { putString("save_location_mode", key) }
        _uiState.update { it.copy(saveLocationMode = key) }
    }
}