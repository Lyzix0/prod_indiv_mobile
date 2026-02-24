package com.example.prodfinalind.domain

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prodfinalind.data.local.LoanFields.getFieldsByType
import com.example.prodfinalind.data.local.saveFile
import com.example.prodfinalind.domain.enums.TipsSuggestionType
import com.example.prodfinalind.domain.enums.Currency
import com.example.prodfinalind.domain.enums.LoanType
import com.example.prodfinalind.repository.CurrencyRepository
import com.example.prodfinalind.repository.objects.RetrofitTipClient
import com.example.prodfinalind.repository.SuggestionRepository
import com.example.prodfinalind.repository.objects.RetrofitCurrency
import kotlinx.coroutines.launch
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.set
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

    fun saveData(loanType: LoanType, context: Context, draft: Boolean = false) {
        val allFields = getFieldsByType(loanType)
            .pages.flatMap { it.inputs }.map { it.name }

        val fullDataMap = allFields.associateWith { "" }.toMutableMap()

        formData.forEach { (key, value) -> fullDataMap[key] = value }

        formDataRub.forEach { (key, value) -> fullDataMap[key] = "$value ₽" }
        saveFile(LoanApplicationFile(loanType, fullDataMap), context, draft)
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
        formDataRub.clear()
        formCurrency.clear()
        suggestions.clear()
    }
}