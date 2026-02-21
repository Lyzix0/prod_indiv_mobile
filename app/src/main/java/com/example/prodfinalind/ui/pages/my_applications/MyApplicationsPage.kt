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
import com.example.prodfinalind.data.local.exportCsvFile
import com.example.prodfinalind.data.local.exportJsonFile
import com.example.prodfinalind.data.local.getFileNames
import com.example.prodfinalind.data.local.readFromUri
import com.example.prodfinalind.data.local.saveFile
import com.example.prodfinalind.ui.theme.LoanHubTypography

@Composable
fun MyApplicationsPage(onOpen: (String) -> Unit) {
    val context = LocalContext.current

    val files = remember {
        mutableStateListOf<String>().apply {
            addAll(getFileNames(context))
        }
    }

    var pendingFileName by remember { mutableStateOf<String?>(null) }

    // лаунчер csv
    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let { destinationUri ->
            pendingFileName?.let { fileName ->
                exportCsvFile(context, fileName, destinationUri)
            }
        }
    }

    // лаунчер JSON
    val createJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { destinationUri ->
            pendingFileName?.let { fileName ->
                exportJsonFile(context, fileName, destinationUri)
            }
        }
    }
    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let { selectedUri ->
            val fileData = readFromUri(context, selectedUri)
            if (fileData != null) {
                saveFile(fileData, context)

                files.clear()
                files.addAll(getFileNames(context))
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(text = "Мои заявки", style = LoanHubTypography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp))

        Text(text = "Список документов", style = LoanHubTypography.titleSmall,
            modifier = Modifier.padding(bottom = 24.dp), color = Color.Gray)

        Box(modifier = Modifier.weight(1f)) {
            if (files.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Список пуст", color = Color.Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(items = files, key = { it }) { fileName ->
                        ApplicationRow(
                            fileName = fileName,
                            onOpen = onOpen,
                            onExport = { format ->
                                pendingFileName = fileName

                                if (format == "json") {
                                    createJsonLauncher.launch(fileName.replace(".csv", ""))
                                } else {
                                    createCsvLauncher.launch(fileName.replace(".csv", ""))
                                }
                            },
                            onDelete = {
                                deleteFile(fileName, context)
                                files.remove(fileName)
                            },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }

        Button(
            onClick = { openDocumentLauncher.launch("*/*") },
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
        ) {
            Text("Импортировать файл")
        }
    }
}