package com.carp2me.kipreon.ui.extractor

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.carp2me.kipreon.R
import com.carp2me.kipreon.data.export.TextFileSaver
import com.carp2me.kipreon.data.parser.ChatUrlParser
import com.carp2me.kipreon.ui.settings.SaveLocationMode

@Composable
fun ExtractorScreen(
    state: ExtractorUiState,
    isChatExtractEnabled: Boolean,
    saveLocationMode: SaveLocationMode,
    onUrlChange: (String) -> Unit,
    onLoadClick: () -> Unit,
    onExtractClick: () -> Unit,
    onSaveLocationModeChanged: (String) -> Unit,
    onExtractChatClick: () -> Unit
) {
    val clipboard = LocalClipboardManager.current

    val context = LocalContext.current
    var showSaveDialog by remember { mutableStateOf(false) }
    val savedMessage = stringResource(R.string.toast_saved)
    val errorMessage = stringResource(R.string.toast_save_error)
    val savedDownloadsFormat = stringResource(R.string.toast_saved_downloads)
    val focusManager = LocalFocusManager.current
    var dontAskAgain by remember { mutableStateOf(saveLocationMode != SaveLocationMode.AskEveryTime) }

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
        Column {
            AlertDialog(
                onDismissRequest = { showSaveDialog = false },
                title = {
                    CompositionLocalProvider(LocalContext provides context) {
                        Text(stringResource(R.string.save_dialog_title))
                    }
                },
                text = {
                    Column() {
                        CompositionLocalProvider(LocalContext provides context) {
                            Text(stringResource(R.string.save_dialog_message))
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { dontAskAgain = !dontAskAgain }
                                .padding(top = 12.dp)
                        ) {
                            Checkbox(
                                checked = dontAskAgain,
                                onCheckedChange = { dontAskAgain = it }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.dont_ask_again))
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showSaveDialog = false
                            TextFileSaver.saveToDownloads(context, state.extractedText)
                                .onSuccess { name ->
                                    Toast.makeText(
                                        context,
                                        savedDownloadsFormat.format(name),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .onFailure {
                                    Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT)
                                        .show()
                                }
                            if (dontAskAgain) {
                                onSaveLocationModeChanged(SaveLocationMode.Downloads.key)
                            }
                        }
                    ) {
                        CompositionLocalProvider(LocalContext provides context) {
                            Text(stringResource(R.string.save_in_downloads))
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showSaveDialog = false
                            createDocumentLauncher.launch(TextFileSaver.generateDefaultFileName())
                            if (dontAskAgain) {
                                onSaveLocationModeChanged(SaveLocationMode.OtherFolder.key)
                            }
                        }
                    ) {
                        CompositionLocalProvider(LocalContext provides context) {
                            Text(stringResource(R.string.save_in_other_folder))
                        }
                    }
                }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp).pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
        OutlinedTextField(
            value = state.urlInput,
            onValueChange = onUrlChange,
            label = { Text(stringResource(R.string.url_label)) },
            modifier = Modifier.weight(1f),
            placeholder = { Text("https://chat.deepseek.com/share/...") },
            singleLine = true
        )
            LoadStatusIndicator(status = state.loadStatus)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { focusManager.clearFocus(); onLoadClick()},
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.btn_load))
            }

            Button(
                onClick = { onExtractClick(); onExtractClick()},
                enabled = state.isExtractEnabled,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.btn_extract))
            }
        }

        if (isChatExtractEnabled) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    focusManager.clearFocus()
                    onExtractChatClick()
                },
                enabled = state.isChatExtractAvailable,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_clear_deepseek_extract))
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
                onClick = { clipboard.setText(AnnotatedString(state.extractedText)); focusManager.clearFocus() },
                modifier = Modifier.weight(1f),
                enabled = state.canCopy
            ) {
                Text(stringResource(R.string.btn_copy))
            }
            Button(
                onClick = {
                    focusManager.clearFocus()
                    when (saveLocationMode) {
                        SaveLocationMode.Downloads -> {
                            showSaveDialog = false
                            TextFileSaver.saveToDownloads(context, state.extractedText)
                                .onSuccess { name ->
                                    Toast.makeText(
                                        context,
                                        savedDownloadsFormat.format(name),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .onFailure {
                                    Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                                }
                        }

                        SaveLocationMode.OtherFolder -> {
                            showSaveDialog = false
                            createDocumentLauncher.launch(TextFileSaver.generateDefaultFileName())
                        }

                        else -> showSaveDialog = true
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = state.canCopy
            ) {
                Text(stringResource(R.string.btn_save_txt))
            }
        }
    }
}
