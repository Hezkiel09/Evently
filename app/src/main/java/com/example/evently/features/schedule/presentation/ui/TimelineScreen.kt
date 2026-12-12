package com.example.evently.presentation.timeline.presentation.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.evently.presentation.timeline.data.TimelineTime
import com.example.evently.presentation.timeline.data.statusAt
import com.example.evently.presentation.timeline.presentation.component.EventHeader
import com.example.evently.presentation.timeline.presentation.component.EventlyBottomBar
import com.example.evently.presentation.timeline.presentation.component.EventlyBottomNav
import com.example.evently.presentation.timeline.presentation.component.SearchToggleButton
import com.example.evently.presentation.timeline.presentation.component.StatusBarIcons
import com.example.evently.presentation.timeline.presentation.component.TimelineConfirmDialog
import com.example.evently.presentation.timeline.presentation.component.TimelineEmptyState
import com.example.evently.presentation.timeline.presentation.component.TimelineFab
import com.example.evently.presentation.timeline.presentation.component.TimelineFilter
import com.example.evently.presentation.timeline.presentation.component.TimelineFilterTabs
import com.example.evently.presentation.timeline.presentation.component.TimelineRow
import com.example.evently.presentation.timeline.presentation.component.TimelineSearchField
import com.example.evently.presentation.timeline.presentation.component.TimelineSectionHeader
import com.example.evently.presentation.timeline.presentation.ui.theme.EventlyColors

/**
 * Halaman utama "Timeline Event".
 *
 * Aksi:
 * - FAB (+)                -> [onAddClick]
 * - Ketuk kartu / menu Edit -> [onEditClick]
 * - Menu Hapus             -> pop up konfirmasi, lalu hapus + snackbar
 * - Tab Semua / Hari Ini, ikon cari -> filter lokal
 * - Bottom bar             -> [onBottomNavClick] (default tidak melakukan apa-apa)
 */
@Composable
fun TimelineScreen(
    viewModel: TimelineViewModel,
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onBottomNavClick: (Int) -> Unit = {},
) {
    StatusBarIcons(darkIcons = false)

    val items by viewModel.items.collectAsState()
    val nowMillis = viewModel.nowMillis

    var filter by rememberSaveable { mutableStateOf(TimelineFilter.Semua) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var pendingDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is TimelineUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    val today = TimelineTime.startOfDay(nowMillis)
    val visibleItems = remember(items, filter, query, today) {
        items
            .sortedBy { it.startMillis }
            .filter { filter == TimelineFilter.Semua || it.dateMillis == today }
            .filter {
                val q = query.trim()
                q.isEmpty() ||
                    it.name.contains(q, ignoreCase = true) ||
                    it.label.contains(q, ignoreCase = true) ||
                    it.location.contains(q, ignoreCase = true)
            }
    }

    Scaffold(
        modifier = modifier,
        containerColor = EventlyColors.Cream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = { TimelineFab(onClick = onAddClick) },
        bottomBar = {
            EventlyBottomBar(
                selectedIndex = EventlyBottomNav.ANNOUNCEMENT_INDEX,
                onItemClick = onBottomNavClick,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            item {
                EventHeader(
                    title = viewModel.event.title,
                    tagline = viewModel.event.tagline,
                    onBackClick = onBackClick,
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TimelineFilterTabs(selected = filter, onSelected = { filter = it })
                    SearchToggleButton(
                        isOpen = searchOpen,
                        onClick = {
                            searchOpen = !searchOpen
                            if (!searchOpen) query = ""
                        },
                    )
                }
            }

            item {
                AnimatedVisibility(visible = searchOpen) {
                    TimelineSearchField(
                        query = query,
                        onQueryChange = { query = it },
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    )
                }
            }

            item {
                TimelineSectionHeader(
                    dateLabel = TimelineTime.formatDayHeader(nowMillis),
                    sessionCount = visibleItems.size,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
            }

            if (visibleItems.isEmpty()) {
                item {
                    if (items.isEmpty()) {
                        TimelineEmptyState(
                            title = "Belum ada timeline",
                            message = "Ketuk tombol + untuk menambahkan sesi pertama.",
                        )
                    } else {
                        TimelineEmptyState(
                            title = "Tidak ada hasil",
                            message = "Coba ganti tab atau kata kunci pencarian.",
                        )
                    }
                }
            } else {
                itemsIndexed(visibleItems, key = { _, item -> item.id }) { index, item ->
                    TimelineRow(
                        item = item,
                        status = item.statusAt(nowMillis),
                        isFirst = index == 0,
                        isLast = index == visibleItems.lastIndex,
                        onClick = { onEditClick(item.id) },
                        onEditClick = { onEditClick(item.id) },
                        onDeleteClick = { pendingDeleteId = item.id },
                    )
                }
            }

            item { Spacer(Modifier.height(96.dp)) }
        }
    }

    val pendingDelete = items.firstOrNull { it.id == pendingDeleteId }
    if (pendingDelete != null) {
        TimelineConfirmDialog(
            icon = Icons.Outlined.Delete,
            iconTint = EventlyColors.Red,
            iconBackground = EventlyColors.RedSoft,
            title = "Hapus Timeline ini?",
            subtitle = pendingDelete.name,
            message = "Timeline akan dihapus dari list.\nTindakan ini tidak dapat dibatalkan.",
            confirmText = "Hapus Timeline",
            dismissText = "Batal",
            onConfirm = {
                viewModel.deleteTimeline(pendingDelete.id)
                pendingDeleteId = null
            },
            onDismiss = { pendingDeleteId = null },
        )
    }
}
