package com.holianska.recipeapp.data.shifts

import co.touchlab.kermit.Logger
import com.holianska.recipeapp.data.shifts.model.ShiftDto
import com.holianska.recipeapp.data.shifts.service.ShiftsApiService
import com.holianska.recipeapp.domain.shifts.Shift
import com.holianska.recipeapp.domain.shifts.ShiftsPage
import com.holianska.recipeapp.domain.shifts.ShiftsRepository
import kotlin.coroutines.cancellation.CancellationException

class AppShiftsRepository(private val api: ShiftsApiService) : ShiftsRepository {

    override suspend fun getShifts(limit: Int, skip: Int): Result<ShiftsPage> =
        try {
            val response = api.getShifts(limit = limit, skip = skip)
            Result.success(
                ShiftsPage(
                    items = response.todos.map { it.toDomain() },
                    total = response.total,
                    // скільки елементів ми вже отримали, враховуючи цю сторінку
                    hasMore = response.skip + response.todos.size < response.total,
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e(tag = "Shifts", throwable = e) { "Failed to load shifts page" }
            Result.failure(e)
        }
}

internal fun ShiftDto.toDomain() = Shift(
    id = id,
    title = todo,
    isCompleted = completed,
    volunteerId = userId,
)