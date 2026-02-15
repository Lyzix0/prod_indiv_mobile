package com.example.prodfinalind.data

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.Query

interface UserTips {
    @Headers("Content-Type: application/json", "Accept: application/json")
    @GET("4_1/rs/suggest/fio")
    suspend fun getData(@Header("Authorization") token: String,
                        @Query("query") query: String): Response<ResponseBody>
}