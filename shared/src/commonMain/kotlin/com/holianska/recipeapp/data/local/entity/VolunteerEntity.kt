package com.holianska.recipeapp.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "volunteers")
data class VolunteerEntity(
    @PrimaryKey
    val id: Int,

    val name: String,

    @ColumnInfo(name = "color_index")
    val colorIndex: Int,
)