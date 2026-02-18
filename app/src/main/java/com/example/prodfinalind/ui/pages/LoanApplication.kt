package com.example.prodfinalind.ui.pages

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prodfinalind.data.SuggestionType
import com.example.prodfinalind.domain.LoanInput
import com.example.prodfinalind.domain.LoanFields.getFieldsByType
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
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // название страницы
            Text(
                text = currentPage?.title ?: "",
                style = LoanHubTypography.titleSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )


            currentPage?.inputs?.forEach { input ->
                InputRow(
                    loanField = input, value = formData[input.name] ?: "",
                    suggestion = suggestionsViewModel.suggestion,
                    onValueChange = {
                        newValue -> formData[input.name] = newValue
                        if (input.tipType != SuggestionType.NONE) {
                            suggestionsViewModel.loadSuggestions(newValue, input.tipType)
                        }},
                    onQueryChange = { query, type ->
                        suggestionsViewModel.loadSuggestions(query, type)
                    }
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

@Composable
fun InputRow(
    loanField: LoanInput, value: String,
    onValueChange: (String) -> Unit,
    onQueryChange: (String, SuggestionType) -> Unit,
    suggestion: String?,
) {
    val state = rememberTextFieldState(initialText = value)

    LaunchedEffect(state.text) {
        val newText = state.text.toString()
        onValueChange(newText)

        if (loanField.tipType != SuggestionType.NONE && newText.length > 2) {
            onQueryChange(newText, loanField.tipType)
        }
    }

    val isFilled = state.text.isNotEmpty()

    Column {
        HorizontalDivider(thickness = 1.dp, color = Color.LightGray)
        Row(modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                state = state,
                placeholder = { Text(text = loanField.name, style = LoanHubTypography.labelMedium) },
                modifier = Modifier.fillMaxWidth().weight(1f),
                textStyle = LoanHubTypography.bodyMedium,
                lineLimits = TextFieldLineLimits.SingleLine,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            DashedScanIcon(isFilled = isFilled)
        }

        // ПОКАЗЫВАЕМ ПОДСКАЗКУ, ЕСЛИ ОНА ЕСТЬ
        if (!suggestion.isNullOrBlank() && state.text.isNotEmpty() && suggestion != state.text.toString()) {
            TextButton(
                onClick = {
                    // При клике на подсказку — подставляем её в поле
                    // Здесь нужно быть аккуратным: state.edit { replace(...) }
                    // или просто обновить через LaunchedEffect
                },
                modifier = Modifier.padding(start = 16.dp)
            ) {
                Text(text = "Возможно: $suggestion", color = Color.Gray)
            }
        }
    }
}

@Composable
fun DashedScanIcon(isFilled: Boolean, modifier: Modifier = Modifier) {
    // ui сгенерирован нейронкой
    Box(
        modifier = modifier
            .size(44.dp)
            .background(
                color = if (isFilled) Color(0xFFE8F5E9) else Color.LightGray,
                shape = RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isFilled) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Заполнено",
                tint = Color(0xFF4CAF50),
                modifier = Modifier.size(24.dp)
            )
        } else {
            Canvas(modifier = Modifier.size(20.dp)) {
                val strokeWidth = 2.dp.toPx()
                val dashLength = 4.dp.toPx()
                val cornerValue = 4.dp.toPx()

                drawRoundRect(
                    color = Color.Black,
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(cornerValue, cornerValue),
                    style = Stroke(
                        width = strokeWidth,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(dashLength, dashLength),
                            phase = 0f
                        )
                    )
                )
            }
        }
    }
}