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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.prodfinalind.data.local.deleteFile
import com.example.prodfinalind.data.local.exportCsvFile
import com.example.prodfinalind.data.local.exportJsonFile
import com.example.prodfinalind.data.local.getFileCreationDate
import com.example.prodfinalind.data.local.getFileNames
import com.example.prodfinalind.data.local.readFromUri
import com.example.prodfinalind.data.local.saveFile
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.domain.SortType
import com.example.prodfinalind.domain.loans
import com.example.prodfinalind.ui.theme.LoanHubTypography

@Composable
fun MyApplicationsPage(onOpen: (String) -> Unit) {
    val context = LocalContext.current

    val files = remember { mutableStateListOf<String>().apply { addAll(getFileNames(context)) } }

    // сортировка и фильтрация
    var searchQuery by remember { mutableStateOf("") }
    var currentSort by remember { mutableStateOf(SortType.NEWEST) }
    var selectedLoanTypeFilter by remember { mutableStateOf<LoanType?>(null) }

    var pendingFileName by remember { mutableStateOf<String?>(null) }
    val activeColor = Color(0xFF4527A0) // цвет активный в менюшке фильтра

    // лаунчер csv
    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> uri?.let { destinationUri ->
            pendingFileName?.let { fileName ->
                exportCsvFile(context, fileName, destinationUri)
            }
        }
    }

    // сортировка и фильтр
    val filteredAndSortedFiles = remember(files.toList(), searchQuery, currentSort, selectedLoanTypeFilter) {
        files.filter { fileName ->
            val matchesSearch = fileName.contains(searchQuery)
            val matchesType = selectedLoanTypeFilter == null || fileName.contains(selectedLoanTypeFilter!!.name)
            matchesSearch && matchesType
        }.let { list ->
            when (currentSort) {
                SortType.NEWEST -> list.sortedByDescending { getFileCreationDate(it, context) }
                SortType.OLDEST -> list.sortedBy { getFileCreationDate(it, context) }
            }
        }
    }

    // лаунчер JSON
    val createJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { destinationUri ->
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

    Column(modifier = Modifier.fillMaxSize().padding(bottom = 8.dp)) {
        Text(text = "Мои заявки", style = LoanHubTypography.titleLarge,
            modifier = Modifier.padding(bottom = 12.dp))

        // сортировка
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SortType.entries.forEach { type ->
                    FilterChip(
                        modifier = Modifier.weight(1f).padding(vertical = 12.dp),
                        selected = currentSort == type,
                        onClick = { currentSort = type },
                        label = { Text(type.displayName,
                            style = LoanHubTypography.labelMedium) },
                    )
                }
            }

            // открыто ли меню
            var filterMenuExpanded by remember { mutableStateOf(false) }

            Box {
                IconButton(onClick = { filterMenuExpanded = true }) {
                    Icon(imageVector = Icons.Default.Menu, contentDescription = "Фильтр",
                        tint = if (selectedLoanTypeFilter != null) Color(0xFF4527A0) else Color.Black)
                }

                DropdownMenu(expanded = filterMenuExpanded,
                    onDismissRequest = { filterMenuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Все типы",
                                color = if (selectedLoanTypeFilter == null) activeColor else Color.Black,
                                fontWeight = if (selectedLoanTypeFilter == null) FontWeight.Bold else null)
                        },
                        onClick = { selectedLoanTypeFilter = null; filterMenuExpanded = false }
                    )

                    HorizontalDivider()

                    loans.forEach { loanItem ->
                        val isSelected = selectedLoanTypeFilter == loanItem.type
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = loanItem.title,
                                        color = if (isSelected) activeColor else Color.Black,
                                        fontWeight = if (isSelected) FontWeight.Bold else null)
                                }
                            },
                            onClick = { selectedLoanTypeFilter = loanItem.type; filterMenuExpanded = false }
                        )
                    }
                }
            }
        }

        // список заявок
        Box(modifier = Modifier.weight(1f)) {
            if (filteredAndSortedFiles.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    val msg = if (files.isEmpty()) "Список пуст" else "Ничего не найдено"
                    Text(msg, color = Color.Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // фильтруем дадада
                    items(items = filteredAndSortedFiles, key = { it }) { fileName ->
                        ApplicationRow(
                            fileName = fileName, onOpen = onOpen,
                            onExport = { format ->
                                pendingFileName = fileName
                                val cleanName = fileName.replace(".csv", "").replace(".json", "")
                                if (format == "json") createJsonLauncher.launch(cleanName)
                                else createCsvLauncher.launch(cleanName)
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

        Button(onClick = { openDocumentLauncher.launch("*/*") },
            modifier = Modifier.height(40.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD9CFFD),
                contentColor = Color(73, 73, 73, 255)
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
        ) {
            Text("Импортировать файл")
        }
    }
}