package com.example.prodfinalind.ui.pages.my_applications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prodfinalind.R
import com.example.prodfinalind.data.local.getFileCreationDate
import com.example.prodfinalind.data.local.getLoanTypeFromFileName
import com.example.prodfinalind.domain.enums.LoanType
import com.example.prodfinalind.ui.theme.LoanHubTypography

@Composable
fun ApplicationRow(
    fileName: String, onOpen: (String) -> Unit, modifier: Modifier = Modifier,
    onDelete: () -> Unit,
    onExport: (String) -> Unit
) {
    val fileNameText = getLoanTypeFromFileName(fileName, LocalContext.current)
    val icon = when (fileNameText?.first) {
        LoanType.CONSUMER.name -> R.drawable.ic_shopping_cart
        LoanType.MORTGAGE.name -> R.drawable.ic_home_image
        LoanType.CAR_LOAN.name -> R.drawable.ic_car_image
        LoanType.CREDIT_CARD.name -> R.drawable.ic_credit_card

        else -> {R.drawable.ic_shopping_cart}
    }
    val creationDate = getFileCreationDate(fileName, LocalContext.current)

    // открыто меню с экспортом файла или нет
    var expandedFile by remember { mutableStateOf(false) }

    // подтверждение удаления
    var expandedTrash by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .clickable { onOpen(fileName) }
    ) {
        Row(modifier = Modifier.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier
                .size(56.dp).clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFE3F2FD)), contentAlignment = Alignment.Center
            ) {
                Icon(painter = painterResource(id = icon),
                    contentDescription = null, tint = Color(0xFF1976D2),
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = fileNameText?.second ?: "Заявка", fontSize = 17.sp,
                    style = LoanHubTypography.bodyMedium, color = Color(0xFF212121),
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Text(text = creationDate, style = LoanHubTypography.bodySmall, color = Color.Gray)
            }

            // меню экспорта
            Box {
                IconButton(onClick = { expandedFile = true }) {
                    Icon(imageVector = Icons.Default.Email,
                        tint = Color(0xFF1976D2), contentDescription = "")
                }

                DropdownMenu(expanded = expandedFile, onDismissRequest = { expandedFile = false }) {
                    DropdownMenuItem(text = { Text("Сохранить в json") },
                        onClick = {
                            expandedFile = false
                            onExport("json")
                        }
                    )
                    DropdownMenuItem(text = { Text("Сохранить в csv") },
                        onClick = {
                            expandedFile = false
                            onExport("csv")
                        }
                    )
                }
            }

            // удаление файла с подтверждением пользователя
            Box {
                IconButton(onClick = { expandedTrash = !expandedTrash }) {
                    Icon(imageVector = Icons.Default.Delete,
                        tint = Color(0xFFE57373), contentDescription = "",
                    )
                }
                DropdownMenu(expanded = expandedTrash, onDismissRequest = { expandedTrash = false }) {
                    DropdownMenuItem(
                        text = { Text("Удалить заявку",
                            style = LoanHubTypography.bodyMedium) },
                        onClick = {
                            expandedTrash = false
                            onDelete()
                        }
                    )
                }
            }
        }

        // разделитель чтобы уютненько было
        HorizontalDivider(thickness = 1.dp, color = Color(0xFFDADADA),
            modifier = Modifier.padding(start = 72.dp)
        )
    }
}