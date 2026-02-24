package com.example.prodfinalind.data.local

import com.example.prodfinalind.domain.enums.TipsSuggestionType
import com.example.prodfinalind.domain.CarNameValidator
import com.example.prodfinalind.domain.CodeValidator
import com.example.prodfinalind.domain.CyrrilicValidator
import com.example.prodfinalind.domain.DateValidator
import com.example.prodfinalind.domain.DigitsOnlyValidator
import com.example.prodfinalind.domain.EmailValidator
import com.example.prodfinalind.domain.FioValidator
import com.example.prodfinalind.domain.InnValidator
import com.example.prodfinalind.domain.LoanApplication
import com.example.prodfinalind.domain.LoanApplicationFile
import com.example.prodfinalind.domain.LoanApplicationPage
import com.example.prodfinalind.domain.LoanInput
import com.example.prodfinalind.domain.NameValidator
import com.example.prodfinalind.domain.NotEmptyValidator
import com.example.prodfinalind.domain.PassportNumberValidator
import com.example.prodfinalind.domain.PhoneNumberValidator
import com.example.prodfinalind.domain.PostalCodeValidator
import com.example.prodfinalind.domain.SnilsValidator
import com.example.prodfinalind.domain.enums.LoanType
import kotlin.collections.listOf

/**
 * Объект со всеми полями кредитных заявок
 */
object LoanFields {
    // Личные данные
    private val fioInput = LoanInput(
        name = "ФИО",
        tipType = TipsSuggestionType.FIO,
        validation = listOf(FioValidator(), CyrrilicValidator()),
        description = "Иванов Иван Иванович"
    )

    private val lastNameInput = LoanInput(
        name = "Фамилия",
        tipType = TipsSuggestionType.FIO,
        validation = listOf(CyrrilicValidator(), NameValidator()),
        description = "Иванов"
    )

    private val firstNameInput = LoanInput(
        name = "Имя",
        tipType = TipsSuggestionType.FIO,
        validation = listOf(CyrrilicValidator(), NameValidator()),
        description = "Иван"
    )

    private val middleNameInput = LoanInput(
        name = "Отчество",
        tipType = TipsSuggestionType.FIO,
        validation = listOf(CyrrilicValidator(), NameValidator()),
        description = "Иванович"
    )

    private val phoneInput = LoanInput(
        name = "Номер мобильного телефона",
        validation = listOf(PhoneNumberValidator()),
        description = "88005553535"
    )

    private val emailInput = LoanInput(
        name = "Email", tipType = TipsSuggestionType.EMAIL,
        validation = listOf(EmailValidator()),
        description = "yourEmail@mail.ru"
    )

    // Паспорт
    private val passportInput = LoanInput(
        name = "Серия и номер паспорта",
        validation = listOf(PassportNumberValidator()),
        description = "1234 123456"
    )

    private val issuedByInput = LoanInput(
        "Кем выдан", TipsSuggestionType.PASSPORT_ADDRESS,
        validation = listOf(NotEmptyValidator()),
        description = "ГУ МВД РОССИИ ПО Г. МОСКВЕ"
    )
    private val dateIssuedInput = LoanInput(
        name = "Дата выдачи",
        validation = listOf(DateValidator()),
        description = "21.01.2001"
    )
    private val divisionCodeInput = LoanInput(
        "Код подразделения",
        validation = listOf(CodeValidator()),
        description = "123-456"
    )

    // Идентификаторы, Адреса и Индексы
    private val innInput = LoanInput(
        "ИНН",
        validation = listOf(DigitsOnlyValidator(), InnValidator()),
        description = "123456789052"
    )
    private val snilsInput = LoanInput(
        "СНИЛС",
        validation = listOf(SnilsValidator()),
        description = "112-233-445 95"
    )
    private val registrationAddressInput = LoanInput(
        name = "Адрес постоянной регистрации",
        tipType = TipsSuggestionType.ADDRESS,
        description = "г Москва, ул Гашека, д 7"
    )

    private val postalCodeInput = LoanInput(
        "Почтовый индекс",
        validation = listOf(DigitsOnlyValidator(), PostalCodeValidator()),
        description = "123456"
    )

    // Работа
    private val organizationInput = LoanInput(
        name = "Название организации",
        tipType = TipsSuggestionType.PARTY,
        description = "АО СИНЕРГИЯ"
    )
    private val employerInnInput = LoanInput(
        "ИНН работодателя",
        validation = listOf(InnValidator()),
        description = "500100732259"
    )
    private val incomeInput = LoanInput(
        "Ежемесячный доход",
        validation = listOf(DigitsOnlyValidator()),
        isCurrency = true,
    )

    // Параметры
    private val loanAmountInput = LoanInput(
        "Желаемая сумма кредита",
        validation = listOf(DigitsOnlyValidator()),
        isCurrency = true)
    
    private val loanTermInput = LoanInput(
        "Срок (месяцев)",
            validation = listOf(DigitsOnlyValidator())
    )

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
            LoanInput(
                "Адрес объекта покупки",
                TipsSuggestionType.ADDRESS,
                description = "Г. Москва, ул. Гашека, д. 7"
            ),
            LoanInput("Желаемая сумма ипотечного кредита",
                validation = listOf(DigitsOnlyValidator()),
                isCurrency = true),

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
            LoanInput(
                name = "Марка автомобиля",
                validation = listOf(CarNameValidator()),
                description = "Ford Focus"
            ),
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

    /**
     * Проверка на то, является ли файл заявкой, а не просто случайными строками
     */
    fun findMatchingType(file: LoanApplicationFile): LoanType? {
        val fileKeys = (file.data.keys - "loanType").toSet()

        val allConfigs = listOf(
            LoanType.CONSUMER to consumerLoan,
            LoanType.CREDIT_CARD to creditCard,
            LoanType.MORTGAGE to mortgage,
            LoanType.CAR_LOAN to carLoan
        )

        for ((type, application) in allConfigs) {
            val configFields = application.pages
                .flatMap { it.inputs }
                .map { it.name }
                .toSet()

            if (configFields == fileKeys) {
                return type
            }
        }
        return null
    }
}