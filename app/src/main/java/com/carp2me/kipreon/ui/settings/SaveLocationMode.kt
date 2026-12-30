package com.carp2me.kipreon.ui.settings

import android.content.Context
import com.carp2me.kipreon.R

enum class SaveLocationMode(val key: String) {
    AskEveryTime("ask"),
    Downloads("downloads"),
    OtherFolder("other");

    fun getDisplayName(context: Context): String = when (this) {
        AskEveryTime -> context.getString(R.string.ask_every_time)
        Downloads -> context.getString(R.string.downloads_preffered)
        OtherFolder -> context.getString(R.string.other_preffered)
    }

    companion object {
        fun fromKey(key: String?): SaveLocationMode =
            entries.find { it.key == key } ?: AskEveryTime
    }
}