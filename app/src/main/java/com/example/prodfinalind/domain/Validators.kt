package com.example.prodfinalind.domain

import com.example.prodfinalind.data.remote.ValidationSuggestionType
import com.example.prodfinalind.repository.RemoteValidator
import com.example.prodfinalind.repository.RemoteValidatorClient
import org.json.JSONArray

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
        val responseData = super.fetch(ValidationSuggestionType.PHONE, line) ?: return false

        val qc = JSONArray(responseData).getJSONObject(0).getInt("qc")

        return qc == 0 || qc == 7
    }

    override fun showUserMessage(line: String): String = "Неправильно набран номер"
}