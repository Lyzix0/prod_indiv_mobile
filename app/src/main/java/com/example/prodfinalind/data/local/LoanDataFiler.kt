package com.example.prodfinalind.data.local

import android.content.Context
import com.example.prodfinalind.domain.LoanType
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Класс для работы с файлами заявок по кредиту.
// Они загружаются файлами в кеш и недоступны другим приложениям (мне известна такая информация)
fun saveFile(filename: String, data: String, context: Context) {
    val file = File.createTempFile(filename, null, context.cacheDir)

    file.writeText(data)
}

fun getFileNames(context: Context): List<String> {
    val cacheFiles = context.cacheDir.list()
    return cacheFiles?.toList() ?: emptyList()
}

fun getFileData(filename: String, context: Context): String? {
    val file = File(context.cacheDir, filename)

    return if (file.exists()) {
        file.readText()
    } else {
        null
    }
}

fun getLoanTypeFromFileName(filename: String): Pair<String, String>? {
    // возвращает название на английском (название enum) и на русском
    for (x in LoanType.entries) {
        if (filename.startsWith(x.name)) {
            return Pair(x.name, x.displayName)
        }
    }
    return null
}

fun getFileCreationDate(filename: String, context: Context): String {
    // по названию ищет файл и возращает дату
    val file = File(context.cacheDir, filename)
    val creationTime = Date(file.lastModified())

    val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    return sdf.format(creationTime)
}

fun deleteFile(filename: String, context: Context) {
    val file = File(context.cacheDir, filename)
    if (file.exists()) {
        file.delete()
    }
}