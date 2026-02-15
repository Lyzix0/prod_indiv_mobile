package com.example.prodfinalind.data

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST

data class SuggestRequest(
    val query: String,
)

interface UserTips {
    @Headers("Content-Type: application/json", "Accept: application/json")
    @POST("4_1/rs/suggest/fio")
    suspend fun getData(
        @Header("Authorization") token: String,
        @Body body: SuggestRequest
    ): Response<ResponseBody>
}