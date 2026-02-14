package com.example.prodfinalind.domain

data class LoanItem(
    // услуга или кредит
    val title: String,
    val type: LoanType,
)

data class LoanApplicationInput(
    // внутрянка поля ввода (дополняемо)
    val name: String
)


object LoanFields {
    // поля заполнения заявки
    val consumer = listOf(
        "ФИО", "Серия и номер паспорта", "Кем выдан", "Дата выдачи",
        "Код подразделения", "ИНН", "Адрес постоянной регистрации",
        "СНИЛС", "Email", "Номер мобильного телефона",
        "Название организации", "ИНН работодателя", "Ежемесячный доход",
        "Желаемая сумма кредита", "Срок"
    ).map(::LoanApplicationInput)

    val creditCard = listOf(
        "ФИО", "Серия и номер паспорта", "Кем выдан", "Дата выдачи",
        "Код подразделения", "ИНН", "Адрес постоянной регистрации",
        "СНИЛС", "Почтовый индекс", "Номер мобильного телефона",
        "Название организации", "ИНН работодателя", "Ежемесячный доход"
    ).map(::LoanApplicationInput)

    val mortgage = listOf(
        "ФИО", "Серия и номер паспорта", "Кем выдан", "Дата выдачи",
        "Код подразделения", "ИНН", "Адрес постоянной регистрации",
        "СНИЛС", "Email", "Номер мобильного телефона",
        "Название организации", "ИНН работодателя", "Ежемесячный доход",
        "Адрес объекта покупки", "Желаемая сумма ипотечного кредита", "Срок"
    ).map(::LoanApplicationInput)

    val auto = listOf(
        "Фамилия", "Имя", "Отчество", "Серия и номер паспорта",
        "Кем выдан", "Дата выдачи", "Код подразделения", "ИНН",
        "Адрес постоянной регистрации", "СНИЛС", "Email",
        "Номер мобильного телефона", "Название организации",
        "ИНН работодателя", "Ежемесячный доход", "Марка автомобиля",
        "Желаемая сумма кредита", "Срок"
    ).map(::LoanApplicationInput)

    fun getFieldsByType(type: LoanType): List<LoanApplicationInput> {
        return when (type) {
            LoanType.CONSUMER -> consumer
            LoanType.CREDIT_CARD -> creditCard
            LoanType.MORTGAGE -> mortgage
            LoanType.CAR_LOAN -> auto
        }
    }
}


enum class LoanType {
    // тип выбираемого кредита (услуги)
    CONSUMER, MORTGAGE, CAR_LOAN, CREDIT_CARD
}