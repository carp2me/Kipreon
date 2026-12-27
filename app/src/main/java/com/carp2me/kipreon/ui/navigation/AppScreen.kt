package com.carp2me.kipreon.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.carp2me.kipreon.R

enum class AppScreen(
    @StringRes val titleRes: Int,
    val icon: ImageVector
) {
    Extractor(R.string.tab_extract, Icons.Default.Download),
    WebView(R.string.tab_browser, Icons.Default.Language),
    Settings(R.string.tab_settings, Icons.Default.Settings),
    About(R.string.tab_about, Icons.Default.Info)
}