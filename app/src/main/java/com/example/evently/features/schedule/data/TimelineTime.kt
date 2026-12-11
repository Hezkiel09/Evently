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
}
