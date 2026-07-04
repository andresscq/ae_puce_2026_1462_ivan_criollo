package com.pucetec.events.dto

import jakarta.validation.constraints.NotBlank

data class AttendeeRequest(
    @field:NotBlank(message = "El nombre es obligatorio.")
    val name: String,

    @field:NotBlank(message = "El email es obligatorio.")
    val email: String,
)

data class AttendeeResponse(
    val id: Long,
    val name: String,
    val email: String,
)
