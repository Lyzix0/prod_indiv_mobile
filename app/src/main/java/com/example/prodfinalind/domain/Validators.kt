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
        val a = super.fetch(ValidationSuggestionType.PHONE, line)
        println(a)
        return true
    }

    override fun showUserMessage(line: String): String = "Неправильно набран номер"
}