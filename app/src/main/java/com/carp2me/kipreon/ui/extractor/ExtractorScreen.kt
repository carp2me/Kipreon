package com.carp2me.kipreon.ui.extractor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp

@Composable
fun ExtractorScreen(
    state: ExtractorUiState,
    onUrlChange: (String) -> Unit,
    onLoadClick: () -> Unit,
    onExtractClick: () -> Unit
) {
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = state.urlInput,
            onValueChange = onUrlChange,
            label = { Text("Ссылка на чат") },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("https://chat.deepseek.com/share/...") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onLoadClick,
                modifier = Modifier.weight(1f)
            ) {
                Text("Загрузить")
            }

            Button(
                onClick = onExtractClick,
                enabled = state.isExtractEnabled,
                modifier = Modifier.weight(1f)
            ) {
                Text("Вытащить текст")
            }
        }

        Spacer(Modifier.height(8.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            tonalElevation = 2.dp
        ) {
            Text(
                text = state.extractedText.ifEmpty { "Text will be here..." },
                modifier = Modifier
                    .padding(8.dp)
                    .verticalScroll(rememberScrollState())
            )
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = { clipboard.setText(AnnotatedString(state.extractedText)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = state.canCopy
        ) {
            Text("Копировать текст")
        }
    }
}
