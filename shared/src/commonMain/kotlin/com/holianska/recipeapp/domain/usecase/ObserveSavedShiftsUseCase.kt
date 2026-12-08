package com.holianska.recipeapp.domain.usecase

import com.holianska.recipeapp.domain.shifts.SavedShiftsRepository
import com.holianska.recipeapp.domain.shifts.Shift
import kotlinx.coroutines.flow.Flow

class ObserveSavedShiftsUseCase(private val repository: SavedShiftsRepository) {
    operator fun invoke(): Flow<List<Shift>> = repository.observeSavedShifts()
}