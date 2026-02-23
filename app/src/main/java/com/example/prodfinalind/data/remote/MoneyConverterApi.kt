package com.example.prodfinalind.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface MoneyConverterApi {
    @GET("convert")
    suspend fun convert(@Query("from") from: String,
                        @Query("to") to: String,
                        @Query("amount") amount: Double,
                        @Query("api_key") apiKey: String): Response<ResponseBody>
}