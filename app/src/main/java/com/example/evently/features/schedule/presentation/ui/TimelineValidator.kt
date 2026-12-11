package com.example.evently.presentation.timeline.presentation.ui

import com.example.evently.presentation.timeline.data.TimelineItem
import com.example.evently.presentation.timeline.data.TimelineTime

data class TimelineFormErrors(
    val name: String? = null,
    val label: String? = null,
    val date: String? = null,
    val startTime: String? = null,
    val endTime: String? = null,
    val location: String? = null,
) {
    val hasError: Boolean
        get() = listOf(name, label, date, startTime, endTime, location).any { it != null }
}

/**
 * Semua aturan validasi form ada di sini supaya gampang diubah:
 * 1. Semua field wajib diisi (label diketik bebas, tidak ada pilihan).
 * 2. Panjang teks dibatasi.
 * 3. Jam selesai harus setelah jam mulai.
 * 4. Tidak boleh bentrok jadwal di lokasi dan tanggal yang sama (hapus bagian "bentrok" bila tidak diperlukan).
 */
object TimelineValidator {

    const val NAME_MIN = 3
    const val NAME_MAX = 60
    const val LABEL_MAX = 20
    const val LOCATION_MAX = 40

    fun validate(
        state: TimelineFormState,
        existing: List<TimelineItem>,
        editingId: Long?,
    ): TimelineFormErrors {
        val name = state.name.trim()
        val label = state.label.trim()
        val location = state.location.trim()
        val date = state.dateMillis
        val start = state.startMinutes
        val end = state.endMinutes

        val nameError = when {
            name.isEmpty() -> "Nama timeline wajib diisi"
            name.length < NAME_MIN -> "Nama timeline minimal $NAME_MIN karakter"
            name.length > NAME_MAX -> "Nama timeline maksimal $NAME_MAX karakter"
            else -> null
        }

        val labelError = when {
            label.isEmpty() -> "Label wajib diisi"
            label.length > LABEL_MAX -> "Label maksimal $LABEL_MAX karakter"
            else -> null
        }

        val dateError = if (date == null) "Tanggal wajib dipilih" else null
        val startError = if (start == null) "Jam mulai wajib dipilih" else null

        val endError = when {
            end == null -> "Jam selesai wajib dipilih"
            start != null && end <= start -> "Jam selesai harus setelah jam mulai"
            else -> null
        }

        var locationError = when {
            location.isEmpty() -> "Lokasi wajib diisi"
            location.length > LOCATION_MAX -> "Lokasi maksimal $LOCATION_MAX karakter"
            else -> null
        }

        // Bentrok jadwal: hanya dicek kalau tanggal, jam, dan lokasi sudah valid.
        if (locationError == null && endError == null && date != null && start != null && end != null) {
            val clash = existing.firstOrNull {
                it.id != editingId &&
                    it.dateMillis == date &&
                    it.location.trim().equals(location, ignoreCase = true) &&
                    start < it.endMinutes &&
                    end > it.startMinutes
            }
            if (clash != null) {
                locationError =
                    "Bentrok dengan \"${clash.name}\" (${TimelineTime.formatRange(clash.startMinutes, clash.endMinutes)}) di lokasi yang sama"
            }
        }

        return TimelineFormErrors(
            name = nameError,
            label = labelError,
            date = dateError,
            startTime = startError,
            endTime = endError,
            location = locationError,
        )
    }
}
