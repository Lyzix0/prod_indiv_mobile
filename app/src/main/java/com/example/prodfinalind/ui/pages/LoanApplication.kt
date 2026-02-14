package com.example.prodfinalind.ui.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.ui.theme.LoanHubTypography

data class LoanApplicationInput(
    val name: String
)

val loanFields = listOf(
    LoanApplicationInput("ФИО"), LoanApplicationInput("Серия и номер паспорта"),
    LoanApplicationInput("Кем выдан"), LoanApplicationInput("Дата выдачи"),
    LoanApplicationInput("Код подразделения"), LoanApplicationInput("ИНН"),
    LoanApplicationInput("Адрес постоянной регистрации"), LoanApplicationInput("СНИЛС"),
    LoanApplicationInput("Email"), LoanApplicationInput("Номер мобильного телефона"),
    LoanApplicationInput("Название организации"), LoanApplicationInput("ИНН работодателя"),
    LoanApplicationInput("Ежемесячный доход"), LoanApplicationInput("Желаемая сумма кредита"),
    LoanApplicationInput("Срок")
)

@Composable
fun LoanApplication(loanType: LoanType) {
    Column {
        Text(text = loanType.name, style=LoanHubTypography.titleLarge,
            modifier = Modifier.padding(bottom=10.dp))

        for (x in loanFields) {
            InputRow(x)
        }
    }
}

@Composable
fun InputRow(loanField: LoanApplicationInput) {
    Column {
        HorizontalDivider(thickness = 1.dp, color = Color.LightGray,
            modifier = Modifier.padding(horizontal = 8.dp))

        Row(modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextField(
                state = rememberTextFieldState(initialText = ""),
                placeholder = {
                    Text(text = loanField.name, style = LoanHubTypography.labelSmall)
                },
                modifier = Modifier.fillMaxWidth().weight(1f),
                textStyle = LoanHubTypography.bodySmall,
                lineLimits = TextFieldLineLimits.SingleLine,

                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                )
            )
        }
    }
}