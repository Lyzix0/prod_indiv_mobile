package com.example.prodfinalind.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path

interface RemoteValidatorApi {
    @Headers("Content-Type: application/json", "Accept: application/json")
    @POST("{type}")
    suspend fun getData(
        @Path("type") type: String,
        @Header("Authorization") token: String,
        @Header("X-Secret") secret: String,
        @Body body: List<String>
    ): Response<ResponseBody>
}

