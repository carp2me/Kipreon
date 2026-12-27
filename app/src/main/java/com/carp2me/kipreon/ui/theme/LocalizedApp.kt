package com.carp2me.kipreon.ui.theme

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.content.res.Resources
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@SuppressLint("LocalContextConfigurationRead")
@Composable
fun LocalizedApp(
    languageTag: String,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val activityResultOwner = LocalActivityResultRegistryOwner.current
    val backPressedOwner = LocalOnBackPressedDispatcherOwner.current

    val localizedContext = remember(baseContext, languageTag) {
        if (languageTag.isEmpty()) {
            baseContext
        } else {
            val targetLocale = Locale.forLanguageTag(languageTag)
            val config = Configuration(baseContext.resources.configuration).apply {
                setLocale(targetLocale)
            }
            baseContext.createConfigurationContext(config)
        }
    }

    val providers = buildList {
        add(LocalContext provides localizedContext)
        activityResultOwner?.let { add(LocalActivityResultRegistryOwner provides it) }
        backPressedOwner?.let { add(LocalOnBackPressedDispatcherOwner provides it) }
    }.toTypedArray()

    CompositionLocalProvider(*providers) {
        content()
    }
}