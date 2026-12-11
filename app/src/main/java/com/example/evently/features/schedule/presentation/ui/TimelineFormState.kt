package com.example.evently.presentation.timeline.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.evently.presentation.timeline.data.TimelineItem

/** Nilai form yang sudah lolos validasi (semua field pasti terisi). */
data class TimelineFormValues(
    val name: String,
    val label: String,
    val dateMillis: Long,
    val startMinutes: Int,
    val endMinutes: Int,
    val location: String,
) {
    fun toItem(id: Long) = TimelineItem(
        id = id,
        name = name.trim(),
        label = label.trim(),
        dateMillis = dateMillis,
        startMinutes = startMinutes,
        endMinutes = endMinutes,
        location = location.trim(),
    )
}

/** State isian form Add/Edit. Tahan rotasi layar lewat [Saver]. */
@Stable
class TimelineFormState(
    name: String = "",
    label: String = "",
    dateMillis: Long? = null,
    startMinutes: Int? = null,
    endMinutes: Int? = null,
    location: String = "",
    submitted: Boolean = false,
) {
    var name by mutableStateOf(name)
    var label by mutableStateOf(label)
    var dateMillis by mutableStateOf(dateMillis)
    var startMinutes by mutableStateOf(startMinutes)
    var endMinutes by mutableStateOf(endMinutes)
    var location by mutableStateOf(location)

    /** Menjadi true setelah tombol Simpan ditekan; sejak itu error tampil dan ikut berubah saat mengetik. */
    var submitted by mutableStateOf(submitted)

    fun toValuesOrNull(): TimelineFormValues? {
        val date = dateMillis ?: return null
        val start = startMinutes ?: return null
        val end = endMinutes ?: return null
        return TimelineFormValues(name, label, date, start, end, location)
    }

    /** Apakah isian berbeda dari kondisi awal (kosong untuk Add, atau item asli untuk Edit). */
    fun isDirty(initial: TimelineItem?): Boolean =
        if (initial == null) {
            name.isNotBlank() || label.isNotBlank() || location.isNotBlank() ||
                dateMillis != null || startMinutes != null || endMinutes != null
        } else {
            name.trim() != initial.name || label.trim() != initial.label ||
                location.trim() != initial.location || dateMillis != initial.dateMillis ||
                startMinutes != initial.startMinutes || endMinutes != initial.endMinutes
        }

    companion object {
        private const val NONE_LONG = Long.MIN_VALUE
        private const val NONE_INT = -1

        fun from(item: TimelineItem?) = TimelineFormState(
            name = item?.name.orEmpty(),
            label = item?.label.orEmpty(),
            dateMillis = item?.dateMillis,
            startMinutes = item?.startMinutes,
            endMinutes = item?.endMinutes,
            location = item?.location.orEmpty(),
        )

        val Saver: Saver<TimelineFormState, Any> = listSaver<TimelineFormState, Any>(
            save = {
                listOf(
                    it.name,
                    it.label,
                    it.dateMillis ?: NONE_LONG,
                    it.startMinutes ?: NONE_INT,
                    it.endMinutes ?: NONE_INT,
                    it.location,
                    it.submitted,
                )
            },
            restore = {
                TimelineFormState(
                    name = it[0] as String,
                    label = it[1] as String,
                    dateMillis = (it[2] as Long).takeIf { value -> value != NONE_LONG },
                    startMinutes = (it[3] as Int).takeIf { value -> value != NONE_INT },
                    endMinutes = (it[4] as Int).takeIf { value -> value != NONE_INT },
                    location = it[5] as String,
                    submitted = it[6] as Boolean,
                )
            },
        )
    }
}

@Composable
fun rememberTimelineFormState(initial: TimelineItem? = null): TimelineFormState =
    rememberSaveable(saver = TimelineFormState.Saver) { TimelineFormState.from(initial) }
