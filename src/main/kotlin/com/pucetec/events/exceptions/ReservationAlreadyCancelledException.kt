package com.pucetec.events.exceptions

class ReservationAlreadyCancelledException(
    override val message: String,
) : RuntimeException()
