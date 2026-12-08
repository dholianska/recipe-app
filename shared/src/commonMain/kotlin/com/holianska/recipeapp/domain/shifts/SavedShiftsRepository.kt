package com.holianska.recipeapp.domain.shifts

import kotlinx.coroutines.flow.Flow

interface SavedShiftsRepository {
    fun observeSavedShifts(): Flow<List<Shift>>
    fun observeSavedIds(): Flow<Set<Int>>
    fun observeSavedVolunteersCount(): Flow<Int>

    /** Збережена: видаляє зі збережених. Не збережена: зберігає. */
    suspend fun toggleSaved(shift: Shift)
}