package com.example.evently.presentation.timeline.data

/**
 * Satu sesi pada timeline event.
 *
 * Waktu memakai konsep "wall clock": [dateMillis] adalah epoch millis pukul 00:00 pada
 * tanggal tersebut yang dibaca sebagai UTC (sama persis dengan nilai yang dikembalikan
 * Material3 DatePicker), sedangkan jam disimpan sebagai menit sejak 00:00 ([startMinutes],
 * [endMinutes]). Semua jam dianggap WIB (Asia/Jakarta), jadi tidak ada konversi zona waktu
 * dan `minSdk 24` tidak butuh core library desugaring.
 */
data class TimelineItem(
    val id: Long,
    val name: String,
    /** Label diketik bebas (mis. "Workshop"), ditampilkan huruf besar di kartu. */
    val label: String,
    val dateMillis: Long,
    val startMinutes: Int,
    val endMinutes: Int,
    val location: String,
) {
    val startMillis: Long get() = dateMillis + startMinutes * MILLIS_PER_MINUTE
    val endMillis: Long get() = dateMillis + endMinutes * MILLIS_PER_MINUTE

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
    }
}

/** Tiga status saja, dihitung dari jam. */
enum class TimelineStatus { Selesai, SedangBerlangsung, AkanDatang }

/** Selesai bila [nowMillis] >= jam selesai, berlangsung bila di antara mulai dan selesai. */
fun TimelineItem.statusAt(nowMillis: Long): TimelineStatus = when {
    nowMillis >= endMillis -> TimelineStatus.Selesai
    nowMillis >= startMillis -> TimelineStatus.SedangBerlangsung
    else -> TimelineStatus.AkanDatang
}

/** Info event untuk header halaman Timeline. */
data class EventInfo(
    val title: String,
    val tagline: String,
)
