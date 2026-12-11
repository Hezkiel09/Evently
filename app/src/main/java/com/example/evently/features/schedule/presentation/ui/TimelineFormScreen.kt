package com.example.evently.presentation.timeline.presentation.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evently.presentation.timeline.data.TimelineItem
import com.example.evently.presentation.timeline.data.TimelineTime
import com.example.evently.presentation.timeline.presentation.component.FormBottomBar
import com.example.evently.presentation.timeline.presentation.component.FormSelectField
import com.example.evently.presentation.timeline.presentation.component.FormTextField
import com.example.evently.presentation.timeline.presentation.component.FormTopBar
import com.example.evently.presentation.timeline.presentation.component.StatusBarIcons
import com.example.evently.presentation.timeline.presentation.component.TimelineConfirmDialog
import com.example.evently.presentation.timeline.presentation.component.TimelineDatePickerDialog
import com.example.evently.presentation.timeline.presentation.component.TimelineTimePickerDialog
import com.example.evently.presentation.timeline.presentation.ui.theme.EventlyColors
import kotlinx.coroutines.launch

private const val DEFAULT_START_MINUTES = 9 * 60

/**
 * Layar form yang dipakai bersama oleh Add dan Edit.
 *
 * @param deleteName non-null berarti mode Edit: tombol "Hapus Timeline" muncul dan memakai nama ini di pop up.
 */
@Composable
fun TimelineFormScreen(
    title: String,
    subtitle: String,
    primaryText: String,
    state: TimelineFormState,
    initialItem: TimelineItem?,
    existingItems: List<TimelineItem>,
    todayMillis: Long,
    onBackClick: () -> Unit,
    onSubmit: (TimelineFormValues) -> Unit,
    modifier: Modifier = Modifier,
    deleteName: String? = null,
    onDeleteConfirmed: () -> Unit = {},
) {
    StatusBarIcons(darkIcons = true)

    val editingId = initialItem?.id
    val errors = if (state.submitted) {
        TimelineValidator.validate(state, existingItems, editingId)
    } else {
        TimelineFormErrors()
    }
    val isDirty = state.isDirty(initialItem)

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showStartPicker by rememberSaveable { mutableStateOf(false) }
    var showEndPicker by rememberSaveable { mutableStateOf(false) }
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    fun requestBack() {
        if (isDirty) showDiscardDialog = true else onBackClick()
    }

    fun submit() {
        state.submitted = true
        val result = TimelineValidator.validate(state, existingItems, editingId)
        val values = state.toValuesOrNull()
        if (!result.hasError && values != null) {
            onSubmit(values)
        } else {
            scope.launch { snackbarHostState.showSnackbar("Masih ada isian yang belum valid") }
        }
    }

    BackHandler { requestBack() }

    Scaffold(
        modifier = modifier,
        containerColor = EventlyColors.FormBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { FormTopBar(title = title, onBackClick = { requestBack() }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            FormBottomBar(
                primaryText = primaryText,
                onPrimaryClick = { submit() },
                secondaryText = if (deleteName != null) "Hapus Timeline" else null,
                onSecondaryClick = { showDeleteDialog = true },
                caption = if (deleteName != null) "Perubahan akan langsung diperbarui." else null,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = subtitle,
                fontSize = 14.sp,
                color = EventlyColors.Muted,
                modifier = Modifier.padding(bottom = 6.dp),
            )

            FormTextField(
                label = "Nama Timeline",
                value = state.name,
                onValueChange = { state.name = it },
                placeholder = "Contoh: Crafting Product",
                error = errors.name,
                maxLength = TimelineValidator.NAME_MAX,
            )

            FormTextField(
                label = "Label",
                value = state.label,
                onValueChange = { state.label = it },
                placeholder = "Contoh: Workshop",
                error = errors.label,
                maxLength = TimelineValidator.LABEL_MAX,
            )

            FormSelectField(
                label = "Tanggal",
                valueText = state.dateMillis?.let { TimelineTime.formatShortDate(it) },
                placeholder = "Pilih tanggal",
                onClick = { showDatePicker = true },
                error = errors.date,
                trailingIcon = Icons.Outlined.CalendarMonth,
            )

            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    FormSelectField(
                        label = "Jam Mulai",
                        valueText = state.startMinutes?.let { TimelineTime.formatMinutes(it) },
                        placeholder = "--:--",
                        onClick = { showStartPicker = true },
                        error = errors.startTime,
                        modifier = Modifier.weight(1f),
                    )
                    FormSelectField(
                        label = "Jam Selesai",
                        valueText = state.endMinutes?.let { TimelineTime.formatMinutes(it) },
                        placeholder = "--:--",
                        onClick = { showEndPicker = true },
                        error = errors.endTime,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Zona waktu: WIB (Asia/Jakarta)",
                    fontSize = 11.sp,
                    color = EventlyColors.Muted,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }

            FormTextField(
                label = "Lokasi",
                value = state.location,
                onValueChange = { state.location = it },
                placeholder = "Contoh: Studio 04",
                error = errors.location,
                trailingIcon = Icons.Outlined.LocationOn,
                maxLength = TimelineValidator.LOCATION_MAX,
                imeAction = ImeAction.Done,
            )

            Spacer(Modifier.height(8.dp))
        }
    }

    if (showDatePicker) {
        TimelineDatePickerDialog(
            initialMillis = state.dateMillis ?: todayMillis,
            onConfirm = {
                state.dateMillis = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }

    if (showStartPicker) {
        TimelineTimePickerDialog(
            title = "Pilih jam mulai",
            initialMinutes = state.startMinutes ?: DEFAULT_START_MINUTES,
            onConfirm = {
                state.startMinutes = it
                showStartPicker = false
            },
            onDismiss = { showStartPicker = false },
        )
    }

    if (showEndPicker) {
        TimelineTimePickerDialog(
            title = "Pilih jam selesai",
            initialMinutes = state.endMinutes
                ?: ((state.startMinutes ?: DEFAULT_START_MINUTES) + 60).coerceAtMost(23 * 60 + 59),
            onConfirm = {
                state.endMinutes = it
                showEndPicker = false
            },
            onDismiss = { showEndPicker = false },
        )
    }

    if (showDiscardDialog) {
        TimelineConfirmDialog(
            icon = Icons.Outlined.WarningAmber,
            iconTint = EventlyColors.Amber,
            iconBackground = EventlyColors.Amber.copy(alpha = 0.15f),
            title = "Buang perubahan?",
            message = "Isian yang sudah kamu ubah belum disimpan\ndan akan hilang jika kamu keluar.",
            confirmText = "Buang Perubahan",
            dismissText = "Lanjut Mengisi",
            onConfirm = {
                showDiscardDialog = false
                onBackClick()
            },
            onDismiss = { showDiscardDialog = false },
        )
    }

    if (showDeleteDialog && deleteName != null) {
        TimelineConfirmDialog(
            icon = Icons.Outlined.Delete,
            iconTint = EventlyColors.Red,
            iconBackground = EventlyColors.RedSoft,
            title = "Hapus Timeline ini?",
            subtitle = deleteName,
            message = "Timeline akan dihapus dari list.\nTindakan ini tidak dapat dibatalkan.",
            confirmText = "Hapus Timeline",
            dismissText = "Batal",
            onConfirm = {
                showDeleteDialog = false
                onDeleteConfirmed()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}
