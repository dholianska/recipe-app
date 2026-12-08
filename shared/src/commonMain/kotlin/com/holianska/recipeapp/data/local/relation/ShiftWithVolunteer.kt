package com.holianska.recipeapp.data.local.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import com.holianska.recipeapp.data.local.entity.ShiftEntity
import com.holianska.recipeapp.data.local.entity.VolunteerEntity

data class ShiftWithVolunteer(
    @Embedded val shift: ShiftEntity,
    @Relation(
        parentColumns = ["volunteer_id"],
        entityColumns = ["id"],
    )
    val volunteer: VolunteerEntity?,
)