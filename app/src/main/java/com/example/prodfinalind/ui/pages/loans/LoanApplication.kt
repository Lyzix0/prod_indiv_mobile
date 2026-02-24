package com.example.prodfinalind.ui.pages.loans

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prodfinalind.data.local.LoanFields.getFieldsByType
import com.example.prodfinalind.domain.enums.TipsSuggestionType
import com.example.prodfinalind.domain.enums.Currency
import com.example.prodfinalind.domain.LoanViewModel
import com.example.prodfinalind.domain.enums.LoanType
import com.example.prodfinalind.ui.theme.ApplicationNavigationButtons
import com.example.prodfinalind.ui.theme.LoanHubTypography

@Composable
fun LoanApplication(
    loanType: LoanType, pageNumber: Int,
    onNextPage: () -> Unit, onBackPage: () -> Unit,
    viewModel: LoanViewModel = viewModel(),
    color: Color = Color.Black
) {
    val allPages = getFieldsByType(loanType).pages
    val currentPage = allPages.getOrNull(pageNumber)
    val totalPages = allPages.size

    var validationStatus by remember { mutableStateOf(mapOf<String, Boolean>()) }

    // прошли ли все валидаторы на странице
    val isPageValid = currentPage?.inputs?.all{
        input -> validationStatus[input.name] == true } ?: false

    Column(modifier = Modifier.fillMaxSize()) {
        // прогресс по заполнению заявки
        StepProgressBar(currentStep = pageNumber, totalSteps = totalPages, color)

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
                InputRow(
                    loanField = input,
                    value = viewModel.formData[input.name] ?: "",
                    onValueChange = { newValue ->
                        viewModel.formData[input.name] = newValue

                        if (input.isCurrency) {
                            viewModel.convertAndSaveToRub(input.name)
                        }

                        if (input.tipType != TipsSuggestionType.NONE) {
                            viewModel.loadSuggestions(newValue, input.tipType, input.name)
                        }
                        // Если текст изменился, сбрасываем валидацию до тех пор,
                        // пока LaunchedEffect в InputRow не отработает заново
                        if (validationStatus[input.name] == true) {
                            validationStatus = validationStatus + (input.name to false)
                        }
                    },
                    onValidationChanged = { isValid ->
                        validationStatus = validationStatus + (input.name to isValid)
                    },
                    suggestion = viewModel.suggestions[input.name],
                    isCurrency = input.isCurrency,
                    selectedCurrency = viewModel.formCurrency[input.name] ?: Currency.RUB,
                    onCurrencyChange = { newCurrency ->
                        if (input.isCurrency) {
                            viewModel.formCurrency[input.name] = newCurrency
                            viewModel.convertAndSaveToRub(input.name)
                        }
                    }
                )
            }


            Spacer(Modifier.height(20.dp))
        }

        ApplicationNavigationButtons(
            onBackPage = onBackPage,
            onNextPage = onNextPage,
            buttonName = "Продолжить",
            isNextEnabled = isPageValid,
            color = color
        )
    }
}

@Composable
fun StepProgressBar(currentStep: Int, totalSteps: Int, color: Color) {
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp, start = 2.dp, end = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (i in 0 until totalSteps) {
            val isActive = i == currentStep
            Box(modifier = Modifier.height(4.dp).weight(1f)
                    .background(
                        color = if (isActive) color else Color(0xFFE0E0E0),
                        shape = RoundedCornerShape(4.dp)
                    )
            )
        }
    }
}