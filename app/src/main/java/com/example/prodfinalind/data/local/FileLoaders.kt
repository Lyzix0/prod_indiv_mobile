package com.example.prodfinalind.data.local

import android.content.Context
import android.net.Uri


fun readCsvFromUri(context: Context, uri: Uri): String? {
    val mimeType = context.contentResolver.getType(uri)
    val isCsv = mimeType != null && mimeType.contains("csv")

    if (!isCsv) {
        return null
    }

    return try {
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
