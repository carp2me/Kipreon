package com.carp2me.kipreon.ui.settings

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.carp2me.kipreon.R

enum class AppLanguage(val tag: String) {
    System(""),
    English("en"),
    Russian("ru"),
    French("fr");

    fun getDisplayName(context: Context): String = when (this) {
        System -> context.getString(R.string.lang_system)
        English -> "English"
        Russian -> "Русский"
        French -> "Français"
    }

    companion object {
        fun getCurrent(): AppLanguage {
            val currentTag = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            return entries.find { it.tag == currentTag } ?: System
        }

        fun apply(language: AppLanguage) {
            val localeList = if (language == System) {
                LocaleListCompat.getEmptyLocaleList()
            } else {
                LocaleListCompat.forLanguageTags(language.tag)
            }
            AppCompatDelegate.setApplicationLocales(localeList)
        }
    }
}