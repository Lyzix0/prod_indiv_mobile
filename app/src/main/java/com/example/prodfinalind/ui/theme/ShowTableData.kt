package com.example.prodfinalind.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.prodfinalind.domain.ApprovalProbability
import com.example.prodfinalind.domain.enums.LoanType

// таблица, показывается в "моих заявках" и при предварительном просмотре
@Composable
fun ShowTableData(formData: Map<String, String>, probability: ApprovalProbability? = null) {
    Column(
        modifier = Modifier.fillMaxWidth().border(1.dp, Color.LightGray)
    ) {
        // Шапка
        Row(modifier = Modifier.fillMaxWidth().background(Color.LightGray.copy(alpha = 0.2f)).padding(8.dp)) {
            Text("Поле", Modifier.weight(0.8f), style = LoanHubTypography.labelLarge, fontWeight = FontWeight.Bold)
            Text("Значение", Modifier.weight(1f), style = LoanHubTypography.labelLarge, fontWeight = FontWeight.Bold)
        }
        HorizontalDivider(thickness = 2.dp, color = Color.Gray)

        // Основные поля
        formData.filter { it.key != "loanType" }.forEach { entry ->
            TableRow(label = entry.key, value = entry.value)
        }

        // Поле "Вероятность подтверждения" (если есть)
        if (formData["loanType"] != LoanType.CREDIT_CARD.name) { // кредитки не показываем
            probability?.let {
                TableRow(
                    label = "Вероятность подтверждения",
                    value = it.label,
                    valueColor = it.color,
                    isBoldValue = true
                )
            }
        }
    }
}

@Composable
fun TableRow(label: String, value: String,
             valueColor: Color = Color.Unspecified,
             isBoldValue: Boolean = false
) {
    Row(modifier = Modifier.fillMaxWidth().padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Modifier.weight(0.8f), style = LoanHubTypography.bodySmall)
        Box(Modifier.width(1.dp).height(20.dp).background(Color.LightGray))
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = LoanHubTypography.bodyMedium,
            color = if (valueColor == Color.Unspecified)
                MaterialTheme.colorScheme.primary else valueColor,
            fontWeight = if (isBoldValue) FontWeight.Bold else FontWeight.Normal
        )
    }
    HorizontalDivider(thickness = 1.dp, color = Color.LightGray)
}