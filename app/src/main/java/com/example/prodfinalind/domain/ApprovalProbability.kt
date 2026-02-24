package com.example.prodfinalind.domain

import androidx.compose.ui.graphics.Color

data class ApprovalProbability(val percent: Int, val label: String, val color: Color)

fun calculateProbability(data: Map<String, String>): ApprovalProbability? {
    val amount = data["Желаемая сумма кредита"]?.filter { it.isDigit() }?.toDoubleOrNull() ?: 0.0
    val income = data["Ежемесячный доход"]?.filter { it.isDigit() }?.toDoubleOrNull() ?: 0.0
    val term = data["Срок кредита"]?.filter { it.isDigit() }?.toDoubleOrNull() ?: 12.0 // по умолчанию год

    if (income <= 0) return ApprovalProbability(100, "Низкая", Color.Red)

    val monthlyPayment = (amount * 1.10) / term
    val n = (monthlyPayment / income) * 100

    return when {
        n <= 40 -> ApprovalProbability(n.toInt(), "Высокая", Color(0xFF4CAF50))
        n <= 50 -> ApprovalProbability(n.toInt(), "Средняя", Color(0xFFFFC107))
        else -> ApprovalProbability(n.toInt(), "Низкая", Color.Red)
    }
}