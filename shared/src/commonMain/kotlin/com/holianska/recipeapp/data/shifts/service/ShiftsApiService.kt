package com.holianska.recipeapp.data.shifts.service

import com.holianska.recipeapp.data.network.ApiConfig
import com.holianska.recipeapp.data.network.AuthorizedApiClient
import com.holianska.recipeapp.data.network.bodyOrThrow
import com.holianska.recipeapp.data.shifts.model.ShiftsResponse

interface ShiftsApiService {
    suspend fun getShifts(limit: Int, skip: Int): ShiftsResponse
}

class AppShiftsApiService(private val client: AuthorizedApiClient) : ShiftsApiService {
    override suspend fun getShifts(limit: Int, skip: Int): ShiftsResponse =
        client.get("${ApiConfig.BASE_URL}/todos?limit=$limit&skip=$skip").bodyOrThrow()
}