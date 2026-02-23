package com.example.prodfinalind.ui.pages.my_applications

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.prodfinalind.data.local.getFileData
import com.example.prodfinalind.ui.theme.ShowTableData

@Composable
fun ApplicationPage(fileName: String, onBack: () -> Boolean) {
    val fileData = getFileData(fileName, LocalContext.current)
    if (fileData != null) {
        ShowApplication(fileData, onBack)
    } else {
        Text("Ничего не найдено... увы")
    }
}

@Composable
fun ShowApplication(fileData: String, onBack: () -> Boolean) {
    Column(modifier = Modifier.verticalScroll(rememberScrollState())){

        // превращаем данные файла в хэш таблицу
        val dataMap = fileData.lines()
            .filter { it.contains(";") }
            .associate { line ->
                val parts = line.split(";")
                val key = parts[0]
                val value = parts.getOrNull(1) ?: ""
                key to value
            }

        ShowTableData(dataMap)
    }
}