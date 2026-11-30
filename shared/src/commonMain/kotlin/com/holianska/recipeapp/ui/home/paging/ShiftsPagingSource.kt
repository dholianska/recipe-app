package com.holianska.recipeapp.ui.home.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.holianska.recipeapp.domain.shifts.Shift
import com.holianska.recipeapp.domain.usecase.GetShiftsPageUseCase

class ShiftsPagingSource(
    private val getShiftsPage: GetShiftsPageUseCase,
) : PagingSource<Int, Shift>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Shift> {
        val skip = params.key ?: 0

        return getShiftsPage(limit = params.loadSize, skip = skip).fold(
            onSuccess = { page ->
                LoadResult.Page(
                    data = page.items,
                    prevKey = null, // назад не гортаємо, лише дозавантажуємо вниз
                    nextKey = if (page.hasMore) skip + page.items.size else null,
                )
            },
            onFailure = { error -> LoadResult.Error(error) },
        )
    }

    override fun getRefreshKey(state: PagingState<Int, Shift>): Int? = null
}