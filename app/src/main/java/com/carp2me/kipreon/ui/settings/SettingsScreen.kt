package com.carp2me.kipreon.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.TextButton

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onToggleVersionCode: (Boolean) -> Unit,
    onToggleWebViewTab: (Boolean) -> Unit,
    onLanguageSelected: (String) -> Unit
) {

    val context = LocalContext.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    val currentLanguage = AppLanguage.entries.find { it.tag == state.languageTag } ?: AppLanguage.System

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
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(android.R.string.cancel))
                }
            }
        )
    }
}

