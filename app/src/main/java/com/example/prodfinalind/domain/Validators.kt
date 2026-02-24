package com.example.prodfinalind.domain

import com.example.prodfinalind.domain.enums.ValidationSuggestionType
import com.example.prodfinalind.repository.RemoteValidator
import com.example.prodfinalind.repository.objects.RemoteValidatorClient
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

interface Validator {
    suspend fun validate(line: String): Boolean
    fun showUserMessage(line: String): String
}

class NotEmptyValidator : Validator {
    override suspend fun validate(line: String): Boolean = line.length > 2
    override fun showUserMessage(line: String): String = "Слишком короткий текст"
}

class DigitsOnlyValidator : Validator {
    override suspend fun validate(line: String): Boolean = line.all { it.isDigit() }
    override fun showUserMessage(line: String): String = "Допустимы только цифры"
}

class PhoneNumberValidator : RemoteValidator(RemoteValidatorClient.api) {
    override suspend fun validate(line: String): Boolean {
        val qc = super.fetch(ValidationSuggestionType.PHONE, line)

        return qc == 0 || qc == 7
    }

    override fun showUserMessage(line: String): String = "Неправильно набран номер"
}

class EmailValidator : RemoteValidator(RemoteValidatorClient.api) {
    override suspend fun validate(line: String): Boolean {
        val qc = super.fetch(ValidationSuggestionType.EMAIL, line)
        return qc == 0
    }

    override fun showUserMessage(line: String): String = "Некорректное значение почты"
}

class PassportNumberValidator : RemoteValidator(RemoteValidatorClient.api) {
    override suspend fun validate(line: String): Boolean {
        val qc = super.fetch(ValidationSuggestionType.PASSPORT, line)
        return qc == 0
    }

    override fun showUserMessage(line: String): String = "Неправильный формат или данные"
}

class CarNameValidator : RemoteValidator(RemoteValidatorClient.api) {
    override suspend fun validate(line: String): Boolean {
        val qc = super.fetch(ValidationSuggestionType.CAR, line)
        return qc == 0
    }

    override fun showUserMessage(line: String): String = "Марка или модель не распознаны"
}

class FioValidator : Validator {
    // НАВАЙБКОЖЕНО
    // Регулярное выражение:
    // ^[А-ЯЁ] - начинается с заглавной русской буквы
    // [а-яё]+ - далее строчные русские буквы
    // (-[А-ЯЁ][а-яё]+)* - опционально дефис и вторая часть с большой буквы (для двойных имен)
    private val namePartRegex = Regex("^[А-ЯЁ][а-яё]+(-[А-ЯЁ][а-яё]+)*$")

    override suspend fun validate(line: String): Boolean {
        val parts = line.trim().split(Regex("\\s+")) // Разделяем по пробелам

        // В ФИО должно быть 2 или 3 слова (иногда до 5, если сложные фамилии)
        if (parts.size !in 2..5) return false

        // Каждая часть должна соответствовать регулярке
        return parts.all { it.matches(namePartRegex) }
    }

    override fun showUserMessage(line: String): String {
        val trimmed = line.trim()
        val parts = trimmed.split(Regex("\\s+"))

        if (parts.size < 2) {
            return "Введите как минимум Фамилию и Имя"
        }

        for (part in parts) {
            if (part.any { it.isDigit() }) {
                return "ФИО не может содержать цифры"
            }
            if (!part.matches(Regex("^[А-ЯЁа-яё-]+$"))) {
                return "Используйте только русские буквы"
            }
            if (part.firstOrNull()?.isLowerCase() == true) {
                return "Каждое слово должно начинаться с заглавной буквы"
            }
            if (!part.matches(namePartRegex)) {
                return "Проверьте правильность написания: $part"
            }
        }

        return "Некорректный формат ФИО"
    }
}


class NameValidator : Validator {
    override suspend fun validate(line: String): Boolean {
        val trimmed = line.trim()

        return trimmed.isNotEmpty() && !trimmed.contains(" ")
    }

    override fun showUserMessage(line: String): String =
        "Введите одно слово без пробелов"
}

class CyrrilicValidator : Validator {
    override suspend fun validate(line: String): Boolean {
        val trimmed = line.trim()
            .replace(" ", "")
            .replace("-", "")

        return trimmed.isNotEmpty() &&
                trimmed.matches(Regex("^[А-Яа-яЁё]+$"))
    }

    override fun showUserMessage(line: String): String =
        "Введите текст только на русском языке"
}

class DateValidator : Validator {
    private val formatter = DateTimeFormatter
        .ofPattern("dd.MM.uuuu")
        .withResolverStyle(ResolverStyle.STRICT)

    override suspend fun validate(line: String): Boolean {
        return try {
            LocalDate.parse(line.trim(), formatter)
            true
        } catch (_: Exception) {
            false
        }
    }

    override fun showUserMessage(line: String): String =
        "Введите дату в формате ДД.ММ.ГГГГ"
}

class CodeValidator : Validator {
    private val regex = Regex("^\\d{3}-\\d{3}$")

    override suspend fun validate(line: String): Boolean {
        return line.trim().matches(regex)
    }

    override fun showUserMessage(line: String): String =
        "Введите значение в формате 000-000"
}

class InnValidator : Validator {
    override suspend fun validate(line: String): Boolean {
        val inn = line.trim()

        return inn.matches(Regex("^\\d{10}|\\d{12}$"))
    }

    override fun showUserMessage(line: String): String =
        "Введите корректный ИНН (10 или 12 цифр)"
}

class SnilsValidator : Validator {
    override suspend fun validate(line: String): Boolean {
        val snils = line.replace(Regex("\\D"), "")
        return snils.length == 11
    }

    override fun showUserMessage(line: String): String =
        "Введите СНИЛС из 11 цифр"
}

class PostalCodeValidator : Validator {
    override suspend fun validate(line: String): Boolean {
        val code = line.trim()
        return code.matches(Regex("^\\d{6}$"))
    }

    override fun showUserMessage(line: String): String =
        "Введите корректный почтовый индекс (6 цифр)"
}