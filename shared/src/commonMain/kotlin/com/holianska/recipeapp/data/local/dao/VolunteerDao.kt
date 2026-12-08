package com.holianska.recipeapp.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.holianska.recipeapp.data.local.entity.VolunteerEntity
import kotlinx.coroutines.flow.Flow
import androidx.room3.Transaction
import com.holianska.recipeapp.data.local.relation.VolunteerWithShifts

@Dao
interface VolunteerDao {

    // IGNORE: якщо волонтер уже є, нічого не робимо (поверне -1)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(volunteer: VolunteerEntity): Long

    @Delete
    suspend fun delete(volunteer: VolunteerEntity): Int

    @Query("SELECT * FROM volunteers ORDER BY id")
    fun observeAll(): Flow<List<VolunteerEntity>>

    @Transaction
    @Query("SELECT * FROM volunteers ORDER BY id")
    fun observeVolunteersWithShifts(): Flow<List<VolunteerWithShifts>>
}