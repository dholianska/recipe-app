package com.holianska.recipeapp.data.local.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import com.holianska.recipeapp.data.local.entity.ShiftEntity
import com.holianska.recipeapp.data.local.entity.VolunteerEntity

data class VolunteerWithShifts(
    @Embedded val volunteer: VolunteerEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["volunteer_id"],
    )
    val shifts: List<ShiftEntity>,
)