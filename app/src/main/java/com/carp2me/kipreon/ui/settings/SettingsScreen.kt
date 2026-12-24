package com.carp2me.kipreon.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onToggleVersionCode: (Boolean) -> Unit,
    onToggleWebViewTab: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Настройки",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp)
        )

        ListItem(
            headlineContent = { Text("Показать код версии") },
            supportingContent = { Text("Отображать versionCode в разделе «О приложении»") },
            trailingContent = {
                Switch(
                    checked = state.showVersionCode,
                    onCheckedChange = onToggleVersionCode
                )
            },
            modifier = Modifier.clickable { onToggleVersionCode(!state.showVersionCode) }
        )

        ListItem(
            headlineContent = { Text("Показать WebView") },
            supportingContent = { Text("Отображать вкладку браузера в нижнем меню") },
            trailingContent = {
                Switch(
                    checked = state.showWebViewTab,
                    onCheckedChange = onToggleWebViewTab
                )
            },
            modifier = Modifier.clickable { onToggleWebViewTab(!state.showWebViewTab) }
        )
    }
}