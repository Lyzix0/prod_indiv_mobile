package com.example.prodfinalind.domain

import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prodfinalind.data.remote.SuggestionType
import com.example.prodfinalind.repository.SuggestionRepository
import kotlinx.coroutines.launch

// view model нужен, чтобы сохранить состояние предпросмотра и заполнения заявки
class LoanViewModel : ViewModel() {
    private val repository = SuggestionRepository(RetrofitTipClient.api)

    val formData = mutableStateMapOf<String, String>()

    // хранение подсказок: ключ — название поля (ФИО), значение — текст подсказки
    val suggestions = mutableStateMapOf<String, String?>()

    fun loadSuggestions(query: String, type: SuggestionType, fieldName: String) {
        viewModelScope.launch {
            val result = repository.fetch(type, query)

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