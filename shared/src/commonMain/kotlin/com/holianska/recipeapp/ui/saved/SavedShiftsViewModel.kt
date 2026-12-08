package com.holianska.recipeapp.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.holianska.recipeapp.domain.shifts.Shift
import com.holianska.recipeapp.domain.usecase.ObserveSavedShiftsUseCase
import com.holianska.recipeapp.domain.usecase.ObserveSavedVolunteersCountUseCase
import com.holianska.recipeapp.domain.usecase.ToggleSavedShiftUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SavedShiftsState(
    val shifts: List<Shift> = emptyList(),
    val volunteersCount: Int = 0,
)

class SavedShiftsViewModel(
    observeSavedShifts: ObserveSavedShiftsUseCase,
    observeSavedVolunteersCount: ObserveSavedVolunteersCountUseCase,
    private val toggleSavedShift: ToggleSavedShiftUseCase,
) : ViewModel() {

    val state: StateFlow<SavedShiftsState> = combine(
        observeSavedShifts(),
        observeSavedVolunteersCount(),
    ) { shifts, count -> SavedShiftsState(shifts, count) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SavedShiftsState())

    fun onToggleSaved(shift: Shift) {
        viewModelScope.launch { toggleSavedShift(shift) }
    }
}