package com.holianska.recipeapp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.holianska.recipeapp.domain.shifts.Shift
import org.jetbrains.compose.resources.stringResource
import recipeapp.shared.generated.resources.*
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun ShiftsListPane(
    state: HomeState,
    shifts: LazyPagingItems<Shift>,
    listState: LazyListState,
    selectedId: Int?,
    savedIds: Set<Int>,
    onShiftClick: (Shift) -> Unit,
    onToggleSaved: (Shift) -> Unit,
    onRefresh: () -> Unit,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HomeHeader(state = state, onRefresh = onRefresh, onIntent = onIntent)
        ShiftsList(
            shifts = shifts,
            listState = listState,
            selectedId = selectedId,
            savedIds = savedIds,
            onShiftClick = onShiftClick,
            onToggleSaved = onToggleSaved,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        )
    }
}

@Composable
private fun HomeHeader(
    state: HomeState,
    onRefresh: () -> Unit,
    onIntent: (HomeIntent) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.secondaryContainer,
                        ),
                    ),
                )
                .padding(start = 20.dp, top = 16.dp, bottom = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(Res.string.home_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                when {
                    state.user != null -> Text(
                        text = stringResource(Res.string.home_greeting, state.user.displayName),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    state.loadFailed -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(Res.string.home_load_error),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { onIntent(HomeIntent.Retry) }) {
                            Text(stringResource(Res.string.home_retry))
                        }
                    }
                }
                Text(
                    text = stringResource(Res.string.home_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            HomeMenu(onRefresh = onRefresh, onIntent = onIntent)
        }
    }
}

@Composable
private fun HomeMenu(
    onRefresh: () -> Unit,
    onIntent: (HomeIntent) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Text(text = "⋮", style = MaterialTheme.typography.titleLarge)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.shifts_refresh)) },
                onClick = {
                    expanded = false
                    onRefresh()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.home_reset)) },
                onClick = {
                    expanded = false
                    onIntent(HomeIntent.ResetOnboarding)
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.home_sign_out)) },
                onClick = {
                    expanded = false
                    onIntent(HomeIntent.SignOut)
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShiftsList(
    shifts: LazyPagingItems<Shift>,
    listState: LazyListState,
    selectedId: Int?,
    savedIds: Set<Int>,
    onShiftClick: (Shift) -> Unit,
    onToggleSaved: (Shift) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val refresh = shifts.loadState.refresh
    val append = shifts.loadState.append
    val isEmpty = shifts.itemCount == 0
    val isRefreshing = refresh is LoadState.Loading

    // Щойно почалось оновлення, повертаємо список на початок
    LaunchedEffect(isRefreshing) {
        if (isRefreshing) listState.animateScrollToItem(0)
    }

    when {
        isEmpty && refresh is LoadState.Error -> Box(modifier, contentAlignment = Alignment.Center) {
            ErrorMessage(onRetry = { shifts.retry() })
        }
        isEmpty && append.endOfPaginationReached -> Box(modifier, contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.shifts_empty),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        isEmpty -> Box(modifier, contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        else -> PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = modifier,
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                if (refresh is LoadState.Error) {
                    item(key = "refresh-error") {
                        ErrorMessage(
                            onRetry = { shifts.retry() },
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                        )
                    }
                }

                items(
                    count = shifts.itemCount,
                    key = shifts.itemKey { it.id },
                ) { index ->
                    shifts[index]?.let { shift ->
                        ShiftCard(
                            shift = shift,
                            selected = shift.id == selectedId,
                            onClick = { onShiftClick(shift) },
                            isSaved = shift.id in savedIds,
                            onToggleSaved = { onToggleSaved(shift) },
                        )
                    }
                }

                when (append) {
                    is LoadState.Loading -> item(key = "append-loading") {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    is LoadState.Error -> item(key = "append-error") {
                        ErrorMessage(
                            onRetry = { shifts.retry() },
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                        )
                    }
                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun ErrorMessage(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.shifts_load_error),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
        )
        Button(onClick = onRetry) {
            Text(stringResource(Res.string.shifts_retry))
        }
    }
}