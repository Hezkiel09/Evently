package com.example.evently.presentation.timeline.data

import com.example.evently.core.network.SupabaseNetwork
import com.example.evently.features.crudevent.data.Event
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class TimelineRepository {
    private val client = SupabaseNetwork.client.from("event_timelines")

    private suspend fun getFirstEventId(): Long? {
        return try {
            val events = SupabaseNetwork.client.from("events").select().decodeList<Event>()
            events.firstOrNull()?.id
        } catch (e: Exception) {
            null
        }
    }

    /**
     * READ: Ambil semua data timeline dari tabel Supabase `event_timelines`
     */
    suspend fun getTimelines(eventId: Long? = null): List<EventTimelineDto> {
        return client.select {
            if (eventId != null) {
                filter { eq("event_id", eventId) }
            }
            order("start_time", Order.ASCENDING)
        }.decodeList<EventTimelineDto>()
    }

    /**
     * INSERT: Tambahkan sesi timeline baru ke tabel `event_timelines`
     */
    suspend fun createTimeline(item: TimelineItem, eventId: Long? = null) {
        val targetEventId = eventId ?: item.eventId ?: getFirstEventId()
        val dto = item.toDto(targetEventId)
        val payload = buildJsonObject {
            targetEventId?.let { put("event_id", it) }
            put("session_title", dto.sessionTitle)
            put("session_description", dto.sessionDescription)
            put("start_time", dto.startTime)
            put("end_time", dto.endTime)
            put("is_completed", dto.isCompleted)
        }
        client.insert(payload)
    }

    /**
     * UPDATE: Perbarui data sesi timeline berdasarkan ID
     */
    suspend fun updateTimeline(id: Long, item: TimelineItem, eventId: Long? = null) {
        val targetEventId = eventId ?: item.eventId ?: getFirstEventId()
        val dto = item.toDto(targetEventId)
        val payload = buildJsonObject {
            targetEventId?.let { put("event_id", it) }
            put("session_title", dto.sessionTitle)
            put("session_description", dto.sessionDescription)
            put("start_time", dto.startTime)
            put("end_time", dto.endTime)
            put("is_completed", dto.isCompleted)
        }
        client.update(payload) {
            filter { eq("id", id) }
        }
    }

    /**
     * DELETE: Hapus sesi timeline berdasarkan ID
     */
    suspend fun deleteTimeline(id: Long) {
        client.delete {
            filter { eq("id", id) }
        }
    }
}