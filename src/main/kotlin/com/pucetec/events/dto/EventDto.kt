package com.pucetec.events.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive

data class EventRequest(
    @field:NotBlank(message = "El nombre es obligatorio.")
    val name: String,

    @field:NotBlank(message = "El lugar es obligatorio.")
    val venue: String,

    @field:Positive(message = "El total de tickets debe ser mayor a 0.")
    val totalTickets: Int,
)

data class EventResponse(
    val id: Long,
    val name: String,
    val venue: String,
    val totalTickets: Int,
    val availableTickets: Int,
)
