package com.example.prodfinalind.repository

import com.example.prodfinalind.BuildConfig
import com.example.prodfinalind.data.SuggestRequest
import com.example.prodfinalind.data.SuggestionType
import com.example.prodfinalind.data.UserTipsApi

// репозиторий для подсказочек еее
class SuggestionRepository(private val api: UserTipsApi) {
    suspend fun fetch(type: SuggestionType, query: String): String? {
        try {
            val response = api.getData(
                type = type.path,
                token = "Token ${BuildConfig.DADATA_API_KEY}",
                body = SuggestRequest(query)
            )

            return if (response.isSuccessful) {
                response.body()?.string()
            } else {
                null
            }
        }
        catch (e: Exception) {
            return null
        }
    }
}