package com.example.prodfinalind.ui.pages.my_applications

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.prodfinalind.data.local.getFileData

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
    Column(modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
    ){
        for (x in fileData.split("\n")) {
            Text(x)
        }
    }
}