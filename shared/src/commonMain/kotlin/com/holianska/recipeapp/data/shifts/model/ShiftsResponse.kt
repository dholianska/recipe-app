package com.holianska.recipeapp.data.shifts.model

import kotlinx.serialization.Serializable

@Serializable
data class ShiftsResponse(
    val todos: List<ShiftDto>,
    val total: Int,
    val skip: Int,
    val limit: Int,
)

@Serializable
data class ShiftDto(
    val id: Int,
    val todo: String,
    val completed: Boolean,
    val userId: Int,
)