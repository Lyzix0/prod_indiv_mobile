package com.example.prodfinalind.ui.pages.loans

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
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.domain.LoanViewModel
import com.example.prodfinalind.ui.theme.LoanHubTypography

@Composable
fun LoanApplication(
    loanType: LoanType, pageNumber: Int,
    onNextPage: () -> Unit, onBackPage: () -> Unit,
    formData: MutableMap<String, String>
) {
    // подсказочки
    val suggestionsViewModel: LoanViewModel = viewModel()

    val pages = getFieldsByType(loanType).pages
    val currentPage = pages.getOrNull(pageNumber)
    Column(modifier = Modifier.fillMaxSize()) {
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
                    loanField = input, value = formData[input.name] ?: "",
                    onValueChange = {
                        newValue -> formData[input.name] = newValue

                        if (input.tipType != TipsSuggestionType.NONE) {
                            suggestionsViewModel.loadSuggestions(newValue, input.tipType, input.name)
                        }},
                    suggestion = suggestionsViewModel.suggestions[input.name],
                )
            }

            Spacer(Modifier.height(20.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(end=26.dp, start=26.dp, bottom=10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // назад
            OutlinedButton(onClick = onBackPage, modifier = Modifier.weight(0.3f)) {
                Text(text = "<-")
            }

            // кнопка пролжения
            Button(
                onClick = { onNextPage() },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Продолжить")
            }
        }
    }
}