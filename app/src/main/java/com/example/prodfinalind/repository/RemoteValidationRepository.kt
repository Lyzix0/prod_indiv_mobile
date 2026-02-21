package com.example.prodfinalind.repository

import com.example.prodfinalind.BuildConfig
import com.example.prodfinalind.data.remote.RemoteValidatorApi
import com.example.prodfinalind.data.remote.ValidationSuggestionType
import com.example.prodfinalind.domain.Validator

abstract class RemoteValidator(private val api: RemoteValidatorApi): Validator {
    suspend fun fetch(type: ValidationSuggestionType, query: String): String? {
        try {
            val response = api.getData(
                type = type.path,
                token = "Token ${BuildConfig.DADATA_API_KEY}",
                secret = BuildConfig.DADATA_SECRET_KEY,
                body = listOf(query)
            )

            return if (response.isSuccessful) {
                val json = response.body()?.string()
                println("Response JSON: $json")
                json
            } else {
                println("Error Code: ${response.code()}")
                null
            }
        } catch (e: Exception) {
            println("Exception: ${e.message}")
            return null
        }
    }

    abstract override suspend fun validate(line: String): Boolean
    abstract override fun showUserMessage(line: String): String
}
