package com.example.prodfinalind.ui.pages.loans

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.prodfinalind.data.local.LoanFields.getFieldsByType
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.ui.theme.ApplicationNavigationButtons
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
            ApplicationNavigationButtons(onBack, onConfirm, "Отправить")
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(bottom = 90.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(text = "Проверьте данные", style = LoanHubTypography.titleLarge,
                modifier = Modifier.padding(bottom = 26.dp))

            ShowTableData(dataMap)
        }
    }
}