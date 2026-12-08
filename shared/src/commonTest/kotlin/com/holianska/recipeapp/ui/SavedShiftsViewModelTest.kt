package com.holianska.recipeapp.ui

import com.holianska.recipeapp.domain.shifts.Shift
import com.holianska.recipeapp.domain.usecase.ObserveSavedShiftsUseCase
import com.holianska.recipeapp.domain.usecase.ObserveSavedVolunteersCountUseCase
import com.holianska.recipeapp.domain.usecase.ToggleSavedShiftUseCase
import com.holianska.recipeapp.ui.saved.SavedShiftsViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

class SavedShiftsViewModelTest : ViewModelTest() {

    private val repository = FakeSavedShiftsRepository()
    private val first = Shift(id = 1, title = "Park clean-up", isCompleted = false, volunteerId = 7)
    private val second = Shift(id = 2, title = "Food bank", isCompleted = true, volunteerId = 7)
    private val third = Shift(id = 3, title = "Shelter", isCompleted = false, volunteerId = 9)

    private fun TestScope.createViewModel(): SavedShiftsViewModel {
        val viewModel = SavedShiftsViewModel(
            observeSavedShifts = ObserveSavedShiftsUseCase(repository),
            observeSavedVolunteersCount = ObserveSavedVolunteersCountUseCase(repository),
            toggleSavedShift = ToggleSavedShiftUseCase(repository),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
        return viewModel
    }

    @Test
    fun startsEmpty() = runTest {
        val state = createViewModel().state.value

        assertTrue(state.shifts.isEmpty())
        assertEquals(0, state.volunteersCount)
    }

    @Test
    fun showsSavedShiftsAndCountsDistinctVolunteers() = runTest {
        val viewModel = createViewModel()

        viewModel.onToggleSaved(first)
        viewModel.onToggleSaved(second)
        viewModel.onToggleSaved(third)

        assertEquals(listOf(1, 2, 3), viewModel.state.value.shifts.map { it.id })
        assertEquals(2, viewModel.state.value.volunteersCount) // волонтери 7 і 9
    }

    @Test
    fun secondToggleRemovesShift() = runTest {
        val viewModel = createViewModel()

        viewModel.onToggleSaved(first)
        viewModel.onToggleSaved(first)

        assertTrue(viewModel.state.value.shifts.isEmpty())
    }
}