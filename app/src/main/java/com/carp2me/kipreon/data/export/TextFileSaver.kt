package com.carp2me.kipreon.data.export

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.carp2me.kipreon.R
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TextFileSaver {

    fun generateDefaultFileName(): String {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        return "kipreon_chat_$timestamp.txt"
    }

    fun saveToDownloads(context: Context, text: String, fileName: String = generateDefaultFileName()): Result<String> {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error(context.getString(R.string.toast_failed_create_file))

                resolver.openOutputStream(uri)?.use { stream ->
                    stream.write(text.toByteArray(Charsets.UTF_8))
                } ?: error(context.getString(R.string.toast_failed_open_stream))
            } else {
                @Suppress("DEPRECATION")
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!dir.exists()) dir.mkdirs()
                File(dir, fileName).writeText(text, Charsets.UTF_8)
            }
            fileName
        }
    }

    fun saveToUri(context: Context, uri: Uri, text: String): Result<Unit> {
        return runCatching {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(text.toByteArray(Charsets.UTF_8))
            } ?: error(context.getString(R.string.toast_failed_open_seected_file))
        }
    }
}