package com.example.prodfinalind.data

// тип подсказки (нужно для loanItem)
enum class SuggestionType(val path: String) {
    FIO("fio"),
    EMAIL("email"),
    ADDRESS("address"),
    PARTY("party"), // компании
    NONE("")
}