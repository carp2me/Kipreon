package com.carp2me.kipreon.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.carp2me.kipreon.R
import com.carp2me.kipreon.data.appinfo.rememberAppVersion

@Composable
fun AboutScreen(showVersionCode: Boolean) {
    val uriHandler = LocalUriHandler.current
    val appVersion = rememberAppVersion()

    val versionText = if (showVersionCode) {
        stringResource(R.string.version_code_format, appVersion.versionName, appVersion.versionCode)
    } else {
        stringResource(R.string.version_format, appVersion.versionName)
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Kipreon",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = versionText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { uriHandler.openUri("https://github.com/carp2me/Kipreon") }) {
                Text(stringResource(R.string.btn_telegram))
            }
            OutlinedButton(onClick = { uriHandler.openUri("https://t.me/carp2me_channel") }) {
                Text(stringResource(R.string.btn_github))
            }
        }
    }
}