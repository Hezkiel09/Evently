package com.example.evently.presentation.timeline.presentation.ui

import androidx.lifecycle.ViewModel
import com.example.evently.presentation.timeline.data.DataDummy
import com.example.evently.presentation.timeline.data.TimelineItem
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

/** Event sekali pakai, mis. pesan snackbar setelah simpan / hapus. */
sealed interface TimelineUiEvent {
    data class ShowMessage(val message: String) : TimelineUiEvent
}

/**
 * Satu ViewModel untuk seluruh alur Timeline (list, add, edit), dibagi lewat NavGraph.
 * Data masih in-memory dari [DataDummy]; ganti dengan repository saat backend sudah ada.
 */
class TimelineViewModel : ViewModel() {

    val event = DataDummy.event

    /** "Waktu terkini" (dikunci untuk dummy). Ganti ke jam sungguhan nanti. */
    val nowMillis: Long = DataDummy.nowMillis

    private val _items = MutableStateFlow(DataDummy.timelineItems)
    val items: StateFlow<List<TimelineItem>> = _items.asStateFlow()

    private val _events = Channel<TimelineUiEvent>(Channel.BUFFERED)
    val events: Flow<TimelineUiEvent> = _events.receiveAsFlow()

    fun findItem(id: Long): TimelineItem? = _items.value.firstOrNull { it.id == id }

    fun addTimeline(values: TimelineFormValues) {
        val newId = (_items.value.maxOfOrNull { it.id } ?: 0L) + 1L
        _items.update { it + values.toItem(newId) }
        _events.trySend(TimelineUiEvent.ShowMessage("Timeline berhasil ditambahkan"))
    }

    fun updateTimeline(id: Long, values: TimelineFormValues) {
        _items.update { list -> list.map { if (it.id == id) values.toItem(id) else it } }
        _events.trySend(TimelineUiEvent.ShowMessage("Timeline berhasil diperbarui"))
    }

    fun deleteTimeline(id: Long) {
        _items.update { list -> list.filterNot { it.id == id } }
        _events.trySend(TimelineUiEvent.ShowMessage("Timeline berhasil dihapus"))
    }
}
