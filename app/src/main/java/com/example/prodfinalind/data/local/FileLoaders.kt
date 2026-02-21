package com.example.prodfinalind.data.local

import android.content.Context
import android.net.Uri
import com.example.prodfinalind.domain.LoanApplicationFile
import com.example.prodfinalind.domain.LoanType
import java.io.File


// прочитать данные из файла
fun readFromUri(context: Context, uri: Uri): LoanApplicationFile? {
    return try {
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
fun exportFileToUri(context: Context, cacheFileName: String, destinationUri: Uri) {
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