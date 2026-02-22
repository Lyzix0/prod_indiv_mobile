package com.example.prodfinalind.domain

import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prodfinalind.data.remote.TipsSuggestionType
import com.example.prodfinalind.repository.CurrencyRepository
import com.example.prodfinalind.repository.objects.RetrofitTipClient
import com.example.prodfinalind.repository.SuggestionRepository
import com.example.prodfinalind.repository.objects.RetrofitCurrency
import kotlinx.coroutines.launch
import kotlin.math.floor

// view model нужен, чтобы сохранить состояние предпросмотра и заполнения заявки
class LoanViewModel : ViewModel() {
    private val suggestionRepository = SuggestionRepository(RetrofitTipClient.api)

    val currencyRepository = CurrencyRepository(RetrofitCurrency.api)
    val formData = mutableStateMapOf<String, String>()
    val formCurrency = mutableStateMapOf<String, Currency>()
    val formDataRub = mutableStateMapOf<String, String>()

    // хранение подсказок: ключ — название поля (ФИО), значение — текст подсказки
    val suggestions = mutableStateMapOf<String, String?>()

    fun loadSuggestions(query: String, type: TipsSuggestionType, fieldName: String) {
        viewModelScope.launch {
            val result = suggestionRepository.fetch(type, query)

            suggestions[fieldName] = if (result != null && result != query) {
                result
            } else {
                null
            }
        }
    }

    fun convertAndSaveToRub(fieldName: String) {
        val value = formData[fieldName]?.toDoubleOrNull() ?: return
        val currency = formCurrency[fieldName] ?: Currency.USD

        viewModelScope.launch {
            val converted = currencyRepository.convertToRub(value, currency) ?: 0.0
            formDataRub[fieldName] = floor(converted).toInt().toString()
        }
    }

    fun clearData() {
        formData.clear()
    }
}