package com.holianska.recipeapp.domain.usecase

import com.holianska.recipeapp.domain.shifts.ShiftsPage
import com.holianska.recipeapp.domain.shifts.ShiftsRepository

class GetShiftsPageUseCase(private val repository: ShiftsRepository) {
    suspend operator fun invoke(limit: Int, skip: Int): Result<ShiftsPage> =
        repository.getShifts(limit = limit, skip = skip)
}