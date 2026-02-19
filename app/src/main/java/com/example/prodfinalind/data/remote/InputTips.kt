package com.example.prodfinalind.data.remote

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

interface UserTipsApi {
    @Headers("Content-Type: application/json", "Accept: application/json")
    @POST("4_1/rs/suggest/{type}")
    suspend fun getData(
        @Path("type") type: String,
        @Header("Authorization") token: String,
        @Body body: SuggestRequest
    ): Response<ResponseBody>
}