package com.example.prodfinalind.domain

import com.example.prodfinalind.data.SuggestionType

data class LoanItem(
    val title: String,
    val type: LoanType,
)

data class LoanInput(
    val name: String,
    val tipType: SuggestionType = SuggestionType.NONE // подсказки пользователю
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
        LoanInput("ФИО", SuggestionType.FIO),
        LoanInput("Номер мобильного телефона", SuggestionType.PHONE),
        LoanInput("Email", SuggestionType.EMAIL)
    )

    private val passportInfo = listOf(
        LoanInput("Серия и номер паспорта"),
        LoanInput("Дата выдачи"),
        LoanInput("Код подразделения"),
        LoanInput("Кем выдан")
    )

    private val addressAndSnils = listOf(
        LoanInput("ИНН"),
        LoanInput("СНИЛС"),
        LoanInput("Адрес постоянной регистрации")
    )

    private val employmentInfo = listOf(
        LoanInput("Название организации"),
        LoanInput("ИНН работодателя"),
        LoanInput("Ежемесячный доход")
    )

    // потребительский кредит
    private val consumerLoan = LoanApplication(listOf(
        LoanApplicationPage("Личная информация", personalInfo),
        LoanApplicationPage("Паспортные данные", passportInfo),
        LoanApplicationPage("Занятость и документы", addressAndSnils + employmentInfo),
        LoanApplicationPage("Параметры кредита", listOf(
            LoanInput("Желаемая сумма кредита"),
            LoanInput("Срок (в месяцах)")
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
            LoanInput("Адрес объекта недвижимости"),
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