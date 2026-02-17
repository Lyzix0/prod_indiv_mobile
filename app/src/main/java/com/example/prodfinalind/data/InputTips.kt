package com.example.prodfinalind.data

import android.os.Build
import com.example.prodfinalind.BuildConfig
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path

data class SuggestRequest(
    val query: String,
)

// тип подсказки (нужно для loanItem)
enum class SuggestionType(val path: String) {
    FIO("fio"),
    EMAIL("email"),
    PHONE("email"),
    NONE("")
}

interface UserTipsApi {
    @Headers("Content-Type: application/json", "Accept: application/json")
    @POST("4_1/rs/suggest/{type}")
    suspend fun getData(
        @Path("type") type: String,
        @Header("Authorization") token: String,
        @Body body: SuggestRequest
    ): Response<ResponseBody>
}


class SuggestionRepository(private val api: UserTipsApi) {
    suspend fun fetch(type: SuggestionType, query: String): String? {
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
}