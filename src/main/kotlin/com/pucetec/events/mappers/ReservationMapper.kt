package com.pucetec.events.mappers

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.dto.ReservationResponse
import com.pucetec.events.entities.Attendee
import com.pucetec.events.entities.Event
import com.pucetec.events.entities.Reservation

fun ReservationRequest.toEntity(attendee: Attendee, event: Event) = Reservation(
    attendee = attendee,
    event = event,
    status = "ACTIVE"
)

fun Reservation.toResponse() = ReservationResponse(
    id = this.id,
    createdAt = this.createdAt.toString(),
    status = this.status,
    attendee = this.attendee.toResponse(),
    event = this.event.toResponse()
)
