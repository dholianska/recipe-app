package com.holianska.recipeapp.domain.shifts

/** одна зміна */
data class Shift(
    val id: Int,
    val title: String,
    val isCompleted: Boolean,
    val volunteerId: Int,
)

/** одна сторінка змін + ознака, чи є за нею ще дані */
data class ShiftsPage(
    val items: List<Shift>,
    val total: Int,
    val hasMore: Boolean,
)

interface ShiftsRepository {
    suspend fun getShifts(limit: Int, skip: Int): Result<ShiftsPage>
}