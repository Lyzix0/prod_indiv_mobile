package com.example.prodfinalind.domain

import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel

// view model нужен, чтобы сохранить состояние предпросмотра и заполнения заявки
class LoanViewModel : ViewModel() {
    val formData = mutableStateMapOf<String, String>()

    fun clearData() {
        formData.clear()
    }
}