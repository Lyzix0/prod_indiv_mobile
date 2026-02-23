package com.example.prodfinalind.repository.objects

import com.example.prodfinalind.data.remote.RemoteValidatorApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RemoteValidatorClient {
    private const val BASE_URL = "https://cleaner.dadata.ru/api/v1/clean/"

    val api: RemoteValidatorApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RemoteValidatorApi::class.java)
    }
}