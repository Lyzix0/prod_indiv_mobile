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
        Color(0xFFFF4081), "Ставки от 6% в новостройках"),

    LoanItem("Автокредит", LoanType.CAR_LOAN, R.drawable.ic_car_image,
        Color(0xFF2196F3), "На покупку нового автомобиля"),

    LoanItem("Кредитная карта", LoanType.CREDIT_CARD, R.drawable.ic_credit_card,
        Color(0xFFFFB300), "До 120 дней без процентов")
)

data class LoanApplicationFile(
    val loanType: LoanType,
    val data: Map<String, String>
)

data class LoanInput(
    val name: String,
    val tipType: TipsSuggestionType = TipsSuggestionType.NONE, // подсказки пользователю
    val validation: List<Validator> = listOf(NotEmptyValidator()) // валидация полей
)

data class LoanApplicationPage(
    val title: String, // Заголовок страницы (например, "Паспортные данные")
    val inputs: List<LoanInput>
)

data class LoanApplication(
    val pages: List<LoanApplicationPage>
)

object LoanFields {
    // --- ОБЩИЕ БЛОКИ ПОЛЕЙ ---
    private val personalInfo = listOf(
        LoanInput("ФИО", TipsSuggestionType.FIO),
        LoanInput("Номер мобильного телефона", validation=listOf(PhoneNumberValidator())),
        LoanInput("Email", TipsSuggestionType.EMAIL)
    )

    private val passportInfo = listOf(
        LoanInput("Серия и номер паспорта", validation=listOf(DigitsOnlyValidator())),
        LoanInput("Дата выдачи"),
        LoanInput("Код подразделения"),
        LoanInput("Кем выдан")
    )

    private val addressAndSnils = listOf(
        LoanInput("ИНН", validation=listOf(DigitsOnlyValidator())),
        LoanInput("СНИЛС", validation=listOf(DigitsOnlyValidator())),
        LoanInput("Адрес постоянной регистрации", TipsSuggestionType.ADDRESS)
    )

    private val employmentInfo = listOf(
        LoanInput("Название организации", TipsSuggestionType.PARTY),
        LoanInput("ИНН работодателя", validation=listOf(DigitsOnlyValidator())),
        LoanInput("Ежемесячный доход")
    )

    // потребительский кредит
    private val consumerLoan = LoanApplication(listOf(
        LoanApplicationPage("Личная информация", personalInfo),
        LoanApplicationPage("Паспортные данные", passportInfo),
        LoanApplicationPage("Занятость и документы", addressAndSnils + employmentInfo),
        LoanApplicationPage("Параметры кредита", listOf(
            LoanInput("Желаемая сумма кредита", validation=listOf(DigitsOnlyValidator())),
            LoanInput("Срок (в месяцах)", validation=listOf(DigitsOnlyValidator()))
        ))
    ))

    // кредитная карта
    private val creditCard = LoanApplication(listOf(
        LoanApplicationPage("Контактные данные", personalInfo),
        LoanApplicationPage("Удостоверение личности", passportInfo),
        LoanApplicationPage("Адрес регистрации", addressAndSnils),
        LoanApplicationPage("Финансовые сведения", employmentInfo + LoanInput("Желаемый лимит по карте"))
    ))

    // ипотека
    private val mortgage = LoanApplication(listOf(
        LoanApplicationPage("Данные заемщика", personalInfo),
        LoanApplicationPage("Паспорт", passportInfo),
        LoanApplicationPage("Работа и налоги", addressAndSnils + employmentInfo),
        LoanApplicationPage("Объект недвижимости", listOf(
            LoanInput("Адрес объекта недвижимости", TipsSuggestionType.ADDRESS),
            LoanInput("Стоимость недвижимости"),
            LoanInput("Первоначальный взнос"),
            LoanInput("Срок ипотеки (лет)")
        ))
    ))

    // автокредит
    private val carLoan = LoanApplication(listOf(
        LoanApplicationPage("Личные данные", personalInfo),
        LoanApplicationPage("Паспортные данные", passportInfo),
        LoanApplicationPage("Информация о доходе", employmentInfo),
        LoanApplicationPage("Данные об автомобиле", listOf(
            LoanInput("Марка и модель автомобиля"),
            LoanInput("Год выпуска"),
            LoanInput("Стоимость авто"),
            LoanInput("Желаемая сумма кредита")
        ))
    ))

    fun getFieldsByType(type: LoanType): LoanApplication {
        return when (type) {
            LoanType.CONSUMER -> consumerLoan
            LoanType.CREDIT_CARD -> creditCard
            LoanType.MORTGAGE -> mortgage
            LoanType.CAR_LOAN -> carLoan
        }
    }
}

enum class LoanType(val displayName: String) {
    CONSUMER("Потребительский"),
    MORTGAGE("Ипотека"),
    CAR_LOAN("Автокредит"),
    CREDIT_CARD("Кредитная карта")
}