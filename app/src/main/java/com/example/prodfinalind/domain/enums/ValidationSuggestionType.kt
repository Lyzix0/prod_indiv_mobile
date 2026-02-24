package com.example.prodfinalind.domain.enums

enum class ValidationSuggestionType(val path: String) {
    PHONE("phone"),
    EMAIL("email"),
    PASSPORT("passport"), // серия и номер паспорта
    CAR("vehicle") // модель авто
}