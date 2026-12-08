package com.holianska.recipeapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.holianska.recipeapp.domain.shifts.Shift
import org.jetbrains.compose.resources.stringResource
import recipeapp.shared.generated.resources.*

@Composable
fun ShiftDetailPane(
    shift: Shift?,
    showBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        if (shift == null) {
            EmptyDetail()
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                DetailHero(shift = shift, showBack = showBack, onBack = onBack)

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        modifier = Modifier.height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        VolunteerTile(
                            volunteerId = shift.volunteerId,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                        StatusTile(
                            isCompleted = shift.isCompleted,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }

                    ProgressCard(isCompleted = shift.isCompleted)

                    MessageCard(isCompleted = shift.isCompleted)
                }
            }
        }
    }
}

@Composable
private fun EmptyDetail() {
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                modifier = Modifier.size(96.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "✦", style = MaterialTheme.typography.displaySmall)
                }
            }
            Text(
                text = stringResource(Res.string.detail_select),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Кольорова шапка деталей: бірюзова для завершеної зміни, тепла для запланованої */
@Composable
private fun DetailHero(
    shift: Shift,
    showBack: Boolean,
    onBack: () -> Unit,
) {
    val gradient = if (shift.isCompleted) {
        listOf(Color(0xFF0F766E), Color(0xFF155E75))
    } else {
        listOf(Color(0xFFBA2E2E), Color(0xFFD4755F))
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.linearGradient(gradient))
            .drawBehind {
                drawCircle(
                    color = Color.White.copy(alpha = 0.10f),
                    radius = 90.dp.toPx(),
                    center = Offset(this.size.width, 0f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.07f),
                    radius = 60.dp.toPx(),
                    center = Offset(this.size.width * 0.15f, this.size.height),
                )
            }
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (showBack) {
            TextButton(
                onClick = onBack,
                colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
            ) {
                Text(stringResource(Res.string.detail_back))
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ShiftNumberBadge(
                id = shift.id,
                isCompleted = shift.isCompleted,
                size = 64.dp,
                container = Color.White,
                content = gradient.first(),
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(Res.string.detail_number, shift.id),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.85f),
                )
                ShiftStatusChip(
                    isCompleted = shift.isCompleted,
                    container = Color.White.copy(alpha = 0.2f),
                    content = Color.White,
                )
            }
        }

        Text(
            text = shift.title,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
        )
    }
}

@Composable
private fun VolunteerTile(volunteerId: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            VolunteerAvatar(volunteerId = volunteerId, size = 40.dp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(Res.string.detail_volunteer),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "#$volunteerId",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun StatusTile(isCompleted: Boolean, modifier: Modifier = Modifier) {
    val accent = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(Res.string.detail_status),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.size(10.dp).background(accent, CircleShape))
                Text(
                    text = stringResource(
                        if (isCompleted) Res.string.shift_completed else Res.string.shift_upcoming,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

/** Мінітаймлайн: запланована → завершена */
@Composable
private fun ProgressCard(isCompleted: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(Res.string.detail_progress),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            TimelineStep(
                label = stringResource(Res.string.shift_upcoming),
                done = true,
                isLast = false,
                connectorActive = isCompleted,
            )
            TimelineStep(
                label = stringResource(Res.string.shift_completed),
                done = isCompleted,
                isLast = true,
                connectorActive = false,
            )
        }
    }
}

@Composable
private fun TimelineStep(
    label: String,
    done: Boolean,
    isLast: Boolean,
    connectorActive: Boolean,
) {
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outline
    Row(
        modifier = Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(if (done) primary else Color.Transparent, CircleShape)
                    .border(2.dp, if (done) primary else outline, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (done) {
                    Text(
                        text = "✓",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .weight(1f)
                        .background(if (connectorActive) primary else outline),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = if (isLast) 0.dp else 24.dp),
        )
    }
}

@Composable
private fun MessageCard(isCompleted: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (isCompleted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        contentColor = if (isCompleted) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        },
    ) {
        Text(
            text = stringResource(
                if (isCompleted) Res.string.detail_thanks else Res.string.detail_pending,
            ),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(16.dp),
        )
    }
}