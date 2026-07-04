package com.pucetec.events.services

import com.pucetec.events.dto.EventRequest
import com.pucetec.events.dto.EventResponse
import com.pucetec.events.entities.Event
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.exceptions.EventNotFoundException
import com.pucetec.events.exceptions.InvalidCapacityException
import com.pucetec.events.mappers.toEntity
import com.pucetec.events.mappers.toResponse
import com.pucetec.events.repositories.EventRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class EventService(
    private val eventRepository: EventRepository,
) {
    private val logger = LoggerFactory.getLogger(EventService::class.java)

    fun createEvent(request: EventRequest): EventResponse {
        logger.info("Creating event ${request.name}")

        if (request.name.isBlank()) {
            logger.warn("Attempted to create event with blank name")
            throw BlankFieldException("El nombre del evento no puede estar en blanco.")
        }

        if (request.venue.isBlank()) {
            logger.warn("Attempted to create event with blank venue")
            throw BlankFieldException("El lugar del evento no puede estar en blanco.")
        }

        if (request.totalTickets < 1) {
            logger.warn("Attempted to create event with invalid capacity: ${request.totalTickets}")
            throw InvalidCapacityException("El total de tickets debe ser mayor a 0.")
        }

        val saved = eventRepository.save(request.toEntity())
        logger.info("Saved event with id ${saved.id}")
        return saved.toResponse()
    }

    fun getAllEvents(): List<EventResponse> {
        logger.info("Get all events")
        return eventRepository.findAll().map { it.toResponse() }
    }

    fun getEventById(id: Long): EventResponse {
        logger.info("Get event id=$id")
        return findEventOrThrow(id).toResponse()
    }

    private fun findEventOrThrow(id: Long): Event =
        eventRepository.findById(id).orElseThrow {
            logger.warn("Event not found id=$id")
            EventNotFoundException("Evento con id $id no encontrado.")
        }
}
