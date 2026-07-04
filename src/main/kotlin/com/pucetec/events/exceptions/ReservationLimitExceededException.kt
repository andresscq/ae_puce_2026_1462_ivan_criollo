package com.pucetec.events.exceptions

class ReservationLimitExceededException(
    override val message: String,
) : RuntimeException()
