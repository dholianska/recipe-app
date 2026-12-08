package com.holianska.recipeapp.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.holianska.recipeapp.domain.shifts.Shift
import org.jetbrains.compose.resources.stringResource
import recipeapp.shared.generated.resources.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

// Кольори аватарів волонтерів: той самий волонтер завжди має той самий колір
private val VolunteerPalette = listOf(
    Color(0xFF0F766E),
    Color(0xFF4F46E5),
    Color(0xFFE05A47),
    Color(0xFF0369A1),
    Color(0xFF9333EA),
)

@Composable
fun ShiftCard(
    shift: Shift,
    selected: Boolean,
    onClick: () -> Unit,
    isSaved: Boolean,
    onToggleSaved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Смужка зліва показує статус: бірюзова — завершена, бурштинова — запланована
    val accent = if (shift.isCompleted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(accent),
            )
            Row(
                modifier = Modifier.weight(1f).padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ShiftNumberBadge(id = shift.id, isCompleted = shift.isCompleted)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = shift.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ShiftStatusChip(isCompleted = shift.isCompleted)
                        VolunteerAvatar(volunteerId = shift.volunteerId)
                        Text(
                            text = stringResource(Res.string.shift_volunteer, shift.volunteerId),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                }
                // Заповнене серце: зміна збережена в базі; контурне: ні
                IconButton(onClick = onToggleSaved) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(
                            if (isSaved) Res.string.shift_unsave else Res.string.shift_save,
                        ),
                        tint = if (isSaved) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun ShiftNumberBadge(
    id: Int,
    isCompleted: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    container: Color = if (isCompleted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    },
    content: Color = MaterialTheme.colorScheme.onPrimary,
) {
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = container,
        contentColor = content,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = id.toString(),
                style = if (size > 48.dp) {
                    MaterialTheme.typography.titleLarge
                } else {
                    MaterialTheme.typography.labelLarge
                },
            )
        }
    }
}

@Composable
fun ShiftStatusChip(
    isCompleted: Boolean,
    modifier: Modifier = Modifier,
    container: Color = if (isCompleted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    },
    content: Color = if (isCompleted) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    },
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = container,
        contentColor = content,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(Modifier.size(7.dp).background(content, CircleShape))
            Text(
                text = stringResource(
                    if (isCompleted) Res.string.shift_completed else Res.string.shift_upcoming,
                ),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

/** Кольоровий аватар волонтера з його номером */
@Composable
fun VolunteerAvatar(
    volunteerId: Int,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp,
) {
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = VolunteerPalette[volunteerId.mod(VolunteerPalette.size)],
        contentColor = Color.White,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = volunteerId.toString(),
                style = if (size > 32.dp) {
                    MaterialTheme.typography.titleSmall
                } else {
                    MaterialTheme.typography.labelSmall
                },
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}