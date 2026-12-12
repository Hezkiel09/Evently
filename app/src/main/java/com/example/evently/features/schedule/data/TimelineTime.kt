package com.example.evently.presentation.timeline.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Helper tanggal/jam. Semua perhitungan memakai "wall clock" (lihat penjelasan di [TimelineItem]). */
object TimelineTime {

    const val MILLIS_PER_DAY = 86_400_000L

    private val locale: Locale = Locale.forLanguageTag("id-ID")
    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    fun wallMillis(year: Int, month: Int, day: Int, hour: Int = 0, minute: Int = 0): Long {
        val cal = Calendar.getInstance(utc, Locale.ROOT)
        cal.clear()
        cal.set(year, month - 1, day, hour, minute, 0)
        return cal.timeInMillis
    }

    /** Memotong ke pukul 00:00 pada hari yang sama. */
    fun startOfDay(millis: Long): Long = millis - millis.mod(MILLIS_PER_DAY)

    private fun format(pattern: String, millis: Long): String =
        SimpleDateFormat(pattern, locale).apply { timeZone = utc }.format(Date(millis))

    /** 21 Nov 2026 */
    fun formatShortDate(millis: Long): String = format("d MMM yyyy", millis)

    /** 21 November 2026 */
    fun formatLongDate(millis: Long): String = format("d MMMM yyyy", millis)

    /** RABU, 4 NOVEMBER */
    fun formatDayHeader(millis: Long): String = format("EEEE, d MMMM", millis).uppercase(locale)

    /** 810 -> 13:30 */
    fun formatMinutes(minutes: Int): String =
        String.format(Locale.ROOT, "%02d:%02d", minutes / 60, minutes % 60)

    /** 13:30 — 14:30 */
    fun formatRange(startMinutes: Int, endMinutes: Int): String =
        "${formatMinutes(startMinutes)} — ${formatMinutes(endMinutes)}"

    /** Convert dateMillis + minutes to ISO 8601 string for Supabase timestamptz (e.g. 2026-11-26T13:30:00Z) */
    fun formatToIso(dateMillis: Long, minutes: Int): String {
        val totalMillis = startOfDay(dateMillis) + minutes * 60_000L
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = utc
        return sdf.format(Date(totalMillis))
    }

    /** Parse ISO 8601 string from Supabase into Pair(dateMillis, startMinutes) */
    fun parseFromIso(isoString: String): Pair<Long, Int> {
        if (isoString.isBlank()) return Pair(System.currentTimeMillis(), 0)
        return try {
            val clean = isoString.take(19) // "YYYY-MM-DDTHH:mm:ss"
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            sdf.timeZone = utc
            val date = sdf.parse(clean) ?: Date()
            val cal = Calendar.getInstance(utc, Locale.ROOT)
            cal.time = date
            val hour = cal.get(Calendar.HOUR_OF_DAY)
            val minute = cal.get(Calendar.MINUTE)
            val startMinutes = hour * 60 + minute
            val dateMillis = startOfDay(date.time)
            Pair(dateMillis, startMinutes)
        } catch (e: Exception) {
            Pair(System.currentTimeMillis(), 0)
        }
    }
}