package com.example.prodfinalind.domain

import androidx.compose.ui.graphics.Color
import com.example.prodfinalind.R
import com.example.prodfinalind.data.remote.TipsSuggestionType

// тип кредита для оформления (экран "кредиты")
data class LoanItem(
    val title: String,
    val type: LoanType,
    val icon: Int,
    val iconColor: Color,
    val description: String = "Доступно для оформления"
)

// кредиты которые покажутся на экране
val loans = listOf(
    LoanItem("Потребительский кредит", LoanType.CONSUMER, R.drawable.ic_shopping_cart,
        Color(0xFF4527A0), "На любые цели до 5 000 000 ₽"),

    LoanItem("Ипотека", LoanType.MORTGAGE, R.drawable.ic_home_image,
        Color(0xFFD33568), "Ставки от 6% в новостройках"),

    LoanItem("Автокредит", LoanType.CAR_LOAN, R.drawable.ic_car_image,
        Color(0xFF1C7AC0), "На покупку нового автомобиля"),

    LoanItem("Кредитная карта", LoanType.CREDIT_CARD, R.drawable.ic_credit_card,
        Color(0xFFC58B01), "До 120 дней без процентов")
)

data class LoanApplicationFile(
    val loanType: LoanType,
    val data: Map<String, String>
)

data class LoanInput(
    val name: String,
    val tipType: TipsSuggestionType = TipsSuggestionType.NONE, // подсказки пользователю
    val validation: List<Validator> = listOf(NotEmptyValidator()), // валидация полей
    val isCurrency: Boolean = false,
    val description: String = "",
)

data class LoanApplicationPage(
    val title: String, // Заголовок страницы (например, "Паспортные данные")
    val inputs: List<LoanInput>
)

data class LoanApplication(
    val pages: List<LoanApplicationPage>
)

enum class LoanType(val displayName: String) {
    CONSUMER("Потребительский"),
    MORTGAGE("Ипотека"),
    CAR_LOAN("Автокредит"),
    CREDIT_CARD("Кредитная карта")
}