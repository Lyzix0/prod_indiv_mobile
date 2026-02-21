package com.example.prodfinalind.data.local

import android.content.Context
import android.net.Uri
import java.io.File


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


// сохранить файл
fun exportFileToUri(context: Context, cacheFileName: String, destinationUri: Uri) {
    try {
        val cacheFile = File(context.cacheDir, cacheFileName)
        if (!cacheFile.exists()) return

        context.contentResolver.openOutputStream(destinationUri)?.use { outputStream ->
            cacheFile.inputStream().use { inputStream ->
                inputStream.copyTo(outputStream)
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}