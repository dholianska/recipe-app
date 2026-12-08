package com.holianska.recipeapp.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

// збережена зміна, сейвд_ет в міграції
@Entity(
    tableName = "shifts",
    foreignKeys = [
        ForeignKey(
            entity = VolunteerEntity::class,
            parentColumns = ["id"],
            childColumns = ["volunteer_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    // стовпець зовнішнього ключа завжди індексуємо
    indices = [Index(value = ["volunteer_id"])],
)
data class ShiftEntity(
    // id приходить з API, тому autoGenerate не потрібен
    @PrimaryKey
    val id: Int,

    @ColumnInfo(name = "name")
    val title: String,

    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean,

    @ColumnInfo(name = "volunteer_id")
    val volunteerId: Int,

    @ColumnInfo(name = "saved_at", defaultValue = "0")
    val savedAt: Long = 0,
)