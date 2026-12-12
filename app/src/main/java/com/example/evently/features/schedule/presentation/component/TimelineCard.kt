package com.example.evently.presentation.timeline.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evently.presentation.timeline.data.TimelineItem
import com.example.evently.presentation.timeline.data.TimelineStatus
import com.example.evently.presentation.timeline.data.TimelineTime
import com.example.evently.presentation.timeline.presentation.ui.theme.EventlyColors

/**
 * Satu baris timeline: rel vertikal + titik di kiri, kartu di kanan.
 * - Ketuk kartu      -> [onClick] (buka Edit)
 * - Menu "..."       -> [onEditClick] / [onDeleteClick]
 */
@Composable
fun TimelineRow(
    item: TimelineItem,
    status: TimelineStatus,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(horizontal = 16.dp),
    ) {
        TimelineRail(status = status, isFirst = isFirst)
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 14.dp),
        ) {
            TimelineCard(
                item = item,
                status = status,
                onClick = onClick,
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick,
            )
        }
    }
}

@Composable
private fun TimelineRail(status: TimelineStatus, isFirst: Boolean) {
    val lineColor = EventlyColors.Rail
    Box(
        modifier = Modifier
            .width(40.dp)
            .fillMaxHeight()
            .drawBehind {
                val x = size.width / 2f
                val startY = if (isFirst) 22.dp.toPx() else 0f
                drawLine(
                    color = lineColor,
                    start = Offset(x, startY),
                    end = Offset(x, size.height),
                    strokeWidth = 2.dp.toPx(),
                )
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        if (status == TimelineStatus.AkanDatang) {
            Box(
                Modifier
                    .padding(top = 17.dp)
                    .size(10.dp)
                    .background(EventlyColors.RailDot, CircleShape),
            )
        } else {
            Box(
                Modifier
                    .padding(top = 14.dp)
                    .size(16.dp)
                    .background(EventlyColors.Cream, CircleShape)
                    .border(2.dp, EventlyColors.Ink, CircleShape),
            )
        }
    }
}

@Composable
private fun TimelineCard(
    item: TimelineItem,
    status: TimelineStatus,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val isDone = status == TimelineStatus.Selesai
    val container = if (isDone) EventlyColors.DoneCard else EventlyColors.Orange
    val content = if (isDone) EventlyColors.Ink else Color.White
    val shape = RoundedCornerShape(16.dp)
    var menuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (isDone) 3.dp else 0.dp, shape)
            .clip(shape)
            .background(container)
            .clickable(onClick = onClick),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    when (status) {
                        TimelineStatus.Selesai -> LabelChip("Selesai")
                        TimelineStatus.SedangBerlangsung ->
                            LabelChip("Sedang Berlangsung", dotColor = EventlyColors.LiveDot)
                        TimelineStatus.AkanDatang -> Unit
                    }
                    LabelChip(item.label)
                }
                Box {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { menuExpanded = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreHoriz,
                            contentDescription = "Menu timeline",
                            tint = content,
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onEditClick()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Hapus", color = EventlyColors.Red) },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Delete,
                                    contentDescription = null,
                                    tint = EventlyColors.Red,
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDeleteClick()
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = TimelineTime.formatRange(item.startMinutes, item.endMinutes),
                color = content.copy(alpha = if (isDone) 0.75f else 1f),
                fontSize = 13.sp,
                fontWeight = if (isDone) FontWeight.Medium else FontWeight.Bold,
                letterSpacing = 1.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = item.name,
                color = content,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = item.location,
                    color = content,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = TimelineTime.formatLongDate(item.dateMillis),
                    color = content,
                    fontSize = 14.sp,
                )
            }
        }
    }
}

/** Chip putih kecil: "SELESAI", "WORKSHOP", dst. Titik merah opsional untuk status berlangsung. */
@Composable
fun LabelChip(
    text: String,
    modifier: Modifier = Modifier,
    dotColor: Color? = null,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dotColor != null) {
            Box(
                Modifier
                    .size(8.dp)
                    .background(dotColor, CircleShape),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text.uppercase(),
            color = EventlyColors.Ink,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
    }
}
