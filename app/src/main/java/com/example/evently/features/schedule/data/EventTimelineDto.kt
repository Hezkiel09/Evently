package com.example.evently.presentation.timeline.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EventTimelineDto(
    @SerialName("id") val id: Long? = null,
    @SerialName("event_id") val eventId: Long? = null,
    @SerialName("session_title") val sessionTitle: String = "",
    @SerialName("session_description") val sessionDescription: String = "",
    @SerialName("start_time") val startTime: String = "",
    @SerialName("end_time") val endTime: String = "",
    @SerialName("is_completed") val isCompleted: Boolean = false
)