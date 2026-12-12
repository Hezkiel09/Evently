package com.example.evently.presentation.timeline.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/**
 * Layar "Edit Timeline": form terisi data item, tombol Hapus (dengan pop up konfirmasi) dan Simpan.
 * Jika id tidak ditemukan, otomatis kembali ke list.
 */
@Composable
fun EditTimelineScreen(
    timelineId: Long,
    viewModel: TimelineViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Disimpan sekali supaya form tidak berubah/kosong ketika item sudah dihapus dan layar sedang menutup.
    val initialItem = remember(timelineId) { viewModel.findItem(timelineId) }

    if (initialItem == null) {
        LaunchedEffect(Unit) { onBackClick() }
        return
    }

    val items by viewModel.items.collectAsState()
    val formState = rememberTimelineFormState(initial = initialItem)

    TimelineFormScreen(
        title = "Edit Timeline",
        subtitle = "Perbarui momen yang kamu buat.",
        primaryText = "Simpan Timeline",
        state = formState,
        initialItem = initialItem,
        existingItems = items,
        todayMillis = viewModel.nowMillis,
        onBackClick = onBackClick,
        onSubmit = { values ->
            viewModel.updateTimeline(initialItem.id, values)
            onBackClick()
        },
        deleteName = initialItem.name,
        onDeleteConfirmed = {
            viewModel.deleteTimeline(initialItem.id)
            onBackClick()
        },
        modifier = modifier,
    )
}
