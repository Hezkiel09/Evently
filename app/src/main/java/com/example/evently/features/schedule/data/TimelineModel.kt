package com.example.evently.presentation.timeline.data

/**
 * Satu sesi pada timeline event.
 */
data class TimelineItem(
    val id: Long = 0L,
    val name: String = "",
    val label: String = "",
    val dateMillis: Long = 0L,
    val startMinutes: Int = 0,
    val endMinutes: Int = 0,
    val location: String = "",
    val eventId: Long? = null,
    val isCompleted: Boolean = false,
) {
    val startMillis: Long get() = dateMillis + startMinutes * MILLIS_PER_MINUTE
    val endMillis: Long get() = dateMillis + endMinutes * MILLIS_PER_MINUTE

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
    }
}

fun EventTimelineDto.toTimelineItem(): TimelineItem {
    val (dateMillis, startMin) = TimelineTime.parseFromIso(startTime)
    val (_, endMin) = TimelineTime.parseFromIso(endTime)
    return TimelineItem(
        id = id ?: 0L,
        name = sessionTitle,
        label = sessionDescription,
        dateMillis = dateMillis,
        startMinutes = startMin,
        endMinutes = if (endMin > startMin) endMin else startMin + 60,
        location = "Studio",
        eventId = eventId,
        isCompleted = isCompleted
    )
}

fun TimelineItem.toDto(targetEventId: Long? = null): EventTimelineDto {
    val startIso = TimelineTime.formatToIso(dateMillis, startMinutes)
    val endIso = TimelineTime.formatToIso(dateMillis, endMinutes)
    return EventTimelineDto(
        id = if (id > 0) id else null,
        eventId = targetEventId ?: eventId,
        sessionTitle = name.trim(),
        sessionDescription = label.trim(),
        startTime = startIso,
        endTime = endIso,
        isCompleted = isCompleted
    )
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