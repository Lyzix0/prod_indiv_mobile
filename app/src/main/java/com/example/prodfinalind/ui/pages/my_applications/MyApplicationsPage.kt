package com.example.prodfinalind.ui.pages.my_applications

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prodfinalind.R
import com.example.prodfinalind.data.local.deleteFile
import com.example.prodfinalind.data.local.getFileCreationDate
import com.example.prodfinalind.data.local.getFileNames
import com.example.prodfinalind.data.local.getLoanTypeFromFileName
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

    // открываем файловый менеджер
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let { selectedUri ->
            val fileData = readCsvFromUri(context, selectedUri)
            saveFile("APPLICATION", fileData?: "", context)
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
                Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Список пуст", color = Color.Gray)
                }
            }
        } else {
            // items с указанием ключа для анимации
            items(items = files, key = { it }) { fileName ->
                FileRow(
                    fileName = fileName, onOpen = onOpen,
                    onDelete = {
                        deleteFile(fileName, context)
                        files.remove(fileName)
                    }, modifier = Modifier.animateItem()
                )
            }
        }
        item {
            Button(onClick = { filePickerLauncher.launch("*/*") }) {
                Text("Выбрать файл")
            }
        }
    }
}

@Composable
fun FileRow(
    fileName: String, onOpen: (String) -> Unit,
    onDelete: () -> Unit, modifier: Modifier = Modifier
) {
    val fileNameText = getLoanTypeFromFileName(fileName)
    val icon = when (fileNameText?.first) {
        LoanType.CONSUMER.name -> R.drawable.ic_shopping_cart
        LoanType.MORTGAGE.name -> R.drawable.ic_home_image
        LoanType.CAR_LOAN.name -> R.drawable.ic_car_image
        LoanType.CREDIT_CARD.name -> R.drawable.ic_credit_card

        else -> {R.drawable.ic_shopping_cart}
    }
    val creationDate = getFileCreationDate(fileName, LocalContext.current)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .clickable { onOpen(fileName) }
    ) {
        Row(modifier = Modifier.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier
                .size(56.dp).clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFE3F2FD)), contentAlignment = Alignment.Center
            ) {
                Icon(painter = painterResource(id = icon),
                    contentDescription = null, tint = Color(0xFF1976D2),
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = fileNameText?.second ?: "Заявка", fontSize = 17.sp,
                    style = LoanHubTypography.bodyMedium, color = Color(0xFF212121),
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Text(text = creationDate, style = LoanHubTypography.bodySmall, color = Color.Gray)
            }

            IconButton(onClick = onDelete){
                Icon(imageVector = Icons.Default.Delete,
                    tint = Color(0xFFE57373), contentDescription = "",)
            }
        }

        // разделитель чтобы уютненько было
        HorizontalDivider(thickness = 1.dp, color = Color(0xFFDADADA),
            modifier = Modifier.padding(start = 72.dp)
        )
    }
}