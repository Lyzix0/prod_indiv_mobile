package com.example.prodfinalind.data.local

import android.content.Context
import android.net.Uri
import com.example.prodfinalind.domain.LoanApplicationFile
import com.example.prodfinalind.domain.LoanType
import org.json.JSONObject
import java.io.File

// Функции для работы с сохранием в csv/json, экспортом и импортом файлов

fun readFromUri(context: Context, uri: Uri): LoanApplicationFile? {
    // прочитать данные из файла
    return try {
        context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
            val size = afd.length
            // проверка на размер файла (2 мб)
            if (size != -1L && size > 2 * 1024 * 1024) {
                return null
            }
        }

        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            inputStream.bufferedReader(Charsets.UTF_8).use { loanApplicationFileFromString(it.readText()) }
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

// преобразует данные из файла в LoanApplicationFile
private fun loanApplicationFileFromString(data: String): LoanApplicationFile? {
    try {
        val lines = data.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return null

        val loanTypeName = lines[0].split(";")[1].trim()
        val loanType = LoanType.valueOf(loanTypeName)

        val dataMap = mutableMapOf<String, String>()

        for (i in 1 until lines.size) {
            val parts = lines[i].split(";")
            val key = parts[0].trim()
            val value = parts[1].trim()
            dataMap[key] = value
        }

        return LoanApplicationFile(loanType = loanType, data = dataMap)
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
}


// сохранить файл
fun exportCsvFile(context: Context, cacheFileName: String, destinationUri: Uri) {
    try {
        val cacheFile = File(context.cacheDir, cacheFileName)
        if (!cacheFile.exists()) return

        context.contentResolver.openOutputStream(destinationUri)?.use { outputStream ->
            val content = cacheFile.readText(Charsets.UTF_8)

            outputStream.write(content.toByteArray(Charsets.UTF_8))
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

// сохранение файла в json

fun exportJsonFile(context: Context, cacheFileName: String, destinationUri: Uri) {
    try {
        val cacheFile = File(context.cacheDir, cacheFileName)
        if (!cacheFile.exists()) return

        val csvContent = cacheFile.readText()
        val loanApp = loanApplicationFileFromString(csvContent) ?: return

        val json = JSONObject().apply {
            put("loanType", loanApp.loanType.name)

            loanApp.data.forEach { (key, value) -> put(key, value) }
        }

        context.contentResolver.openOutputStream(destinationUri)?.use { outputStream ->
            outputStream.write(json.toString(4).toByteArray(Charsets.UTF_8))
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}