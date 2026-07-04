package com.pucetec.events.controllers

import com.pucetec.events.dto.AttendeeRequest
import com.pucetec.events.dto.AttendeeResponse
import com.pucetec.events.services.AttendeeService
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/attendees")
class AttendeeController(
    private val attendeeService: AttendeeService,
) {
    private val logger = LoggerFactory.getLogger(AttendeeController::class.java)

    @PostMapping
    fun createAttendee(
        @Valid @RequestBody request: AttendeeRequest
    ): ResponseEntity<AttendeeResponse> {
        logger.info("Creating attendee ${request.name}")
        val created = attendeeService.createAttendee(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(created)
    }
}
