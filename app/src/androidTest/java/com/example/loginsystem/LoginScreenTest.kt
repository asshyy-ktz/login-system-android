package com.example.loginsystem

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.loginsystem.core.ui.theme.LoginSystemTheme
import com.example.loginsystem.domain.usecase.GoogleSignInUseCase
import com.example.loginsystem.domain.usecase.LoginUseCase
import com.example.loginsystem.presentation.login.LoginScreen
import com.example.loginsystem.presentation.login.LoginViewModel
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun setLoginScreen(): LoginViewModel {
        val viewModel = LoginViewModel(
            loginUseCase = mockk<LoginUseCase>(relaxed = true),
            googleSignInUseCase = mockk<GoogleSignInUseCase>(relaxed = true),
        )
        composeRule.setContent {
            LoginSystemTheme {
                LoginScreen(
                    onNavigateHome = {},
                    onNavigateRegister = {},
                    onNavigateForgotPassword = {},
                    viewModel = viewModel,
                )
            }
        }
        return viewModel
    }

    @Test
    fun submittingEmptyForm_showsValidationErrors() {
        setLoginScreen()

        composeRule.onNodeWithText("Sign in").performClick()

        composeRule.onNodeWithText("Email is required").assertIsDisplayed()
        composeRule.onNodeWithText("Password is required").assertIsDisplayed()
    }

    @Test
    fun invalidEmail_showsEmailError() {
        setLoginScreen()

        composeRule.onNodeWithText("Email").performTextInput("not-an-email")
        composeRule.onNodeWithText("Password").performTextInput("password1")
        composeRule.onNodeWithText("Sign in").performClick()

        composeRule.onNodeWithText("Enter a valid email address").assertIsDisplayed()
    }

    @Test
    fun forgotPasswordButton_isDisplayed() {
        setLoginScreen()
        composeRule.onNodeWithText("Forgot password?").assertIsDisplayed()
    }
}
