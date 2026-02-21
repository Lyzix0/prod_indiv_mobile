package com.example.prodfinalind.ui.pages.my_applications

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.prodfinalind.data.local.deleteFile
import com.example.prodfinalind.data.local.exportFileToUri
import com.example.prodfinalind.data.local.getFileNames
import com.example.prodfinalind.data.local.readCsvFromUri
import com.example.prodfinalind.data.local.saveFile
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.ui.theme.LoanHubTypography

@Composable
fun MyApplicationsPage(onOpen: (String) -> Unit) {
    val context = LocalContext.current

    val files = remember {
        mutableStateListOf<String>().apply {
            addAll(getFileNames(context))
        }
    }

    // храним имя файла, который пользователь хочет сохранить
    var pendingFileName by remember { mutableStateOf<String?>(null) }

    // файловый менеджер для сохранения заявки
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> uri?.let { destinationUri ->
            pendingFileName?.let { fileName ->
                exportFileToUri(context, fileName, destinationUri)
            }
        }
    }

    // открываем файловый менеджер (по кнопке выбора файла)
    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let { selectedUri ->
            val fileData = readCsvFromUri(context, selectedUri)
            saveFile(LoanType.CREDIT_CARD, fileData?: "", context)
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Text(text = "Мои заявки", style = LoanHubTypography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp))
        }

        item {
            Text(text = "Список документов", style = LoanHubTypography.titleSmall,
                modifier = Modifier.padding(bottom = 24.dp), color = Color.Gray)
        }

        if (files.isEmpty()) {
            item {
                Box(contentAlignment = Alignment.Center) {
                    Text("Список пуст", color = Color.Gray)
                }
            }
        } else {
            // items с указанием ключа для анимации
            items(items = files, key = { it }) { fileName ->
                ApplicationRow(
                    fileName = fileName, onOpen = onOpen,
                    onExport = {
                        pendingFileName = fileName
                        createDocumentLauncher.launch(fileName)
                    },
                    onDelete = {
                        deleteFile(fileName, context)
                        files.remove(fileName)
                    }, modifier = Modifier.animateItem()
                )
            }
        }
        item {
            Button(onClick = { openDocumentLauncher.launch("*/*") }) {
                Text("Выбрать файл")
            }
        }
    }
}