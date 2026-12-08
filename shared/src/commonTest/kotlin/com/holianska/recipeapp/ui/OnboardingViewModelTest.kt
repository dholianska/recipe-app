package com.holianska.recipeapp.ui

import com.holianska.recipeapp.domain.usecase.SetOnboardingCompletedUseCase
import com.holianska.recipeapp.ui.onboarding.OnboardingEffect
import com.holianska.recipeapp.ui.onboarding.OnboardingIntent
import com.holianska.recipeapp.ui.onboarding.OnboardingViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class OnboardingViewModelTest : ViewModelTest() {

    private val onboarding = FakeOnboardingRepository()

    private fun createViewModel() = OnboardingViewModel(SetOnboardingCompletedUseCase(onboarding))

    @Test
    fun next_movesToNextPage() = runTest {
        val viewModel = createViewModel()

        viewModel.onIntent(OnboardingIntent.Next)

        assertEquals(1, viewModel.state.value.currentPage)
        assertFalse(onboarding.completed)
    }

    @Test
    fun nextOnLastPage_finishesOnboarding() = runTest {
        val viewModel = createViewModel()
        repeat(2) { viewModel.onIntent(OnboardingIntent.Next) }
        assertTrue(viewModel.state.value.isLastPage)

        viewModel.onIntent(OnboardingIntent.Next)

        assertEquals(OnboardingEffect.Finished, viewModel.effects.first())
        assertTrue(onboarding.completed)
    }

    @Test
    fun skip_finishesImmediately() = runTest {
        val viewModel = createViewModel()

        viewModel.onIntent(OnboardingIntent.Skip)

        assertEquals(OnboardingEffect.Finished, viewModel.effects.first())
        assertTrue(onboarding.completed)
    }
}