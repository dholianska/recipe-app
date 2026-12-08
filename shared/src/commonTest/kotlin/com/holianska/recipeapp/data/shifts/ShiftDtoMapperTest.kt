package com.holianska.recipeapp.data.shifts

import com.holianska.recipeapp.data.shifts.model.ShiftDto
import com.holianska.recipeapp.domain.shifts.Shift
import kotlin.test.Test
import kotlin.test.assertEquals

class ShiftDtoMapperTest {

    @Test
    fun mapsJsonFieldsToDomainFields() {
        val dto = ShiftDto(id = 5, todo = "Park clean-up", completed = true, userId = 9)

        assertEquals(
            Shift(id = 5, title = "Park clean-up", isCompleted = true, volunteerId = 9),
            dto.toDomain(),
        )
    }

    @Test
    fun keepsNotCompletedFlag() {
        val shift = ShiftDto(id = 1, todo = "Food bank", completed = false, userId = 2).toDomain()

        assertEquals(false, shift.isCompleted)
    }
}