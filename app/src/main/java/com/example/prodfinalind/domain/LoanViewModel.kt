package com.example.prodfinalind.domain

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prodfinalind.data.SuggestionType
import com.example.prodfinalind.repository.SuggestionRepository
import kotlinx.coroutines.launch

// view model нужен, чтобы сохранить состояние предпросмотра и заполнения заявки
class LoanViewModel : ViewModel() {
    private val repository = SuggestionRepository(RetrofitTipClient.api)

    val formData = mutableStateMapOf<String, String>()
    var suggestion by mutableStateOf<String?>(null)

    fun loadSuggestions(query: String, type: SuggestionType) {
        viewModelScope.launch {
            val result = repository.fetch(type, query)
            suggestion = if (result != query) {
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