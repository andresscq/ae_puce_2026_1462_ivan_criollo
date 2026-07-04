package com.pucetec.events.services

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.dto.ReservationResponse
import com.pucetec.events.entities.Attendee
import com.pucetec.events.entities.Event
import com.pucetec.events.entities.Reservation
import com.pucetec.events.exceptions.AttendeeNotFoundException
import com.pucetec.events.exceptions.EventNotFoundException
import com.pucetec.events.exceptions.ReservationAlreadyCancelledException
import com.pucetec.events.exceptions.ReservationLimitExceededException
import com.pucetec.events.exceptions.ReservationNotFoundException
import com.pucetec.events.exceptions.SoldOutException
import com.pucetec.events.mappers.toEntity
import com.pucetec.events.mappers.toResponse
import com.pucetec.events.repositories.AttendeeRepository
import com.pucetec.events.repositories.EventRepository
import com.pucetec.events.repositories.ReservationRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class ReservationService(
    private val attendeeRepository: AttendeeRepository,
    private val eventRepository: EventRepository,
    private val reservationRepository: ReservationRepository,
) {
    private val logger = LoggerFactory.getLogger(ReservationService::class.java)

    fun createReservation(request: ReservationRequest): ReservationResponse {
        logger.info("Creating reservation attendee=${request.attendeeId} event=${request.eventId}")

        val attendee = findAttendeeOrThrow(request.attendeeId)
        val event = findEventOrThrow(request.eventId)

        if (event.availableTickets <= 0) {
            logger.warn("Event sold out: eventId=${request.eventId}")
            throw SoldOutException("El evento ${event.name} está agotado.")
        }

        val activeReservationsCount = reservationRepository.countByAttendee_IdAndStatus(
            request.attendeeId,
            "ACTIVE"
        )
        if (activeReservationsCount >= 4) {
            logger.warn("Reservation limit exceeded: attendeeId=${request.attendeeId}")
            throw ReservationLimitExceededException(
                "El asistente ${attendee.name} ya tiene 4 reservas activas."
            )
        }

        event.availableTickets -= 1
        eventRepository.save(event)

        val saved = reservationRepository.save(request.toEntity(attendee, event))
        logger.info("Saved reservation with id ${saved.id}")
        return saved.toResponse()
    }

    fun cancelReservation(reservationId: Long): ReservationResponse {
        logger.info("Canceling reservation id=$reservationId")

        val reservation = findReservationOrThrow(reservationId)

        if (reservation.status == "CANCELLED") {
            logger.warn("Reservation already cancelled: id=$reservationId")
            throw ReservationAlreadyCancelledException(
                "La reserva con id $reservationId ya está cancelada."
            )
        }

        reservation.status = "CANCELLED"
        reservation.event.availableTickets += 1
        eventRepository.save(reservation.event)

        val saved = reservationRepository.save(reservation)
        logger.info("Cancelled reservation id=$reservationId")
        return saved.toResponse()
    }

    fun getAllReservations(): List<ReservationResponse> {
        logger.info("Get all reservations")
        return reservationRepository.findAll().map { it.toResponse() }
    }

    private fun findReservationOrThrow(id: Long): Reservation =
        reservationRepository.findById(id).orElseThrow {
            logger.warn("Reservation not found id=$id")
            ReservationNotFoundException("Reserva con id $id no encontrada.")
        }

    private fun findAttendeeOrThrow(id: Long): Attendee =
        attendeeRepository.findById(id).orElseThrow {
            logger.warn("Attendee not found id=$id")
            AttendeeNotFoundException("Asistente con id $id no encontrado.")
        }

    private fun findEventOrThrow(id: Long): Event =
        eventRepository.findById(id).orElseThrow {
            logger.warn("Event not found id=$id")
            EventNotFoundException("Evento con id $id no encontrado.")
        }
}
