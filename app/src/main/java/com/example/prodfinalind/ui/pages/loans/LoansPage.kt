package com.example.prodfinalind.ui.pages.loans

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prodfinalind.ui.theme.LoanHubTypography
import com.example.prodfinalind.domain.LoanItem
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.domain.loans


@Composable
fun LoansPage(onOpen: (LoanType) -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column {
            Text("Кредиты", style = LoanHubTypography.titleLarge,
                modifier = Modifier.padding(bottom = 24.dp))

            Text("Выберите кредит", style = LoanHubTypography.titleSmall,
                modifier = Modifier.padding(bottom = 16.dp))

            Column {
                for (x in loans) {
                    LoanRow(x, onOpen)
                }
            }
        }
    }
}

@Composable
fun LoanRow(loan: LoanItem, onOpen: (LoanType) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        .clickable { onOpen(loan.type) }
    ){
        Row(modifier = Modifier.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp))
                    .background(loan.iconColor),
                contentAlignment = Alignment.Center) {

                Icon(painter = painterResource(loan.icon), contentDescription = null,
                    tint = Color.White, modifier = Modifier.size(28.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                // название кредита
                Text(text = loan.title, fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold, color = Color(0xFF212121))

                // описание типа кредита
                Text(text = loan.description,
                    fontSize = 14.sp, color = Color.Gray)
            }
        }

        HorizontalDivider(thickness = 1.dp, color = Color(0xFFDADADA),
            modifier = Modifier.padding(horizontal = 10.dp))
    }
}