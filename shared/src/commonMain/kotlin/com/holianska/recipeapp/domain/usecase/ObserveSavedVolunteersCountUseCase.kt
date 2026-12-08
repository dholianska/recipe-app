package com.holianska.recipeapp.domain.usecase

import com.holianska.recipeapp.domain.shifts.SavedShiftsRepository
import kotlinx.coroutines.flow.Flow

class ObserveSavedVolunteersCountUseCase(private val repository: SavedShiftsRepository) {
    operator fun invoke(): Flow<Int> = repository.observeSavedVolunteersCount()
}