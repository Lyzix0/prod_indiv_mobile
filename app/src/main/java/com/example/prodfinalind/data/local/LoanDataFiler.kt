package com.example.prodfinalind.data.local

import android.content.Context
import com.example.prodfinalind.domain.LoanApplicationFile
import com.example.prodfinalind.domain.enums.LoanType
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Функции для работы с файлами заявок по кредиту.
// Они загружаются файлами в кеш и недоступны другим приложениям (мне известна такая информация)
fun saveFile(application: LoanApplicationFile, context: Context, draft: Boolean = false) {
    // по дефолту файл загружается в кеш в csv формате
    val file = if (!draft) {
        File.createTempFile(application.loanType.name, ".csv", context.cacheDir)
    } else {
        // черновик по определенному типу кредита может быть только один
        val files = getFileNames(context, true)
        for (x in files) {
            if (x.startsWith("draft" + application.loanType.name)) {
                deleteFile(x, context)
            }
        }
        File.createTempFile("draft" + application.loanType.name, ".csv", context.cacheDir)
    }

    var fileData = "loanType;${application.loanType.name}\n"
    for (x in application.data) {
        fileData += "${x.key};${x.value}\n"
    }
    file.writeText(fileData)
}

fun getFileNames(context: Context, drafts: Boolean = false): List<String> {
    val cacheFiles = context.cacheDir.list() ?: return emptyList()

    val lst: MutableList<String> = mutableListOf()

    for (x in cacheFiles) {
        if (drafts && x.startsWith("draft")) {
            lst.add(x)
        } else if (!drafts && !x.startsWith("draft")) {
            lst.add(x)
        }
    }

    return lst
}
fun getFileData(filename: String, context: Context): String? {
    val file = File(context.cacheDir, filename)

    return if (file.exists()) {
        file.readText()
    } else {
        null
    }
}

fun getLoanTypeFromFileName(filename: String, context: Context): Pair<String, String>? {
    val file = File(context.cacheDir, filename)
    if (!file.exists()) return null

    return try {
        val firstLine = file.bufferedReader().use { it.readLine() }
        val loanTypeName = firstLine.split(";")[1]

        val loanTypeEnum = LoanType.valueOf(loanTypeName)
        Pair(loanTypeEnum.name, loanTypeEnum.displayName)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun getFileCreationDate(filename: String, context: Context): String {
    val file = File(context.cacheDir, filename)
    if (!file.exists()) return "--.--.---- --:--"

    val creationTime = Date(file.lastModified())
    val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    return sdf.format(creationTime)
}

fun deleteFile(filename: String, context: Context) {
    val file = File(context.cacheDir, filename)
    if (file.exists()) {
        file.delete()
    }
}