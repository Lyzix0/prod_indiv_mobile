package com.example.prodfinalind.ui.pages.loans

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prodfinalind.data.local.LoanFields.getFieldsByType
import com.example.prodfinalind.data.remote.TipsSuggestionType
import com.example.prodfinalind.domain.LoanInput
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.domain.LoanViewModel
import com.example.prodfinalind.domain.Validator
import com.example.prodfinalind.ui.theme.LoanHubTypography
import kotlinx.coroutines.delay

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

@Composable
fun InputRow(
    loanField: LoanInput, value: String,
    onValueChange: (String) -> Unit,
    suggestion: String?,
) {
    val state = rememberTextFieldState(initialText = value) // текст
    var isFocused by remember { mutableStateOf(false) } // фокусировка над input

    // валидаторы проверка всех
    var isValid by remember { mutableStateOf(false) }

    // ошибки валидации текстом
    var failedValidator by remember { mutableStateOf<Validator?>(null) }

    LaunchedEffect(state.text) {
        val textString = state.text.toString()

        onValueChange(textString)

        if (textString.isEmpty()) {
            isValid = false
            failedValidator = null
            return@LaunchedEffect
        }

        delay(600) // задержка после ввода перед валидацией

        var currentFailed: Validator? = null
        for (validator in loanField.validation) {
            val isOk = validator.validate(textString)
            if (!isOk) {
                currentFailed = validator
                break
            }
        }

        failedValidator = currentFailed
        isValid = currentFailed == null
    }

    LaunchedEffect(state.text) {
        onValueChange(state.text.toString())
    }

    Column {
        HorizontalDivider(thickness = 1.dp, color = Color.LightGray)

        Row(modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                state = state,
                placeholder = { Text(text = loanField.name, style = LoanHubTypography.labelMedium)},
                modifier = Modifier.fillMaxWidth().weight(1f)
                    .onFocusChanged { isFocused = it.isFocused },
                textStyle = LoanHubTypography.bodyMedium,
                lineLimits = TextFieldLineLimits.SingleLine,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            // Теперь передаем isValid вместо простого isFilled
            DashedScanIcon(isValid = isValid)
        }

        // показываем ошибку валидации если она есть
        if (state.text.isNotEmpty() && failedValidator != null) {
            Text(
                text = failedValidator!!.showUserMessage(state.text.toString()),
                color = Color.Red,
                style = LoanHubTypography.labelSmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 8.dp)
            )
        }

        // ПОКАЗЫВАЕМ ПОДСКАЗКУ, ЕСЛИ ОНА ЕСТЬ и фокус сохранен
        if (isFocused && !suggestion.isNullOrBlank()) {
            // подсказка отображается сверху над вводом
            Popup(alignment = Alignment.BottomStart,
                offset = IntOffset(x = -10, y = -120), // смещение
                properties = PopupProperties(focusable = false)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp), color = Color.White,
                    tonalElevation = 8.dp, shadowElevation = 4.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                        .clickable {
                            state.edit { // при клике меняем текст
                                replace(0, length, suggestion)
                            }
                        }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = suggestion, style = LoanHubTypography.labelSmall,
                            color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun DashedScanIcon(isValid: Boolean, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(44.dp)
            .background(color = if (isValid) Color(0xFFE8F5E9) else Color(0xFFF5F5F5),
                shape = RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (isValid) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Валидация пройдена",
                tint = Color(0xFF4CAF50),
                modifier = Modifier.size(24.dp)
            )
        } else {
            Canvas(modifier = Modifier.size(20.dp)) {
                val strokeWidth = 2.dp.toPx()
                val dashLength = 4.dp.toPx()
                val cornerValue = 4.dp.toPx()

                drawRoundRect(
                    color = Color.Gray, size = Size(size.width, size.height),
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