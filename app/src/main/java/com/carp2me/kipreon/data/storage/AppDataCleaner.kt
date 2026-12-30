package com.carp2me.kipreon.data.storage

import android.content.Context
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import java.io.File

object AppDataCleaner {

    fun clearWebViewAndCache(context: Context, webView: WebView?) {
        webView?.apply {
            stopLoading()
            clearCache(true)
            clearHistory()
            clearFormData()
            loadUrl("about:blank")
        }

        runCatching {
            WebStorage.getInstance().deleteAllData()
            CookieManager.getInstance().apply {
                removeAllCookies(null)
                flush()
            }
        }

        context.cacheDir?.let { deleteContents(it) }
        context.codeCacheDir?.let { deleteContents(it) }

        val webViewDir = File(context.applicationInfo.dataDir, "app_webview")
        if (webViewDir.exists()) {
            deleteContents(webViewDir)
        }
    }

    private fun deleteContents(dir: File) {
        dir.listFiles()?.forEach { file ->
            if (file.isDirectory) {
                deleteContents(file)
            }
            file.delete()
        }
    }
}