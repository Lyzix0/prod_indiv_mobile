package com.example.prodfinalind.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ApplicationNavigationButtons(
    onBackPage: () -> Unit,
    onNextPage: () -> Unit,
    buttonName: String,
    isNextEnabled: Boolean = true,
    color: Color = Color.Black
) {
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp, start = 4.dp, end = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Кнопка НАЗАД
        FilledTonalButton(
            onClick = onBackPage,
            modifier = Modifier.height(40.dp).weight(0.4f),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = Color(0xFFC5C5C5),
                contentColor = Color.Black)
        ) {
            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Назад", modifier = Modifier.size(20.dp))
        }

        // далее
        Button(
            // enabled = isNextEnabled // если валидация прошла
            enabled = true,
            onClick = onNextPage,
            modifier = Modifier.height(40.dp).weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = color,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
        ) {
            Text(text = buttonName,
                style = LoanHubTypography.bodyLarge.copy(fontWeight = FontWeight.Bold))
        }
    }
}