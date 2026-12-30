package com.carp2me.kipreon.ui.extractor

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebSettingsCompat

@SuppressLint("SetJavaScriptEnabled", "RequiresFeature")
@Composable
fun ChatWebView(
    onWebViewReady: (WebView) -> Unit,
    onPageStarted: () -> Unit,
    onPageFinished: (String?) -> Unit,
    onCanGoBackChanged: (Boolean) -> Unit,
    onLoadError: (PageLoadStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnPageStarted by rememberUpdatedState(onPageStarted)
    val currentOnPageFinished by rememberUpdatedState(onPageFinished)
    val currentOnLoadError by rememberUpdatedState(onLoadError)
    val currentOnCanGoBackChanged by rememberUpdatedState(onCanGoBackChanged)

    AndroidView(
        modifier = modifier.fillMaxHeight().fillMaxWidth(),
        factory = { ctx ->
            WebView(ctx).apply {
                if(Build.MANUFACTURER.equals("Xiaomi", ignoreCase = true)) {
                    setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                }

                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )

                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.userAgentString = settings.userAgentString.replace("; wv", "")
                settings.useWideViewPort = true
                settings.loadWithOverviewMode = true
                settings.setSupportZoom(true)
                settings.builtInZoomControls = true
                settings.displayZoomControls = false

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    settings.forceDark = WebSettings.FORCE_DARK_AUTO
                }
                WebSettingsCompat.setForceDark(
                    settings,
                    WebSettingsCompat.FORCE_DARK_AUTO
                )
                setBackgroundColor(Color.TRANSPARENT)

                webViewClient = @SuppressLint("MissingOnRenderProcessGone")
                object : WebViewClient() {
                    private var hasError = false

                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        super.onPageStarted(view, url, favicon)
                        if (url == null || url == "about:blank") return
                        hasError = false
                        currentOnPageStarted()
                        currentOnCanGoBackChanged(view?.canGoBack() == true)
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?
                    ) {
                        super.onReceivedError(view, request, error)
                        if (request?.isForMainFrame == true) {
                            hasError = true
                            currentOnLoadError(PageLoadStatus.NetworkError)
                        }
                    }

                    override fun onReceivedHttpError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        errorResponse: WebResourceResponse?
                    ) {
                        super.onReceivedHttpError(view, request, errorResponse)
                        if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 200) >= 400) {
                            hasError = true
                            currentOnLoadError(PageLoadStatus.NetworkError)
                        }
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        if (url == null || url == "about:blank") return
                        if (!hasError && (view?.progress ?: 0) >= 100) {
                            currentOnPageFinished(url)
                        }
                        currentOnCanGoBackChanged(view?.canGoBack() == true)
                    }

                    override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                        super.doUpdateVisitedHistory(view, url, isReload)
                        onCanGoBackChanged(view?.canGoBack() == true)
                    }

                }

                onWebViewReady(this)
            }
        }
    )
}