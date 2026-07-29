package com.darkprince.vpn.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.darkprince.vpn.ui.theme.DarkPrinceTheme
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginScreen_showsEmailAndPasswordFields() {
        composeTestRule.setContent {
            DarkPrinceTheme {
                LoginScreen(
                    onEmailLogin = {},
                    onTelegramLogin = {},
                    onNavigateToRegister = {}
                )
            }
        }

        // Проверяем, что поля отображаются
        composeTestRule.onNodeWithText("Email").assertIsDisplayed()
        composeTestRule.onNodeWithText("Пароль").assertIsDisplayed()
    }

    @Test
    fun loginButton_disabledWhenFieldsEmpty() {
        composeTestRule.setContent {
            DarkPrinceTheme {
                LoginScreen(
                    onEmailLogin = {},
                    onTelegramLogin = {},
                    onNavigateToRegister = {}
                )
            }
        }

        // Кнопка "Войти" должна быть неактивна при пустых полях
        composeTestRule.onNodeWithText("Войти")
            .assertIsNotEnabled()
    }

    @Test
    fun loginButton_enabledWhenFieldsFilled() {
        composeTestRule.setContent {
            DarkPrinceTheme {
                LoginScreen(
                    onEmailLogin = {},
                    onTelegramLogin = {},
                    onNavigateToRegister = {}
                )
            }
        }

        // Заполняем поля
        composeTestRule.onNodeWithContentDescription("Email")
            .performTextInput("user@mail.com")
        composeTestRule.onNodeWithContentDescription("Пароль")
            .performTextInput("password123")

        // Кнопка должна стать активной
        composeTestRule.onNodeWithText("Войти")
            .assertIsEnabled()
    }

    @Test
    fun telegramLoginButton_showsTelegramIcon() {
        composeTestRule.setContent {
            DarkPrinceTheme {
                LoginScreen(
                    onEmailLogin = {},
                    onTelegramLogin = {},
                    onNavigateToRegister = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Войти через Telegram")
            .assertIsDisplayed()
    }
}