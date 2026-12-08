package com.holianska.recipeapp.ui

import com.holianska.recipeapp.domain.usecase.IsAuthorizedUseCase
import com.holianska.recipeapp.domain.usecase.IsOnboardingCompletedUseCase
import com.holianska.recipeapp.navigation.Route
import com.holianska.recipeapp.ui.main.MainViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class MainViewModelTest : ViewModelTest() {

    private val auth = FakeAuthRepository()
    private val onboarding = FakeOnboardingRepository()

    private fun createViewModel() = MainViewModel(
        isOnboardingCompleted = IsOnboardingCompletedUseCase(onboarding),
        isAuthorized = IsAuthorizedUseCase(auth),
    )

    @Test
    fun authorizedUser_startsOnHome() = runTest {
        auth.authorized = true

        assertEquals(Route.Home, createViewModel().state.value.startRoute)
    }

    @Test
    fun notAuthorizedButOnboarded_startsOnAuth() = runTest {
        onboarding.completed = true

        assertEquals(Route.Auth, createViewModel().state.value.startRoute)
    }

    @Test
    fun freshInstall_startsOnOnboarding() = runTest {
        assertEquals(Route.Onboarding, createViewModel().state.value.startRoute)
    }
}