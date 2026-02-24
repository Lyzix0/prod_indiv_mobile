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

// таблица, показывается в "моих заявках" и при предварительном просмотре
@Composable
fun ShowTableData(formData: Map<String, String>) {
    val sortedEntries = formData.entries
        .filter { it.key != "loanType" }
        .sortedBy { it.key }

    Column(
        modifier = Modifier.fillMaxWidth().border(1.dp, Color.LightGray)
    ) {
        // Шапка таблицы
        Row(modifier = Modifier.fillMaxWidth()
            .background(Color.LightGray.copy(alpha = 0.2f)).padding(8.dp)
        ) {
            Text(text = "Поле", modifier = Modifier.weight(0.8f),
                style = LoanHubTypography.labelLarge, fontWeight = FontWeight.Bold)

            Text(text = "Значение", modifier = Modifier.weight(1f),
                style = LoanHubTypography.labelLarge, fontWeight = FontWeight.Bold)
        }

        HorizontalDivider(thickness = 2.dp, color = Color.Gray)

        sortedEntries.forEach { entry ->
            val label = entry.key
            val value = entry.value

            Row(modifier = Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = label, modifier = Modifier.weight(0.8f),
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