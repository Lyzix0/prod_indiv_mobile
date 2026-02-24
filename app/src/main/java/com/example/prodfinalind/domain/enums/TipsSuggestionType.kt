package com.example.prodfinalind.domain.enums

// тип подсказки (нужно для loanItem)
enum class TipsSuggestionType(val path: String) {
    FIO("fio"),
    EMAIL("email"),
    ADDRESS("address"),
    PARTY("party"), // компании
    PASSPORT_ADDRESS("fms_unit"), // кем выдан паспорт
    NONE("")
}