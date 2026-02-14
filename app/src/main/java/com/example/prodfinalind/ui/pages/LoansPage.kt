package com.example.prodfinalind.ui.pages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.prodfinalind.ui.theme.LoanHubTypography
import com.example.prodfinalind.domain.LoanItem
import com.example.prodfinalind.domain.LoanType


val loans = listOf(
    LoanItem("Потребительский кредит", LoanType.CONSUMER),
    LoanItem("Ипотека", LoanType.MORTGAGE),
    LoanItem("Автокредит", LoanType.CAR_LOAN),
    LoanItem("Кредитная карта", LoanType.CREDIT_CARD)
)

@Composable
fun LoansPage(onOpen: (LoanType) -> Unit) {
    Box(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Column {
            Text("Кредиты", style = LoanHubTypography.titleLarge,
                modifier = Modifier.padding(bottom = 24.dp))

            Text("Выберите кредит", style = LoanHubTypography.titleSmall,
                modifier = Modifier.padding(bottom = 16.dp))

            Column {
                for (x in loans) {
                    LoanRow(x, onOpen)
                }
            }
        }
    }
}

@Composable
fun LoanRow(loan: LoanItem, onOpen: (LoanType) -> Unit) {
    // строчка с названием кредита
    Column {
        HorizontalDivider(thickness = 1.dp, color = Color.LightGray,
            modifier = Modifier.padding(horizontal = 16.dp))

        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp, horizontal = 16.dp)
            .clickable { onOpen(loan.type) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = loan.title, style = LoanHubTypography.bodyMedium,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "Подробнее", style = LoanHubTypography.labelMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}