package com.example.prodfinalind.repository

import com.example.prodfinalind.BuildConfig
import com.example.prodfinalind.data.remote.RemoteValidatorApi
import com.example.prodfinalind.domain.enums.ValidationSuggestionType
import com.example.prodfinalind.domain.Validator
import org.json.JSONArray

abstract class RemoteValidator(private val api: RemoteValidatorApi) : Validator {
    suspend fun fetch(type: ValidationSuggestionType, query: String): Int? {
        try {
            val response = api.getData(
                type = type.path,
                token = "Token ${BuildConfig.DADATA_API_KEY}",
                secret = BuildConfig.DADATA_SECRET_KEY,
                body = listOf(query)
            )

            return if (response.isSuccessful) {
                val json = response.body()?.string()
                val qc = JSONArray(json).getJSONObject(0).getInt("qc")

                return qc
            } else {
                if (response.code() == 403) { // если деньги кончились
                    return 0 // qc = 0 валидация скажет, что ок, но это не ок((
                }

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
