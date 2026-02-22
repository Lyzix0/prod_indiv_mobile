package com.example.prodfinalind.repository

import com.example.prodfinalind.BuildConfig
import com.example.prodfinalind.data.remote.MoneyConverterApi
import com.example.prodfinalind.domain.Currency

class CurrencyRepository(private val api: MoneyConverterApi) {
    suspend fun convertCurrency(from: Currency, to: Currency, amount: Double): String? {
        return try {
            val response = api.convert(from.name, to.name, amount, BuildConfig.CONVERTER_API)
            if (response.isSuccessful) {
                response.body()?.string()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    }