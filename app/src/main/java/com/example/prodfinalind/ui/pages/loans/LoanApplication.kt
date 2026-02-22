package com.example.prodfinalind.ui.pages.loans

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prodfinalind.data.local.LoanFields.getFieldsByType
import com.example.prodfinalind.data.remote.TipsSuggestionType
import com.example.prodfinalind.domain.Currency
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.domain.LoanViewModel
import com.example.prodfinalind.ui.theme.ApplicationNavigationButtons
import com.example.prodfinalind.ui.theme.LoanHubTypography

@Composable
fun LoanApplication(
    loanType: LoanType, pageNumber: Int,
    onNextPage: () -> Unit, onBackPage: () -> Unit,
    viewModel: LoanViewModel = viewModel()
) {
    // подсказочки
    val suggestionsViewModel: LoanViewModel = viewModel()

    val allPages = getFieldsByType(loanType).pages
    val currentPage = allPages.getOrNull(pageNumber)
    val totalPages = allPages.size

    Column(modifier = Modifier.fillMaxSize()) {
        // прогресс по заполнению заявки
        StepProgressBar(currentStep = pageNumber, totalSteps = totalPages)

        Column(
            Modifier
                .padding(bottom = 50.dp)
                .verticalScroll(rememberScrollState())
                .weight(1f)
        ) {
            // заголовок кредита`
            Text(
                text = loanType.displayName, style = LoanHubTypography.titleLarge,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // название страницы
            Text(
                text = currentPage?.title ?: "",
                style = LoanHubTypography.titleSmall, color = Color.Gray,
                modifier = Modifier.padding(bottom = 22.dp)
            )



            currentPage?.inputs?.forEach { input ->
                val value = viewModel.formData[input.name] ?: ""
                val currency = viewModel.formCurrency[input.name] ?: Currency.USD

                InputRow(
                    loanField = input,
                    value = value,
                    onValueChange = { newValue ->
                        viewModel.formData[input.name] = newValue

                        if (input.tipType != TipsSuggestionType.NONE) {
                            viewModel.loadSuggestions(newValue, input.tipType, input.name)
                        }
                    },
                    suggestion = viewModel.suggestions[input.name],
                    isCurrency = input.isCurrency,
                    selectedCurrency = currency,
                    onCurrencyChange = { newCurrency ->
                        viewModel.formCurrency[input.name] = newCurrency
                    }
                )
            }


            Spacer(Modifier.height(20.dp))
        }

        ApplicationNavigationButtons(onBackPage, onNextPage, "Продолжить")
    }
}

@Composable
fun StepProgressBar(currentStep: Int, totalSteps: Int) {
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp, start = 2.dp, end = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (i in 0 until totalSteps) {
            val isActive = i == currentStep
            Box(modifier = Modifier.height(4.dp).weight(1f)
                    .background(
                        color = if (isActive) Color.Black else Color(0xFFE0E0E0),
                        shape = RoundedCornerShape(4.dp)
                    )
            )
        }
    }
}