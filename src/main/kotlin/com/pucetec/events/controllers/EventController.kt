package com.pucetec.events.controllers

import com.pucetec.events.dto.EventRequest
import com.pucetec.events.dto.EventResponse
import com.pucetec.events.services.EventService
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/events")
class EventController(
    private val eventService: EventService,
) {
    private val logger = LoggerFactory.getLogger(EventController::class.java)

    @PostMapping
    fun createEvent(
        @Valid @RequestBody request: EventRequest
    ): ResponseEntity<EventResponse> {
        logger.info("Creating event ${request.name}")
        val created = eventService.createEvent(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(created)
    }

    @GetMapping
    fun getAllEvents(): ResponseEntity<List<EventResponse>> {
        logger.info("Getting all events")
        return ResponseEntity.ok(eventService.getAllEvents())
    }

    @GetMapping("/{id}")
    fun getEventById(@PathVariable id: Long): ResponseEntity<EventResponse> {
        logger.info("Getting event id=$id")
        return ResponseEntity.ok(eventService.getEventById(id))
    }
}
