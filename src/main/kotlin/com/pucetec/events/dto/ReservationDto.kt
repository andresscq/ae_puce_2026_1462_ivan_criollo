package com.pucetec.events.dto

import jakarta.validation.constraints.NotNull

data class ReservationRequest(
    @field:NotNull(message = "El attendeeId es obligatorio.")
    val attendeeId: Long,

    @field:NotNull(message = "El eventId es obligatorio.")
    val eventId: Long,
)

data class ReservationResponse(
    val id: Long,
    val createdAt: String,
    val status: String,
    val attendee: AttendeeResponse,
    val event: EventResponse,
)
