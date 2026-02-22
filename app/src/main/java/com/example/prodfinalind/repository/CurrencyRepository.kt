package com.example.prodfinalind.repository

import com.example.prodfinalind.BuildConfig
import com.example.prodfinalind.data.remote.MoneyConverterApi
import com.example.prodfinalind.domain.Currency
import org.json.JSONObject

class CurrencyRepository(private val api: MoneyConverterApi) {

    /** Конвертирует любую валюту в рубли */
    suspend fun convertToRub(amount: Double, from: Currency): Double? {
        return try {
            val response = api.convert(
                from = from.name,
                to = Currency.RUB.name,
                amount = amount,
                apiKey = BuildConfig.CONVERTER_API
            )
            if (response.isSuccessful) {
                parseJson(response.body()?.string()!!)
            } else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun parseJson(data: String): Double {
        val json = JSONObject(data)
        return json.getDouble("result")
    }
}