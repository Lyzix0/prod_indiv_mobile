package com.example.prodfinalind.ui.pages.loans

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.prodfinalind.domain.enums.Currency
import com.example.prodfinalind.domain.LoanInput
import com.example.prodfinalind.domain.Validator
import com.example.prodfinalind.ui.theme.LoanHubTypography
import kotlinx.coroutines.delay

@Composable
fun InputRow(
    loanField: LoanInput, value: String,
    onValueChange: (String) -> Unit,
    suggestion: String?,
    isCurrency: Boolean = false,
    selectedCurrency: Currency,
    onCurrencyChange: (Currency) -> Unit,
    onValidationChanged: (Boolean) -> Unit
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

        onValidationChanged(false)

        // у меня почти кончились деньги поэтому такая задержка
        delay(1200) // задержка после ввода перед валидацией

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
        onValidationChanged(isValid)
    }

    Column(modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 10.dp)) {
        Text(
            text = loanField.name,
            style = LoanHubTypography.bodyMedium,
            color = if (failedValidator != null) Color.Red else Color(115, 115, 115, 255),
            modifier = Modifier.padding(start = 16.dp)
        )

        Row(modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                state = state,
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 40.dp)
                    .onFocusChanged { isFocused = it.isFocused },
                textStyle = LoanHubTypography.bodyMedium,
                cursorBrush = SolidColor(Color.Black),
                lineLimits = TextFieldLineLimits.SingleLine,
                decorator = { innerTextField ->
                    Box(
                        modifier = Modifier.padding(start = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        // показываем пример заполнения
                        if (state.text.isEmpty()) {
                            Text(modifier = Modifier.padding(start = 3.dp),
                                text = loanField.description, style = LoanHubTypography.bodyMedium,
                                color = Color(154, 154, 154, 255)
                            )
                        }

                        innerTextField()
                    }
                }
            )

            // выбор валют присутствует
            if (isCurrency) {
                var expanded by remember { mutableStateOf(false) }
                Box {
                    Row(modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { expanded = true }
                        .padding(end = 20.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(selectedCurrency.name, style = LoanHubTypography.bodyMedium)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }

                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        Currency.entries.forEach { currencyItem ->
                            DropdownMenuItem(
                                text = { Text(currencyItem.name) },
                                onClick = {
                                    onCurrencyChange(currencyItem)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            } else {
                DashedScanIcon(isValid)
            }
        }

        // меняет цвет на красный если валидация не прошла
        HorizontalDivider(thickness = 1.dp, color = when {
            failedValidator != null -> Color.Red
            isFocused -> Color.Black
            else -> Color.LightGray
        }, modifier = Modifier.padding(horizontal = 16.dp))


        // показываем ошибку валидации если она есть
        if (state.text.isNotEmpty() && failedValidator != null) {
            Text(
                text = failedValidator!!.showUserMessage(state.text.toString()),
                color = Color.Red,
                style = LoanHubTypography.labelMedium,
                modifier = Modifier.padding(start = 16.dp, top = 10.dp, bottom = 8.dp)
            )
        }

        // ПОКАЗЫВАЕМ ПОДСКАЗКУ, ЕСЛИ ОНА ЕСТЬ и фокус сохранен
        if (isFocused && !suggestion.isNullOrBlank()) {
            Popup(
                alignment = Alignment.TopStart,
                offset = IntOffset(x = 5, y = -45),
                properties = PopupProperties(
                    focusable = false, // чтобы не забирать фокус у клавиатуры
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                    excludeFromSystemGesture = true,
                    clippingEnabled = false // позволяет выходить за пределы экрана/родителя
                )
            ) {
                Surface(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .clickable {
                            state.edit { replace(0, length, suggestion) }
                        },
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White, tonalElevation = 8.dp, shadowElevation = 10.dp
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(text = suggestion, style = LoanHubTypography.bodySmall,
                            color = Color.Black)
                    }
                }
            }
        }
    }
}


@Composable
fun DashedScanIcon(isValid: Boolean, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(44.dp).padding(bottom = 8.dp, end = 6.dp)
        .background(color = if (isValid) Color(0xFFE8F5E9) else Color(0xFFF5F5F5),
            shape = RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (isValid) {
            Icon(imageVector = Icons.Rounded.Check, contentDescription = "Валидация пройдена",
                tint = Color(0xFF4CAF50), modifier = Modifier.size(20.dp))
        } else {
            Canvas(modifier = Modifier.size(18.dp)) {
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