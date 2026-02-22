package com.example.prodfinalind.repository.objects

import com.example.prodfinalind.data.remote.UserTipsApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// клиент для подсказок
object RetrofitTipClient {
    private const val BASE_URL = "https://suggestions.dadata.ru/suggestions/api/"

    // api берет интерфейс подсказок оч лениво
    val api: UserTipsApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UserTipsApi::class.java)
    }
}