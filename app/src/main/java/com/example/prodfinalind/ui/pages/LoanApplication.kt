package com.example.prodfinalind.ui.pages

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.prodfinalind.domain.LoanType

@Composable
fun LoanApplication(loanType: LoanType) {
    Text(text = "Оформление кредита: $loanType")
}