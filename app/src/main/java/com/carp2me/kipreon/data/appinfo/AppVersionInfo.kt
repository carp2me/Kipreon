package com.carp2me.kipreon.data.appinfo

import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

data class AppVersionInfo(
    val versionName: String,
    val versionCode: Long
)

@Composable
fun rememberAppVersion(): AppVersionInfo {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    return remember(context, isPreview) {
        if (isPreview) {
            AppVersionInfo(versionName = "preview", versionCode = 1L)
        } else {
            context.getAppVersionInfo()
        }
    }
}

private fun Context.getAppVersionInfo(): AppVersionInfo {
    return runCatching {
        val packageInfo = packageManager.getPackageInfo(packageName, 0)
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toLong()
        }
        AppVersionInfo(
            versionName = packageInfo.versionName ?: "—",
            versionCode = code
        )
    }.getOrDefault(AppVersionInfo(versionName = "—", versionCode = 0L))
}