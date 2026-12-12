package com.example.evently.presentation.timeline.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.example.evently.presentation.timeline.presentation.ui.theme.EventlyColors

enum class TimelineFilter(val label: String) {
    Semua("Semua"),
    HariIni("Hari Ini"),
}

/** Segmented control "Semua | Hari Ini". */
@Composable
fun TimelineFilterTabs(
    selected: TimelineFilter,
    onSelected: (TimelineFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFEFEDEA))
            .border(BorderStroke(1.dp, Color(0xFFE4E0DB)), CircleShape)
            .padding(4.dp),
    ) {
        TimelineFilter.entries.forEach { filter ->
            val isSelected = filter == selected
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White else Color.Transparent)
                    .clickable { onSelected(filter) }
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = filter.label,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) EventlyColors.Ink else EventlyColors.Muted,
                )
            }
        }
    }
}

/** Tombol bulat di sebelah tab: membuka/menutup kolom pencarian. */
@Composable
fun SearchToggleButton(
    isOpen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color(0xFFEFEDEA))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isOpen) Icons.Filled.Close else Icons.Outlined.Search,
            contentDescription = if (isOpen) "Tutup pencarian" else "Cari timeline",
            tint = EventlyColors.Ink,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Kolom pencarian: memfilter berdasarkan nama, label, atau lokasi. */
@Composable
fun TimelineSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text("Cari nama, label, atau lokasi", color = EventlyColors.Muted) },
        leadingIcon = {
            Icon(Icons.Outlined.Search, contentDescription = null, tint = EventlyColors.Muted)
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Hapus teks",
                    tint = EventlyColors.Muted,
                    modifier = Modifier.clickable { onQueryChange("") },
                )
            }
        } else {
            null
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = EventlyColors.Amber,
            unfocusedBorderColor = EventlyColors.Border,
            cursorColor = EventlyColors.Amber,
        ),
    )
}

/** "RABU, 4 NOVEMBER / Timeline Event" dengan chip jumlah sesi di kanan. */
@Composable
fun TimelineSectionHeader(
    dateLabel: String,
    sessionCount: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                text = dateLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = EventlyColors.Muted,
            )
            Text(
                text = "Timeline Event",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = EventlyColors.Ink,
            )
        }
        Text(
            text = "$sessionCount SESI",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
            color = EventlyColors.Ink,
            modifier = Modifier
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

/** Tampilan kosong saat daftar kosong (belum ada data / hasil filter kosong). */
@Composable
fun TimelineEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = EventlyColors.Ink,
        )
        Text(
            text = message,
            fontSize = 13.sp,
            color = EventlyColors.Muted,
        )
    }
}
