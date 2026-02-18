package com.example.prodfinalind.repository

import com.example.prodfinalind.BuildConfig
import com.example.prodfinalind.data.SuggestRequest
import com.example.prodfinalind.data.SuggestionType
import com.example.prodfinalind.data.UserTipsApi
import com.google.gson.JsonObject
import okhttp3.ResponseBody
import org.json.JSONObject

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
                parseJson(response.body())
            } else {
                null
            }
        }
        catch (e: Exception) {
            return null
        }
    }

    private fun parseJson(body: ResponseBody?): String? {
        val json = JSONObject(body!!.string())

        try {
            val suggestions = json.getJSONArray("suggestions")
            val firstValue = JSONObject(suggestions[0].toString()).getString("value")

            return firstValue
        }
        catch (e: Exception) {
            return null
        }
    }
}