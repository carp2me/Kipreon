package com.carp2me.kipreon.ui.extractor

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.carp2me.kipreon.R
import com.carp2me.kipreon.data.export.TextFileSaver

@Composable
fun ExtractorScreen(
    state: ExtractorUiState,
    onUrlChange: (String) -> Unit,
    onLoadClick: () -> Unit,
    onExtractClick: () -> Unit
) {
    val clipboard = LocalClipboardManager.current

    val context = LocalContext.current
    var showSaveDialog by remember { mutableStateOf(false) }
    val savedMessage = stringResource(R.string.toast_saved)
    val errorMessage = stringResource(R.string.toast_save_error)
    val savedDownloadsFormat = stringResource(R.string.toast_saved_downloads)

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            TextFileSaver.saveToUri(context, uri, state.extractedText)
                .onSuccess { Toast.makeText(context, savedMessage, Toast.LENGTH_SHORT).show() }
                .onFailure { Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show() }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(stringResource(R.string.save_dialog_title)) },
            text = { Text(stringResource(R.string.save_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSaveDialog = false
                        TextFileSaver.saveToDownloads(context, state.extractedText)
                            .onSuccess { name ->
                                Toast.makeText(context, savedDownloadsFormat.format(name), Toast.LENGTH_SHORT).show()
                            }
                            .onFailure {
                                Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                            }
                    }
                ) {
                    Text(stringResource(R.string.save_in_downloads))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSaveDialog = false
                        createDocumentLauncher.launch(TextFileSaver.generateDefaultFileName())
                    }
                ) {
                    Text(stringResource(R.string.save_in_other_folder))
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = state.urlInput,
            onValueChange = onUrlChange,
            label = { Text(stringResource(R.string.url_label)) },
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
                Text(stringResource(R.string.btn_load))
            }

            Button(
                onClick = onExtractClick,
                enabled = state.isExtractEnabled,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.btn_extract))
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
                text = state.extractedText.ifEmpty { stringResource(R.string.extracted_placeholder) },
                modifier = Modifier
                    .padding(8.dp)
                    .verticalScroll(rememberScrollState())
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { clipboard.setText(AnnotatedString(state.extractedText)) },
                modifier = Modifier.weight(1f),
                enabled = state.canCopy
            ) {
                Text(stringResource(R.string.btn_copy))
            }
            Button(
                onClick = { showSaveDialog = true },
                modifier = Modifier.weight(1f),
                enabled = state.canCopy
            ) {
                Text(stringResource(R.string.btn_save_txt))
            }
        }
    }
}
