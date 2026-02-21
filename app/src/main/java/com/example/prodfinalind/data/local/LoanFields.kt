package com.example.prodfinalind.data.local

import com.example.prodfinalind.data.remote.TipsSuggestionType
import com.example.prodfinalind.domain.CarNameValidator
import com.example.prodfinalind.domain.DigitsOnlyValidator
import com.example.prodfinalind.domain.EmailValidator
import com.example.prodfinalind.domain.LoanApplication
import com.example.prodfinalind.domain.LoanApplicationPage
import com.example.prodfinalind.domain.LoanInput
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.domain.PassportNumberValidator
import com.example.prodfinalind.domain.PhoneNumberValidator

object LoanFields {
    // --- ОБЩИЕ БЛОКИ ПОЛЕЙ ---
    private val personalInfo = listOf(
        LoanInput("ФИО", TipsSuggestionType.FIO),
        LoanInput("Номер мобильного телефона", validation=listOf(PhoneNumberValidator())),
        LoanInput("Email", TipsSuggestionType.EMAIL, validation=listOf(EmailValidator()))
    )

    private val passportInfo = listOf(
        LoanInput("Серия и номер паспорта",
            validation=listOf(DigitsOnlyValidator(), PassportNumberValidator())),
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
            LoanInput("Марка и модель автомобиля", validation = listOf(CarNameValidator())),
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
