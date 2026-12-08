package com.holianska.recipeapp.data.shifts

import com.holianska.recipeapp.data.local.dao.ShiftDao
import com.holianska.recipeapp.data.local.dao.VolunteerDao
import com.holianska.recipeapp.data.local.entity.VolunteerEntity
import com.holianska.recipeapp.data.local.mapper.toDomain
import com.holianska.recipeapp.data.local.mapper.toEntity
import com.holianska.recipeapp.domain.shifts.SavedShiftsRepository
import com.holianska.recipeapp.domain.shifts.Shift
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import com.holianska.recipeapp.data.local.mapper.toVolunteerEntity

@OptIn(kotlin.time.ExperimentalTime::class)
class RoomSavedShiftsRepository(
    private val volunteerDao: VolunteerDao,
    private val shiftDao: ShiftDao,
) : SavedShiftsRepository {

    // 1:1, зміна разом з волонтером
    override fun observeSavedShifts(): Flow<List<Shift>> =
        shiftDao.observeShiftsWithVolunteer()
            .map { list -> list.map { it.shift.toDomain() } }

    override fun observeSavedIds(): Flow<Set<Int>> =
        shiftDao.observeIds().map { it.toSet() }

    // 1:N, рахуємо волонтерів, у яких є хоч одна збережена зміна
    override fun observeSavedVolunteersCount(): Flow<Int> =
        volunteerDao.observeVolunteersWithShifts()
            .map { list -> list.count { it.shifts.isNotEmpty() } }

    override suspend fun toggleSaved(shift: Shift) {
        shiftDao.toggle(
            shift.toVolunteerEntity(),
            shift.toEntity(savedAt = Clock.System.now().toEpochMilliseconds()),
        )
    }
}