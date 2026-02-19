package com.example.prodfinalind.data.local

import android.content.Context
import java.io.File

class LoanDataFiler {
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
}