package com.example.prodfinalind.ui.pages.loans

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.prodfinalind.data.local.LoanFields.getFieldsByType
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.ui.theme.LoanHubTypography
import com.example.prodfinalind.ui.theme.ShowTableData

// экран чтобы смотреть данные по кредитный заявке (и подтвердить)
@Composable
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun ShowLoanConfirm(
    loanType: LoanType, formData: Map<String, String>,
    onConfirm: () -> Unit, onBack: () -> Unit
) {
    val allFields = getFieldsByType(loanType).pages.flatMap { it.inputs }

    // преобразует данные в формат хеш таблицы
    val dataMap = allFields.associate { field -> field.name to (formData[field.name] ?: "—") }

    Scaffold(
        bottomBar = {
            Row(modifier = Modifier.fillMaxWidth().padding(end=26.dp, start=26.dp, bottom=10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(0.3f)) {
                    Text(text = "<-")
                }
                Button(
                    onClick = { onConfirm() }, modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Отправить")
                }
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(bottom = 90.dp)
        ) {
            Text(text = "Проверьте данные", style = LoanHubTypography.titleLarge,
                modifier = Modifier.padding(bottom = 26.dp))

            ShowTableData(dataMap)
        }
    }
}