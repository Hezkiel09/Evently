package com.example.evently.presentation.timeline.presentation.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.evently.presentation.timeline.data.DataDummy
import com.example.evently.presentation.timeline.data.TimelineItem
import com.example.evently.presentation.timeline.data.TimelineRepository
import com.example.evently.presentation.timeline.data.toTimelineItem
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** Event sekali pakai, mis. pesan snackbar setelah simpan / hapus. */
sealed interface TimelineUiEvent {
    data class ShowMessage(val message: String) : TimelineUiEvent
}

/**
 * ViewModel untuk alur Timeline (list, add, edit), terintegrasi dengan tabel `event_timelines` Supabase.
 */
class TimelineViewModel : ViewModel() {

    private val repository = TimelineRepository()

    val event = DataDummy.event
    val nowMillis: Long = System.currentTimeMillis()

    private val _items = MutableStateFlow<List<TimelineItem>>(emptyList())
    val items: StateFlow<List<TimelineItem>> = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _events = Channel<TimelineUiEvent>(Channel.BUFFERED)
    val events: Flow<TimelineUiEvent> = _events.receiveAsFlow()

    init {
        loadTimelines()
    }

    fun loadTimelines(eventId: Long? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val remoteDtos = repository.getTimelines(eventId)
                val mappedItems = remoteDtos.map { it.toTimelineItem() }
                _items.value = if (mappedItems.isNotEmpty()) mappedItems else DataDummy.timelineItems
            } catch (e: Exception) {
                _events.trySend(TimelineUiEvent.ShowMessage("Gagal memuat timeline dari Supabase: ${e.message}"))
                if (_items.value.isEmpty()) {
                    _items.value = DataDummy.timelineItems
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun findItem(id: Long): TimelineItem? = _items.value.firstOrNull { it.id == id }

    fun addTimeline(values: TimelineFormValues, eventId: Long? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val newItem = values.toItem(0L)
                repository.createTimeline(newItem, eventId)
                _events.trySend(TimelineUiEvent.ShowMessage("Timeline berhasil disimpan ke Supabase"))
                loadTimelines(eventId)
            } catch (e: Exception) {
                _events.trySend(TimelineUiEvent.ShowMessage("Gagal menyimpan ke Supabase: ${e.message}"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateTimeline(id: Long, values: TimelineFormValues, eventId: Long? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val updatedItem = values.toItem(id)
                repository.updateTimeline(id, updatedItem, eventId)
                _events.trySend(TimelineUiEvent.ShowMessage("Timeline berhasil diperbarui di Supabase"))
                loadTimelines(eventId)
            } catch (e: Exception) {
                _events.trySend(TimelineUiEvent.ShowMessage("Gagal memperbarui di Supabase: ${e.message}"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteTimeline(id: Long, eventId: Long? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.deleteTimeline(id)
                _events.trySend(TimelineUiEvent.ShowMessage("Timeline berhasil dihapus dari Supabase"))
                loadTimelines(eventId)
            } catch (e: Exception) {
                _events.trySend(TimelineUiEvent.ShowMessage("Gagal menghapus dari Supabase: ${e.message}"))
            } finally {
                _isLoading.value = false
            }
        }
    }
}