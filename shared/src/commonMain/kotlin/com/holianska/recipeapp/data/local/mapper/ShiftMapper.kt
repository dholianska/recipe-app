package com.holianska.recipeapp.data.local.mapper

import com.holianska.recipeapp.data.local.entity.ShiftEntity
import com.holianska.recipeapp.domain.shifts.Shift
import com.holianska.recipeapp.data.local.entity.VolunteerEntity

fun ShiftEntity.toDomain() = Shift(
    id = id,
    title = title,
    isCompleted = isCompleted,
    volunteerId = volunteerId,
)

fun Shift.toEntity(savedAt: Long) = ShiftEntity(
    id = id,
    title = title,
    isCompleted = isCompleted,
    volunteerId = volunteerId,
    savedAt = savedAt,
)

fun Shift.toVolunteerEntity() = VolunteerEntity(
    id = volunteerId,
    name = "Volunteer #$volunteerId",
    colorIndex = volunteerId.mod(5),
)