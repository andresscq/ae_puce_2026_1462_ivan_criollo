package com.pucetec.events.controllers

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.dto.ReservationResponse
import com.pucetec.events.services.ReservationService
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/reservations")
class ReservationController(
    private val reservationService: ReservationService,
) {
    private val logger = LoggerFactory.getLogger(ReservationController::class.java)

    @PostMapping
    fun createReservation(
        @Valid @RequestBody request: ReservationRequest
    ): ResponseEntity<ReservationResponse> {
        logger.info("Creating reservation attendee=${request.attendeeId} event=${request.eventId}")
        val created = reservationService.createReservation(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(created)
    }

    @PutMapping("/{id}/cancel")
    fun cancelReservation(@PathVariable id: Long): ResponseEntity<ReservationResponse> {
        logger.info("Canceling reservation id=$id")
        return ResponseEntity.ok(reservationService.cancelReservation(id))
    }

    @GetMapping
    fun getAllReservations(): ResponseEntity<List<ReservationResponse>> {
        logger.info("Getting all reservations")
        return ResponseEntity.ok(reservationService.getAllReservations())
    }
}
