package com.pucetec.events.services

import com.pucetec.events.dto.AttendeeRequest
import com.pucetec.events.dto.AttendeeResponse
import com.pucetec.events.entities.Attendee
import com.pucetec.events.exceptions.AttendeeNotFoundException
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.mappers.toEntity
import com.pucetec.events.mappers.toResponse
import com.pucetec.events.repositories.AttendeeRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class AttendeeService(
    private val attendeeRepository: AttendeeRepository,
) {
    private val logger = LoggerFactory.getLogger(AttendeeService::class.java)

    fun createAttendee(request: AttendeeRequest): AttendeeResponse {
        logger.info("Creating attendee ${request.name}")

        if (request.name.isBlank()) {
            logger.warn("Attempted to create attendee with blank name")
            throw BlankFieldException("El nombre del asistente no puede estar en blanco.")
        }

        if (request.email.isBlank()) {
            logger.warn("Attempted to create attendee with blank email")
            throw BlankFieldException("El email del asistente no puede estar en blanco.")
        }

        val saved = attendeeRepository.save(request.toEntity())
        logger.info("Saved attendee with id ${saved.id}")
        return saved.toResponse()
    }

    fun getAllAttendees(): List<AttendeeResponse> {
        logger.info("Get all attendees")
        return attendeeRepository.findAll().map { it.toResponse() }
    }

    fun getAttendeeById(id: Long): AttendeeResponse {
        logger.info("Get attendee id=$id")
        return findAttendeeOrThrow(id).toResponse()
    }

    private fun findAttendeeOrThrow(id: Long): Attendee =
        attendeeRepository.findById(id).orElseThrow {
            logger.warn("Attendee not found id=$id")
            AttendeeNotFoundException("Asistente con id $id no encontrado.")
        }
}
