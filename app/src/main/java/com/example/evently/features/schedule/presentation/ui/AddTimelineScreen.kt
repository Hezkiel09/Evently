package com.example.evently.presentation.timeline.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier

/** Layar "Add Timeline": form kosong, simpan lalu kembali ke list. */
@Composable
fun AddTimelineScreen(
    viewModel: TimelineViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val items by viewModel.items.collectAsState()
    val formState = rememberTimelineFormState(initial = null)

    TimelineFormScreen(
        title = "Add Timeline",
        subtitle = "Tambahkan Timeline yang akan kamu buat.",
        primaryText = "Simpan Timeline",
        state = formState,
        initialItem = null,
        existingItems = items,
        todayMillis = viewModel.nowMillis,
        onBackClick = onBackClick,
        onSubmit = { values ->
            viewModel.addTimeline(values)
            onBackClick()
        },
        modifier = modifier,
    )
}
