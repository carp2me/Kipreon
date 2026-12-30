package com.carp2me.kipreon.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.carp2me.kipreon.R
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TextButton

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onToggleVersionCode: (Boolean) -> Unit,
    onToggleWebViewTab: (Boolean) -> Unit,
    onLanguageSelected: (String) -> Unit,
    onFolderSelected: (String) -> Unit,
    onToggleChatExtract: (Boolean) -> Unit,
    onClearCacheClick: () -> Unit
) {

    val context = LocalContext.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showSetPreferredFolderDialog by remember { mutableStateOf(false) }
    var showClearCacheAlert by remember { mutableStateOf(false) }
    val currentLanguage = AppLanguage.entries.find { it.tag == state.languageTag } ?: AppLanguage.System
    val currentLocation = SaveLocationMode.entries.find { it.key == state.saveLocationMode } ?: SaveLocationMode.AskEveryTime

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.tab_settings),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp)
        )

        ListItem(
            headlineContent = { Text(stringResource(R.string.language)) },
            supportingContent = { Text(currentLanguage.getDisplayName(context)) },
            modifier = Modifier.clickable { showLanguageDialog = true }
        )

        ListItem(
            headlineContent = { Text(stringResource(R.string.preferred_folder)) },
            supportingContent = { Text(currentLocation.getDisplayName(context)) },
            modifier = Modifier.clickable { showSetPreferredFolderDialog = true }
        )

        ListItem(
            headlineContent = { Text(stringResource(R.string.setting_show_version_code)) },
            supportingContent = { Text(stringResource(R.string.setting_show_version_code_desc)) },
            trailingContent = {
                Switch(
                    checked = state.showVersionCode,
                    onCheckedChange = onToggleVersionCode
                )
            },
            modifier = Modifier.clickable { onToggleVersionCode(!state.showVersionCode) }
        )

        ListItem(
            headlineContent = { Text(stringResource(R.string.setting_show_webview)) },
            supportingContent = { Text(stringResource(R.string.setting_show_webview_desc)) },
            trailingContent = {
                Switch(
                    checked = state.showWebViewTab,
                    onCheckedChange = onToggleWebViewTab
                )
            },
            modifier = Modifier.clickable { onToggleWebViewTab(!state.showWebViewTab) }
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.experimental_settings),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            HorizontalDivider(modifier = Modifier.weight(1f))
        }

        ListItem(
            headlineContent = { Text(stringResource(R.string.setting_chat_extract)) },
            supportingContent = { Text(stringResource(R.string.setting_chat_extract_desc)) },
            trailingContent = {
                Switch(
                    checked = state.enableChatExtractExperimental,
                    onCheckedChange = onToggleChatExtract
                )
            },
            modifier = Modifier.clickable { onToggleChatExtract(!state.enableChatExtractExperimental) }
        )

        ListItem(
            headlineContent = { Text(stringResource(R.string.setting_clear_cache)) },
            supportingContent = { Text(stringResource(R.string.setting_clear_cache_desc)) },
            modifier = Modifier.clickable { showClearCacheAlert = true }
        )
    }
    
    if(showClearCacheAlert){
        AlertDialog(
            onDismissRequest = {showClearCacheAlert = false},
            title = {Text(stringResource(R.string.clear_cache_alert_title)) },
            text = {Text(stringResource(R.string.clear_cache_alert))},
            confirmButton = {
                TextButton(onClick = { onClearCacheClick(); showClearCacheAlert = false } ) {
                    Text(stringResource(R.string.clear_cache_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = {showClearCacheAlert=false}) {
                    Text(stringResource(android.R.string.cancel))
                }
            }
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.language)) },
            text = {
                Column {
                    AppLanguage.entries.forEach { language ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showLanguageDialog = false
                                    onLanguageSelected(language.tag)
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (language == currentLanguage),
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = language.getDisplayName(context),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false}) {
                    Text(stringResource(android.R.string.cancel))
                }
            }
        )
    }

    if (showSetPreferredFolderDialog) {
        AlertDialog(
            onDismissRequest = { showSetPreferredFolderDialog = false },
            title = { Text(stringResource(R.string.preferred_folder)) },
            text = {
                Column {
                    SaveLocationMode.entries.forEach { location ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showSetPreferredFolderDialog = false
                                    onFolderSelected(location.key)
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (location == currentLocation),
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = location.getDisplayName(context),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSetPreferredFolderDialog = false }) {
                    Text(stringResource(android.R.string.cancel))
                }
            }
        )
    }


}

