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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.prodfinalind.domain.LoanApplicationInput
import com.example.prodfinalind.domain.LoanFields.getFieldsByType
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.ui.theme.LoanHubTypography

@Composable
fun LoanApplication(loanType: LoanType) {
    Column(Modifier.padding(horizontal = 8.dp)
        .padding(bottom = 50.dp)
        .verticalScroll(rememberScrollState())) {

        Text(text = loanType.name, style=LoanHubTypography.titleLarge,
            modifier = Modifier.padding(vertical = 20.dp))

        for (x in getFieldsByType(loanType)) {
            InputRow(x)
        }
    }
}

@Composable
fun InputRow(loanField: LoanApplicationInput) {
    val state = rememberTextFieldState(initialText = "")
    val isFilled = state.text.isNotEmpty()

    Column {
        HorizontalDivider(thickness = 1.dp, color = Color.LightGray)

        Row(modifier = Modifier.fillMaxWidth().padding(end=10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextField(
                state = state,
                placeholder = {
                    Text(text = loanField.name, style = LoanHubTypography.labelMedium)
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
            DashedScanIcon(isFilled = isFilled)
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