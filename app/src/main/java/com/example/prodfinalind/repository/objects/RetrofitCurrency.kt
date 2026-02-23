package com.example.prodfinalind.repository.objects

import com.example.prodfinalind.data.remote.MoneyConverterApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitCurrency {
    private const val BASE_URL = "http://unirateapi.com/api/"

    val api: MoneyConverterApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MoneyConverterApi::class.java)
    }
}