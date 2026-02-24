package com.example.prodfinalind.repository

import com.example.prodfinalind.BuildConfig
import com.example.prodfinalind.data.remote.MoneyConverterApi
import com.example.prodfinalind.domain.enums.Currency
import org.json.JSONObject

class CurrencyRepository(private val api: MoneyConverterApi) {

    /** Конвертирует любую валюту в рубли */
    suspend fun convertToRub(amount: Double, from: Currency): Double? {
        // будет нужно, если api не работает
        val fallbackRatesToRub = mapOf(
            Currency.USD to 76.75f,
            Currency.EUR to 90f,
            Currency.RUB to 1f,
            Currency.CNY to 11f
        )

        return try {
            val response = api.convert(
                from = from.name,
                to = Currency.RUB.name,
                amount = amount,
                apiKey = BuildConfig.CONVERTER_API
            )
            if (response.isSuccessful) {
                parseJson(response.body()?.string()!!)
            } else {
                // если api перегружен то конвертирую по вайбу
                if (response.code() == 429) {
                    fallbackRatesToRub[from]?.let { rate ->
                        return amount * rate
                    }
                }

                null
            }
        } catch (e: Exception) {
            e.printStackTrace()

            fallbackRatesToRub[from]?.let { rate ->
                return amount * rate
            }
        }
    }

    fun parseJson(data: String): Double {
        val json = JSONObject(data)
        return json.getDouble("result")
    }
}