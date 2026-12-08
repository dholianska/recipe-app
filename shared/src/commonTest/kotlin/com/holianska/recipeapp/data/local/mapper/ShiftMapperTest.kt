package com.holianska.recipeapp.data.local.mapper

import com.holianska.recipeapp.data.local.entity.ShiftEntity
import com.holianska.recipeapp.domain.shifts.Shift
import kotlin.test.Test
import kotlin.test.assertEquals

class ShiftMapperTest {

    private val shift = Shift(id = 3, title = "Shelter", isCompleted = false, volunteerId = 7)

    @Test
    fun shiftToEntity_copiesFieldsAndSetsSavedAt() {
        assertEquals(
            ShiftEntity(id = 3, title = "Shelter", isCompleted = false, volunteerId = 7, savedAt = 1234),
            shift.toEntity(savedAt = 1234),
        )
    }

    @Test
    fun entityToDomain_dropsSavedAt() {
        val entity = ShiftEntity(id = 3, title = "Shelter", isCompleted = true, volunteerId = 7, savedAt = 99)

        assertEquals(Shift(3, "Shelter", true, 7), entity.toDomain())
    }

    @Test
    fun roundTrip_keepsShiftIntact() {
        assertEquals(shift, shift.toEntity(savedAt = 1).toDomain())
    }

    @Test
    fun toVolunteerEntity_derivesNameAndColor() {
        val volunteer = shift.toVolunteerEntity()

        assertEquals(7, volunteer.id)
        assertEquals("Volunteer #7", volunteer.name)
        assertEquals(2, volunteer.colorIndex) // 7 mod 5
    }

    @Test
    fun toVolunteerEntity_colorIndexWrapsAroundPalette() {
        val colors = listOf(0, 4, 5, 12).map { shift.copy(volunteerId = it).toVolunteerEntity().colorIndex }

        assertEquals(listOf(0, 4, 0, 2), colors)
    }
}