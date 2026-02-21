package com.example.prodfinalind.domain

import com.example.prodfinalind.data.remote.ValidationSuggestionType
import com.example.prodfinalind.repository.RemoteValidator
import com.example.prodfinalind.repository.RemoteValidatorClient

interface Validator {
    suspend fun validate(line: String): Boolean
    fun showUserMessage(line: String): String
}

class NotEmptyValidator : Validator {
    override suspend fun validate(line: String): Boolean = line.length > 2
    override fun showUserMessage(line: String): String = "Слишком короткий текст"
}

class DigitsOnlyValidator : Validator {
    override suspend fun validate(line: String): Boolean = line.all { it.isDigit() }
    override fun showUserMessage(line: String): String = "Допустимы только цифры"
}

class PhoneNumberValidator : RemoteValidator(RemoteValidatorClient.api) {
    override suspend fun validate(line: String): Boolean {
        val qc = super.fetch(ValidationSuggestionType.PHONE, line)

        return qc == 0 || qc == 7
    }

    override fun showUserMessage(line: String): String = "Неправильно набран номер"
}

class EmailValidator : RemoteValidator(RemoteValidatorClient.api) {
    override suspend fun validate(line: String): Boolean {
        val qc = super.fetch(ValidationSuggestionType.EMAIL, line)
        return qc == 0
    }

    override fun showUserMessage(line: String): String = "Некорректное значение почты"
}

class PassportNumberValidator : RemoteValidator(RemoteValidatorClient.api) {
    override suspend fun validate(line: String): Boolean {
        val qc = super.fetch(ValidationSuggestionType.PASSPORT, line)
        return qc == 0
    }

    override fun showUserMessage(line: String): String = "Неправильный формат или данные"
}

class CarNameValidator : RemoteValidator(RemoteValidatorClient.api) {
    override suspend fun validate(line: String): Boolean {
        val qc = super.fetch(ValidationSuggestionType.CAR, line)
        return qc == 0
    }

    override fun showUserMessage(line: String): String = "Марка или модель не распознаны"
}