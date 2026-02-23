package com.example.prodfinalind.data.remote

enum class ValidationSuggestionType(val path: String) {
    PHONE("phone"),
    EMAIL("email"),
    PASSPORT("passport"), // серия и номер паспорта
    CAR("vehicle") // модель авто
}
