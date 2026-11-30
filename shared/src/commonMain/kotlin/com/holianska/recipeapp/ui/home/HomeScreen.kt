package com.holianska.recipeapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.unit.dp
import androidx.paging.compose.collectAsLazyPagingItems
import com.holianska.recipeapp.ui.common.isTwoPaneLayout
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun HomeScreen(
    onNavigateToAuth: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val shifts = viewModel.shifts.collectAsLazyPagingItems()

    // Позиція прокручування живе тут, вище за панелі, тому не губиться,
    // коли список ховається під час перегляду деталей
    val listState = rememberLazyListState()

    // Вибрана зміна: зберігаємо лише id, він переживає поворот екрана
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    val isTwoPane = isTwoPaneLayout()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                HomeEffect.NavigateToAuth -> onNavigateToAuth()
                HomeEffect.NavigateToOnboarding -> onNavigateToOnboarding()
            }
        }
    }

    // Саму зміну шукаємо за id серед уже завантажених елементів
    val selectedShift = selectedId?.let { id ->
        shifts.itemSnapshotList.firstOrNull { it?.id == id }
    }

    // На вузькому екрані системна «назад» закриває деталі й повертає до списку
    BackHandler(enabled = !isTwoPane && selectedId != null) {
        selectedId = null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeContentPadding(),
    ) {
        when {
            // Широкий екран (альбомна орієнтація, планшет): список і деталі поруч
            isTwoPane -> Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                ShiftsListPane(
                    state = state,
                    shifts = shifts,
                    listState = listState,
                    selectedId = selectedId,
                    onShiftClick = { selectedId = it.id },
                    onRefresh = { shifts.refresh() },
                    onIntent = viewModel::onIntent,
                    modifier = Modifier.weight(0.42f),
                )
                ShiftDetailPane(
                    shift = selectedShift,
                    showBack = false,
                    onBack = {},
                    modifier = Modifier.weight(0.58f),
                )
            }

            // Вузький екран, зміну вибрано: тільки деталі
            selectedId != null -> ShiftDetailPane(
                shift = selectedShift,
                showBack = true,
                onBack = { selectedId = null },
            )

            // Вузький екран, зміну не вибрано: тільки список
            else -> ShiftsListPane(
                state = state,
                shifts = shifts,
                listState = listState,
                selectedId = null,
                onShiftClick = { selectedId = it.id },
                onRefresh = { shifts.refresh() },
                onIntent = viewModel::onIntent,
            )
        }
    }
}