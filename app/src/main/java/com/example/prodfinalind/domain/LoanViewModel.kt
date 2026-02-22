package com.example.prodfinalind.domain

import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prodfinalind.data.remote.TipsSuggestionType
import com.example.prodfinalind.repository.RetrofitTipClient
import com.example.prodfinalind.repository.SuggestionRepository
import kotlinx.coroutines.launch

// view model нужен, чтобы сохранить состояние предпросмотра и заполнения заявки
class LoanViewModel : ViewModel() {
    private val suggestionRepository = SuggestionRepository(RetrofitTipClient.api)

    val formData = mutableStateMapOf<String, String>()
    val formCurrency = mutableStateMapOf<String, Currency>()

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

    fun clearData() {
        formData.clear()
    }
}