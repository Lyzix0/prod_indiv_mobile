package com.example.prodfinalind.repository

interface Validator {
    fun validate(line: String): Boolean
}

class NotEmptyValidator : Validator {
    override fun validate(line: String): Boolean {
        return line.length > 2
    }
}