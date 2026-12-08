package com.holianska.recipeapp.data.local.mapper

import com.holianska.recipeapp.data.local.entity.ShiftEntity
import com.holianska.recipeapp.domain.shifts.Shift

fun ShiftEntity.toDomain() = Shift(
    id = id,
    title = title,
    isCompleted = isCompleted,
    volunteerId = volunteerId,
)

fun Shift.toEntity() = ShiftEntity(
    id = id,
    title = title,
    isCompleted = isCompleted,
    volunteerId = volunteerId,
)