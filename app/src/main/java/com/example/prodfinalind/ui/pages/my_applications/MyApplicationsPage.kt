package com.example.prodfinalind.ui.pages.my_applications

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.prodfinalind.data.local.*
import com.example.prodfinalind.domain.enums.LoanType
import com.example.prodfinalind.domain.enums.SortType
import com.example.prodfinalind.domain.loans
import com.example.prodfinalind.ui.theme.LoanHubTypography

@Composable
fun MyApplicationsPage(
    onOpenFile: (String) -> Unit,
    onOpenDraft: (String) -> Unit
) {
    val context = LocalContext.current

    // Списки файлов из кеша
    val files = remember { mutableStateListOf<String>().apply { addAll(getFileNames(context)) } }
    val drafts = remember { mutableStateListOf<String>().apply { addAll(getFileNames(context, true)) } }

    // Состояния фильтрации и сортировки
    var searchQuery by remember { mutableStateOf("") }
    var currentSort by remember { mutableStateOf(SortType.NEWEST) }
    var selectedLoanTypeFilter by remember { mutableStateOf<LoanType?>(null) }

    var pendingFileName by remember { mutableStateOf<String?>(null) }
    val activeColor = Color(0xFF4527A0)

    // --- ЛОГИКА ФИЛЬТРАЦИИ И СОРТИРОВКИ ---
    val (filteredDrafts, filteredFiles) = remember(
        files.toList(),
        drafts.toList(),
        searchQuery,
        currentSort,
        selectedLoanTypeFilter
    ) {
        fun processList(list: List<String>): List<String> {
            return list.filter { fileName ->
                val matchesSearch = fileName.contains(searchQuery, ignoreCase = true)
                // Проверяем, содержит ли имя файла имя типа кредита (например, PERSONAL или AUTO)
                val matchesType = selectedLoanTypeFilter == null || fileName.contains(selectedLoanTypeFilter!!.name)
                matchesSearch && matchesType
            }.let { filteredList ->
                when (currentSort) {
                    SortType.NEWEST -> filteredList.sortedByDescending { getFileCreationDate(it, context) }
                    SortType.OLDEST -> filteredList.sortedBy { getFileCreationDate(it, context) }
                }
            }
        }

        processList(drafts) to processList(files)
    }

    // --- ЛАУНЧЕРЫ ДЛЯ ЭКСПОРТА И ИМПОРТА ---
    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let { destinationUri ->
            pendingFileName?.let { fileName -> exportCsvFile(context, fileName, destinationUri) }
        }
    }

    val createJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { destinationUri ->
            pendingFileName?.let { fileName -> exportJsonFile(context, fileName, destinationUri) }
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            val fileData = readFromUri(context, selectedUri)
            if (fileData != null) {
                saveFile(fileData, context)
                files.clear()
                files.addAll(getFileNames(context))
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Мои заявки",
            style = LoanHubTypography.titleLarge,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SortType.entries.forEach { type ->
                    FilterChip(
                        selected = currentSort == type,
                        onClick = { currentSort = type },
                        label = { Text(type.displayName, style = LoanHubTypography.labelMedium) },
                    )
                }
            }

            var filterMenuExpanded by remember { mutableStateOf(false) }

            Box {
                IconButton(onClick = { filterMenuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Фильтр",
                        tint = if (selectedLoanTypeFilter != null) activeColor else Color.Black
                    )
                }

                DropdownMenu(
                    expanded = filterMenuExpanded,
                    onDismissRequest = { filterMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Все типы",
                                color = if (selectedLoanTypeFilter == null) activeColor else Color.Black,
                                fontWeight = if (selectedLoanTypeFilter == null) FontWeight.Bold else null
                            )
                        },
                        onClick = { selectedLoanTypeFilter = null; filterMenuExpanded = false }
                    )

                    HorizontalDivider()

                    loans.forEach { loanItem ->
                        val isSelected = selectedLoanTypeFilter == loanItem.type
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = loanItem.title,
                                    color = if (isSelected) activeColor else Color.Black,
                                    fontWeight = if (isSelected) FontWeight.Bold else null
                                )
                            },
                            onClick = { selectedLoanTypeFilter = loanItem.type; filterMenuExpanded = false }
                        )
                    }
                }
            }
        }

        // Список элементов
        Box(modifier = Modifier.weight(1f).padding(bottom = 10.dp)) {
            if (filteredFiles.isEmpty() && filteredDrafts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    val msg = if (files.isEmpty() && drafts.isEmpty()) "Список пуст" else "Ничего не найдено"
                    Text(msg, color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // черновички
                    items(items = filteredDrafts, key = { "draft_$it" }) { fileName ->
                        DraftRow(
                            fileName = fileName,
                            onOpen = onOpenDraft,
                            modifier = Modifier.animateItem(),
                            onDelete = {
                                deleteFile(fileName, context)
                                drafts.remove(fileName)
                            }
                        )
                    }

                    // заявки
                    items(items = filteredFiles, key = { "file_$it" }) { fileName ->
                        ApplicationRow(
                            fileName = fileName,
                            onOpen = onOpenFile,
                            modifier = Modifier.animateItem(),
                            onDelete = {
                                deleteFile(fileName, context)
                                files.remove(fileName)
                            },
                            onExport = { format ->
                                pendingFileName = fileName
                                val cleanName = fileName.substringBeforeLast(".")
                                if (format == "json") createJsonLauncher.launch(cleanName)
                                else createCsvLauncher.launch(cleanName)
                            }
                        )
                    }
                }
            }
        }

        Button(
            onClick = { openDocumentLauncher.launch("*/*") },
            modifier = Modifier.fillMaxWidth().height(48.dp).padding(vertical=5.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD9CFFD),
                contentColor = Color(0xFF494949)
            ),
        ) {
            Text("Импортировать файл")
        }
    }
}