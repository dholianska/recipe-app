package com.holianska.recipeapp.ui

import com.holianska.recipeapp.domain.profile.UserResult
import com.holianska.recipeapp.domain.shifts.Shift
import com.holianska.recipeapp.domain.usecase.GetCurrentUserUseCase
import com.holianska.recipeapp.domain.usecase.GetShiftsPageUseCase
import com.holianska.recipeapp.domain.usecase.LogoutUseCase
import com.holianska.recipeapp.domain.usecase.ObserveSavedShiftIdsUseCase
import com.holianska.recipeapp.domain.usecase.SetOnboardingCompletedUseCase
import com.holianska.recipeapp.domain.usecase.ToggleSavedShiftUseCase
import com.holianska.recipeapp.ui.home.HomeEffect
import com.holianska.recipeapp.ui.home.HomeIntent
import com.holianska.recipeapp.ui.home.HomeViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

class HomeViewModelTest : ViewModelTest() {

    private val profile = FakeProfileRepository()
    private val auth = FakeAuthRepository()
    private val onboarding = FakeOnboardingRepository()
    private val saved = FakeSavedShiftsRepository()
    private val shift = Shift(id = 1, title = "Park clean-up", isCompleted = false, volunteerId = 7)

    private fun createViewModel() = HomeViewModel(
        getCurrentUser = GetCurrentUserUseCase(profile),
        logout = LogoutUseCase(auth),
        setOnboardingCompleted = SetOnboardingCompletedUseCase(onboarding),
        getShiftsPage = GetShiftsPageUseCase(FakeShiftsRepository()),
        observeSavedShiftIds = ObserveSavedShiftIdsUseCase(saved),
        toggleSavedShift = ToggleSavedShiftUseCase(saved),
    )

    @Test
    fun loadsCurrentUserOnStart() = runTest {
        val state = createViewModel().state.value

        assertFalse(state.isLoading)
        assertEquals("Emily", state.user?.firstName)
    }

    @Test
    fun unauthorizedUser_isSignedOutAndSentToAuth() = runTest {
        profile.result = UserResult.Unauthorized

        val viewModel = createViewModel()

        assertEquals(HomeEffect.NavigateToAuth, viewModel.effects.first())
        assertEquals(1, auth.logoutCalls)
    }

    @Test
    fun loadFailure_canBeRetried() = runTest {
        profile.result = UserResult.Failure
        val viewModel = createViewModel()
        assertTrue(viewModel.state.value.loadFailed)

        profile.result = FakeProfileRepository().result
        viewModel.onIntent(HomeIntent.Retry)

        assertFalse(viewModel.state.value.loadFailed)
        assertNotNull(viewModel.state.value.user)
    }

    @Test
    fun resetOnboarding_signsOutAndClearsFlag() = runTest {
        onboarding.completed = true
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.ResetOnboarding)

        assertEquals(HomeEffect.NavigateToOnboarding, viewModel.effects.first())
        assertFalse(onboarding.completed)
        assertEquals(1, auth.logoutCalls)
    }

    @Test
    fun toggleSaved_updatesSavedIds() = runTest {
        val viewModel = createViewModel()
        collectSavedIds(viewModel)

        viewModel.onToggleSaved(shift)
        assertEquals(setOf(1), viewModel.savedIds.value)

        viewModel.onToggleSaved(shift)
        assertTrue(viewModel.savedIds.value.isEmpty())
    }

    private fun TestScope.collectSavedIds(viewModel: HomeViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.savedIds.collect {} }
    }
}