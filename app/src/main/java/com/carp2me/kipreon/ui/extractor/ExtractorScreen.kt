package com.carp2me.kipreon.ui.extractor

import android.webkit.WebView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.carp2me.kipreon.ui.components.KipreonTopBar

@Composable
fun ExtractorScreen(
    state: ExtractorUiState,
    contentPadding: PaddingValues,
    onUrlChange: (String) -> Unit,
    onLoadStarted: () -> Unit,
    onLoadFinished: () -> Unit,
    onRawJsResult: (String?) -> Unit
) {
    var webView by remember { mutableStateOf<WebView?>(null) }
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(16.dp)
    ) {
        KipreonTopBar()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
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
                    onClick = {
                        webView?.loadUrl(state.urlInput)
                        onLoadStarted()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Загрузить")
                }

                Button(
                    onClick = {
                        webView?.evaluateJavascript("document.body.innerText") { result ->
                            onRawJsResult(result)
                        }
                    },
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
                    .heightIn(min = 200.dp, max = 500.dp),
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
                onClick = {
                    clipboard.setText(AnnotatedString(state.extractedText))
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = state.canCopy
            ) {
                Text("Копировать текст")
            }

            Spacer(Modifier.height(12.dp))
        }

        ChatWebView(
            onWebViewReady = { webView = it },
            onPageStarted = onLoadStarted,
            onPageFinished = onLoadFinished,
            modifier = Modifier
                .fillMaxWidth()
                .height(450.dp)
        )
    }
}