package com.holianska.recipeapp.ui

import com.holianska.recipeapp.domain.PasswordError
import com.holianska.recipeapp.domain.UsernameError
import com.holianska.recipeapp.domain.auth.LoginError
import com.holianska.recipeapp.domain.auth.LoginResult
import com.holianska.recipeapp.domain.usecase.LoginUseCase
import com.holianska.recipeapp.domain.usecase.ValidatePasswordUseCase
import com.holianska.recipeapp.domain.usecase.ValidateUsernameUseCase
import com.holianska.recipeapp.ui.auth.AuthEffect
import com.holianska.recipeapp.ui.auth.AuthIntent
import com.holianska.recipeapp.ui.auth.AuthViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class AuthViewModelTest : ViewModelTest() {

    private val auth = FakeAuthRepository()

    private fun createViewModel() = AuthViewModel(
        validateUsername = ValidateUsernameUseCase(),
        validatePassword = ValidatePasswordUseCase(),
        login = LoginUseCase(auth),
    )

    private fun AuthViewModel.fill(username: String, password: String) {
        onIntent(AuthIntent.UsernameChanged(username))
        onIntent(AuthIntent.PasswordChanged(password))
    }

    @Test
    fun emptyUsername_showsErrorAndDoesNotCallLogin() = runTest {
        val viewModel = createViewModel()
        viewModel.fill(username = "", password = "emilyspass")

        viewModel.onIntent(AuthIntent.SignIn)

        assertEquals(UsernameError.Empty, viewModel.state.value.usernameError)
        assertEquals(0, auth.loginCalls)
    }

    @Test
    fun shortPassword_showsError() = runTest {
        val viewModel = createViewModel()
        viewModel.fill(username = "emilys", password = "123")

        viewModel.onIntent(AuthIntent.SignIn)

        assertEquals(PasswordError.TooShort, viewModel.state.value.passwordError)
        assertEquals(0, auth.loginCalls)
    }

    @Test
    fun typingClearsPreviousError() = runTest {
        val viewModel = createViewModel()
        viewModel.onIntent(AuthIntent.SignIn)

        viewModel.onIntent(AuthIntent.UsernameChanged("e"))

        assertEquals(null, viewModel.state.value.usernameError)
    }

    @Test
    fun successfulLogin_emitsSignedIn() = runTest {
        val viewModel = createViewModel()
        viewModel.fill(username = "emilys", password = "emilyspass")

        viewModel.onIntent(AuthIntent.SignIn)

        assertEquals(AuthEffect.SignedIn, viewModel.effects.first())
        assertEquals(1, auth.loginCalls)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun wrongCredentials_emitsErrorEffect() = runTest {
        auth.loginResult = LoginResult.Failure(LoginError.InvalidCredentials)
        val viewModel = createViewModel()
        viewModel.fill(username = "emilys", password = "wrongpass")

        viewModel.onIntent(AuthIntent.SignIn)

        assertEquals(AuthEffect.ShowError(LoginError.InvalidCredentials), viewModel.effects.first())
        assertFalse(viewModel.state.value.isLoading)
    }
}