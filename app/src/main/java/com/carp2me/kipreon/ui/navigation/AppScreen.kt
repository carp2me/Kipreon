package com.carp2me.kipreon.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppScreen(
    val title: String,
    val icon: ImageVector
) {
    Extractor("Загрузить", Icons.Default.Download),
    WebView("Браузер", Icons.Default.Language),
    Settings("Настройки", Icons.Default.Settings),
    About("О приложении", Icons.Default.Info)
}