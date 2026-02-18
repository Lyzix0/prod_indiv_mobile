package com.example.prodfinalind.ui.pages.loans

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.prodfinalind.domain.LoanFields.getFieldsByType
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.ui.theme.LoanHubTypography

// экран чтобы смотреть данные по кредитный заявке (и подтвердить лол)
@Composable
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun ShowLoanConfirm(
    loanType: LoanType, formData: Map<String, String>,
    onConfirm: () -> Unit, onBack: () -> Unit
) {
    val allFields = getFieldsByType(loanType).pages.flatMap { it.inputs }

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

            // таблица йоу
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .border(1.dp, Color.LightGray)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .background(Color.LightGray.copy(alpha = 0.2f)).padding(8.dp)
                ) {
                    Text(text = "Поле", modifier = Modifier.weight(1f),
                        style = LoanHubTypography.labelLarge, fontWeight = FontWeight.Bold)

                    Text(text = "Значение", modifier = Modifier.weight(1f),
                        style = LoanHubTypography.labelLarge, fontWeight = FontWeight.Bold)
                }

                HorizontalDivider(thickness = 2.dp, color = Color.Gray)

                allFields.forEach { field ->
                    val value = formData[field.name]?.ifBlank { "—" } ?: "—"

                    Row(modifier = Modifier.fillMaxWidth().padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = field.name, modifier = Modifier.weight(1f),
                            style = LoanHubTypography.bodySmall)

                        Box(modifier = Modifier.width(1.dp).height(20.dp)
                            .background(Color.LightGray))

                        Spacer(Modifier.width(8.dp))

                        Text(text = value, modifier = Modifier.weight(1f),
                            style = LoanHubTypography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary)
                    }
                    HorizontalDivider(thickness = 1.dp, color = Color.LightGray)
                }
            }
        }
    }
}