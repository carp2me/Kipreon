package com.carp2me.kipreon

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RestrictTo
import androidx.compose.foundation.ScrollState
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebSettingsCompat
import com.carp2me.kipreon.ui.theme.KipreonTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KipreonTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    Greeting(
//                        name = "Android",
//                        modifier = Modifier.padding(innerPadding)
//                    )

                    WebViewTestScreen(paddingm = innerPadding)
                }
            }
        }
    }
}

//@Composable
//fun Greeting(name: String, modifier: Modifier = Modifier) {
//    Text("Hello, $name")
//}
//
//@Preview(showBackground = true)
//@Composable
//fun GreetingPreview() {
//    KipreonTheme {
//        Greeting("Android")
//    }
//}

@SuppressLint("SetJavaScriptEnabled", "RequiresFeature")
@Composable
fun WebViewTestScreen(paddingm: PaddingValues){
    var urlInputMe by remember { mutableStateOf("https://example.com") }
    var extractedTextMe by remember { mutableStateOf("Text will be here...") }
    var webViewInstanceMe by remember { mutableStateOf<WebView?>(null) }
    var isLoadButtonEnabled by remember { mutableStateOf(false) }
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(paddingm)
        .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kipreon",
                style = MaterialTheme.typography.titleMedium
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = { uriHandler.openUri("https://github.com/carp2me/Kipreon") },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "GitHub",
                        textDecoration = TextDecoration.Underline
                    )
                }

                TextButton(
                    onClick = { uriHandler.openUri("https://t.me/carp2me_channel") },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Telegram",
                        textDecoration = TextDecoration.Underline
                    )
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {

            OutlinedTextField(
                value = urlInputMe,
                onValueChange = { newText -> urlInputMe = newText },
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
                        webViewInstanceMe?.loadUrl(urlInputMe)
                        isLoadButtonEnabled = true
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Загрузить")
                }
                Button(
                    onClick = {
//                    isLoadButtonEnabled = false
                        webViewInstanceMe?.evaluateJavascript("document.body.innerText") { result ->
                            extractedTextMe = result
                                ?.removeSurrounding("\"")
                                ?.replace("\\n", "\n")
                                ?: "Пусто"
                        }
                    },
                    enabled = isLoadButtonEnabled,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Вытащить текст")
                }
            }

            Spacer(Modifier.height(8.dp))

            Surface(
                modifier = Modifier.fillMaxWidth().heightIn(min = 200.dp, max = 500.dp),
                tonalElevation = 2.dp
            ) {
                Text(
                    text = extractedTextMe, modifier = Modifier.padding(8.dp).verticalScroll(
                        rememberScrollState()
                    )
                )
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    clipboard.setText(
                        androidx.compose.ui.text.AnnotatedString(
                            extractedTextMe
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = extractedTextMe.isNotBlank() && extractedTextMe != "Text will be here..."
            ) {
                Text("Копировать текст")
            }

            Spacer(Modifier.height(12.dp))
        }

        AndroidView(
            modifier = Modifier.fillMaxWidth().height(450.dp),
            factory = {ctx ->
                WebView(ctx).apply {
                    setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null)

                    layoutParams = android.view.ViewGroup.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT
                    )


                    this.settings.javaScriptEnabled = true
                    this.settings.domStorageEnabled = true
                    this.settings.userAgentString = settings.userAgentString.replace("; wv", "")

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        settings.forceDark = WebSettings.FORCE_DARK_AUTO
                    }
                    WebSettingsCompat.setForceDark(
                        settings,
                        WebSettingsCompat.FORCE_DARK_AUTO
                    )
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)

                    this.webViewClient = WebViewClient()

                    webViewInstanceMe = this
                }
            }
        )
    }
}