package com.example.prodfinalind.data.local

import android.content.Context
import java.io.File

class LoanDataFile {
    fun saveFile(filename: String, data: String, context: Context) {
        val file = File.createTempFile(filename, null, context.cacheDir)

        file.writeText(data)
    }

    fun getFileNames(context: Context): String? {
        val cacheFiles = context.cacheDir.list()
        return cacheFiles?.joinToString()
    }
}