package com.example.prodfinalind.ui.pages.my_applications

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.prodfinalind.data.local.getFileData
import com.example.prodfinalind.domain.calculateProbability
import com.example.prodfinalind.ui.theme.LoanHubTypography
import com.example.prodfinalind.ui.theme.ShowTableData

@Composable
fun ApplicationPage(
    fileName: String,
    onBack: () -> Boolean,
    onEdit: () -> Unit
) {
    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .clickable(onClick = { onBack() })
                .padding(bottom = 15.dp),

            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Назад", modifier = Modifier.padding(end = 8.dp)
                    .size(36.dp)
            )

            Text(
                text = "Назад", style = LoanHubTypography.titleMedium,
                modifier = Modifier.align(Alignment.CenterVertically) // Центрируем текст по вертикали
            )
        }

        val fileData = getFileData(fileName, LocalContext.current)
        if (fileData != null) {
            val dataMap = fileData.lines()
                .filter { it.contains(";") }
                .associate { line ->
                    val parts = line.split(";")
                    val key = parts[0]
                    val value = parts.getOrNull(1) ?: ""
                    key to value
                }

            val probability = calculateProbability(dataMap)

            ShowTableData(dataMap, probability)
        } else {
            Text("Ничего не найдено... увы")
        }

        Button(
            onClick = onEdit,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp).height(44.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors
                (
                containerColor = Color(149, 130, 203, 240),
                contentColor = Color.White
            ),

            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Edit, contentDescription = null,
                modifier = Modifier.size(26.dp).padding(end = 8.dp)
            )

            Text(text = "Редактировать", style = LoanHubTypography.bodyLarge)
        }
    }
}