package com.example.prodfinalind

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.ui.pages.loans.LoansPage
import org.junit.Rule
import org.junit.Test

class LoansScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testLoansPage_IsDisplayed() {
        // Запускаем экран
        composeTestRule.setContent {
            LoansPage(onOpen = {})
        }

        // 1. Проверяем, что заголовок отображается
        composeTestRule.onNodeWithText("Кредиты").assertIsDisplayed()

        // 2. Проверяем, что конкретный тип кредита есть в списке
        composeTestRule.onNodeWithText("Потребительский").assertIsDisplayed()
    }

    @Test
    fun testClickOnLoan_TriggersNavigation() {
        var selectedType: LoanType? = null

        composeTestRule.setContent {
            LoansPage(onOpen = { type ->
                selectedType = type
            })
        }

        // Находим карточку потребительского кредита и кликаем
        // Можно искать по тексту, если нет тега
        composeTestRule.onNodeWithText("Потребительский").performClick()

        // Проверяем, что callback сработал с правильным типом
        assert(selectedType == LoanType.CONSUMER)
    }

    @Test
    fun testScrollDown_ToSeeAllLoans() {
        composeTestRule.setContent {
            LoansPage(onOpen = {})
        }
    }
}