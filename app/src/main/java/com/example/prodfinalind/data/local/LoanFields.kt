package com.example.prodfinalind.data.local

import com.example.prodfinalind.data.remote.TipsSuggestionType
import com.example.prodfinalind.domain.DigitsOnlyValidator
import com.example.prodfinalind.domain.EmailValidator
import com.example.prodfinalind.domain.FioValidator
import com.example.prodfinalind.domain.LoanApplication
import com.example.prodfinalind.domain.LoanApplicationPage
import com.example.prodfinalind.domain.LoanInput
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.domain.PassportNumberValidator
import com.example.prodfinalind.domain.PhoneNumberValidator

object LoanFields {
    // Личные данные
    private val fioInput = LoanInput("ФИО", TipsSuggestionType.FIO, validation = listOf(FioValidator()))
    private val lastNameInput = LoanInput("Фамилия", validation = listOf()) // Только кириллица
    private val firstNameInput = LoanInput("Имя", validation = listOf())
    private val middleNameInput = LoanInput("Отчество", validation = listOf())

    private val phoneInput = LoanInput("Номер мобильного телефона", validation = listOf(PhoneNumberValidator()))
    private val emailInput = LoanInput("Email", TipsSuggestionType.EMAIL, validation = listOf(EmailValidator()))

    // Паспорт
    private val passportInput = LoanInput("Серия и номер паспорта", validation = listOf(PassportNumberValidator()))
    private val issuedByInput = LoanInput("Кем выдан")
    private val dateIssuedInput = LoanInput("Дата выдачи")
    private val divisionCodeInput = LoanInput("Код подразделения", validation = listOf(DigitsOnlyValidator()))

    // Идентификаторы, Адреса и Индексы
    private val innInput = LoanInput("ИНН", validation = listOf(DigitsOnlyValidator()))
    private val snilsInput = LoanInput("СНИЛС", validation = listOf(DigitsOnlyValidator()))
    private val registrationAddressInput = LoanInput("Адрес постоянной регистрации", TipsSuggestionType.ADDRESS)
    private val postalCodeInput = LoanInput("Почтовый индекс", validation = listOf(DigitsOnlyValidator()))

    // Работа
    private val organizationInput = LoanInput("Название организации", TipsSuggestionType.PARTY)
    private val employerInnInput = LoanInput("ИНН работодателя", validation = listOf(DigitsOnlyValidator()))
    private val incomeInput = LoanInput("Ежемесячный доход", validation = listOf(DigitsOnlyValidator()), isCurrency = true)

    // Параметры
    private val loanAmountInput = LoanInput("Желаемая сумма кредита", validation = listOf(DigitsOnlyValidator()), isCurrency = true)
    private val loanTermInput = LoanInput("Срок", validation = listOf(DigitsOnlyValidator()))

    // --- КОНФИГУРАЦИИ ЗАЯВОК ---

    // 1. Потребительский кредит (15 полей)
    private val consumerLoan = LoanApplication(listOf(
        LoanApplicationPage("Личные данные", listOf(fioInput, phoneInput, emailInput)),
        LoanApplicationPage("Паспортные данные", listOf(passportInput, issuedByInput, dateIssuedInput, divisionCodeInput)),
        LoanApplicationPage("Документы и адрес", listOf(innInput, registrationAddressInput, snilsInput)),
        LoanApplicationPage("Работа и сумма", listOf(organizationInput, employerInnInput, incomeInput, loanAmountInput, loanTermInput))
    ))

    // 2. Кредитная карта (13 полей)
    private val creditCard = LoanApplication(listOf(
        LoanApplicationPage("Контактные данные", listOf(fioInput, phoneInput)), // Email убран по ТЗ
        LoanApplicationPage("Паспорт", listOf(passportInput, issuedByInput, dateIssuedInput, divisionCodeInput)),
        LoanApplicationPage("Адрес и Индекс", listOf(innInput, registrationAddressInput, snilsInput, postalCodeInput)),
        LoanApplicationPage("Работа и доход", listOf(organizationInput, employerInnInput, incomeInput))
    ))

    // 3. Ипотека (16 полей)
    private val mortgage = LoanApplication(listOf(
        LoanApplicationPage("Заемщик", listOf(fioInput, phoneInput, emailInput)),
        LoanApplicationPage("Паспорт", listOf(passportInput, issuedByInput, dateIssuedInput, divisionCodeInput)),
        LoanApplicationPage("Регистрация", listOf(innInput, registrationAddressInput, snilsInput)),
        LoanApplicationPage("Работа", listOf(organizationInput, employerInnInput, incomeInput)),
        LoanApplicationPage("Объект и кредит", listOf(
            LoanInput("Адрес объекта покупки", TipsSuggestionType.ADDRESS),
            LoanInput("Желаемая сумма ипотечного кредита", validation = listOf(DigitsOnlyValidator()), isCurrency = true),
            loanTermInput
        ))
    ))

    // 4. Автокредит (18 полей)
    private val carLoan = LoanApplication(listOf(
        LoanApplicationPage("ФИО", listOf(lastNameInput, firstNameInput, middleNameInput)),
        LoanApplicationPage("Контакты", listOf(emailInput, phoneInput)),
        LoanApplicationPage("Паспорт", listOf(passportInput, issuedByInput, dateIssuedInput, divisionCodeInput)),
        LoanApplicationPage("Документы", listOf(innInput, registrationAddressInput, snilsInput)),
        LoanApplicationPage("Работа", listOf(organizationInput, employerInnInput, incomeInput)),
        LoanApplicationPage("Автомобиль", listOf(
            LoanInput("Марка автомобиля"),
            loanAmountInput,
            loanTermInput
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