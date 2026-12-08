package com.holianska.recipeapp.domain.usecase

import com.holianska.recipeapp.domain.shifts.SavedShiftsRepository
import com.holianska.recipeapp.domain.shifts.Shift

class ToggleSavedShiftUseCase(private val repository: SavedShiftsRepository) {
    suspend operator fun invoke(shift: Shift) = repository.toggleSaved(shift)
}