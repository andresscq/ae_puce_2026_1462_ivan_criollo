package com.pucetec.events.services

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.entities.Attendee
import com.pucetec.events.entities.Event
import com.pucetec.events.entities.Reservation
import com.pucetec.events.exceptions.AttendeeNotFoundException
import com.pucetec.events.exceptions.EventNotFoundException
import com.pucetec.events.exceptions.ReservationAlreadyCancelledException
import com.pucetec.events.exceptions.ReservationLimitExceededException
import com.pucetec.events.exceptions.ReservationNotFoundException
import com.pucetec.events.exceptions.SoldOutException
import com.pucetec.events.repositories.AttendeeRepository
import com.pucetec.events.repositories.EventRepository
import com.pucetec.events.repositories.ReservationRepository
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.whenever
import java.util.Optional
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@ExtendWith(value = [MockitoExtension::class])
class ReservationServiceTest {

    @Mock
    private lateinit var attendeeRepository: AttendeeRepository

    @Mock
    private lateinit var eventRepository: EventRepository

    @Mock
    private lateinit var reservationRepository: ReservationRepository

    @InjectMocks
    private lateinit var reservationService: ReservationService

    @Test
    fun `createReservation returns response when all validations pass`() {
        val request = ReservationRequest(attendeeId = 1L, eventId = 1L)
        val attendee = Attendee(id = 1L, name = "Juan Perez", email = "juan@example.com")
        val event = Event(id = 1L, name = "Concierto", venue = "Estadio", totalTickets = 100, availableTickets = 50)
        val savedReservation = Reservation(
            id = 1L,
            attendee = attendee,
            event = event,
            status = "ACTIVE"
        )
        
        whenever(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        whenever(eventRepository.findById(1L)).thenReturn(Optional.of(event))
        whenever(reservationRepository.countByAttendee_IdAndStatus(1L, "ACTIVE")).thenReturn(0L)
        whenever(eventRepository.save(any())).thenReturn(event)
        whenever(reservationRepository.save(any())).thenReturn(savedReservation)

        val response = reservationService.createReservation(request)

        assertEquals(1L, response.id)
        assertEquals("ACTIVE", response.status)
        assertEquals("Juan Perez", response.attendee.name)
        assertEquals("Concierto", response.event.name)
    }

    @Test
    fun `createReservation throws AttendeeNotFoundException when attendee does not exist`() {
        val request = ReservationRequest(attendeeId = 99L, eventId = 1L)
        
        whenever(attendeeRepository.findById(99L)).thenReturn(Optional.empty())

        assertFailsWith<AttendeeNotFoundException> {
            reservationService.createReservation(request)
        }
    }

    @Test
    fun `createReservation throws EventNotFoundException when event does not exist`() {
        val request = ReservationRequest(attendeeId = 1L, eventId = 99L)
        val attendee = Attendee(id = 1L, name = "Juan Perez", email = "juan@example.com")
        
        whenever(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        whenever(eventRepository.findById(99L)).thenReturn(Optional.empty())

        assertFailsWith<EventNotFoundException> {
            reservationService.createReservation(request)
        }
    }

    @Test
    fun `createReservation throws SoldOutException when event has no available tickets`() {
        val request = ReservationRequest(attendeeId = 1L, eventId = 1L)
        val attendee = Attendee(id = 1L, name = "Juan Perez", email = "juan@example.com")
        val event = Event(id = 1L, name = "Concierto", venue = "Estadio", totalTickets = 100, availableTickets = 0)
        
        whenever(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        whenever(eventRepository.findById(1L)).thenReturn(Optional.of(event))

        assertFailsWith<SoldOutException> {
            reservationService.createReservation(request)
        }
    }

    @Test
    fun `createReservation throws ReservationLimitExceededException when attendee has 4 active reservations`() {
        val request = ReservationRequest(attendeeId = 1L, eventId = 1L)
        val attendee = Attendee(id = 1L, name = "Juan Perez", email = "juan@example.com")
        val event = Event(id = 1L, name = "Concierto", venue = "Estadio", totalTickets = 100, availableTickets = 50)
        
        whenever(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        whenever(eventRepository.findById(1L)).thenReturn(Optional.of(event))
        whenever(reservationRepository.countByAttendee_IdAndStatus(1L, "ACTIVE")).thenReturn(4L)

        assertFailsWith<ReservationLimitExceededException> {
            reservationService.createReservation(request)
        }
    }

    @Test
    fun `cancelReservation returns response when reservation is ACTIVE`() {
        val attendee = Attendee(id = 1L, name = "Juan Perez", email = "juan@example.com")
        val event = Event(id = 1L, name = "Concierto", venue = "Estadio", totalTickets = 100, availableTickets = 49)
        val reservation = Reservation(
            id = 1L,
            attendee = attendee,
            event = event,
            status = "ACTIVE"
        )
        
        whenever(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation))
        whenever(eventRepository.save(any())).thenReturn(event)
        whenever(reservationRepository.save(any())).thenReturn(reservation)

        val response = reservationService.cancelReservation(1L)

        assertEquals(1L, response.id)
        assertEquals("CANCELLED", response.status)
    }

    @Test
    fun `cancelReservation throws ReservationNotFoundException when reservation does not exist`() {
        whenever(reservationRepository.findById(99L)).thenReturn(Optional.empty())

        assertFailsWith<ReservationNotFoundException> {
            reservationService.cancelReservation(99L)
        }
    }

    @Test
    fun `cancelReservation throws ReservationAlreadyCancelledException when reservation is already CANCELLED`() {
        val attendee = Attendee(id = 1L, name = "Juan Perez", email = "juan@example.com")
        val event = Event(id = 1L, name = "Concierto", venue = "Estadio", totalTickets = 100, availableTickets = 50)
        val reservation = Reservation(
            id = 1L,
            attendee = attendee,
            event = event,
            status = "CANCELLED"
        )
        
        whenever(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation))

        assertFailsWith<ReservationAlreadyCancelledException> {
            reservationService.cancelReservation(1L)
        }
    }

    @Test
    fun `getAllReservations returns list of reservations`() {
        val attendee = Attendee(id = 1L, name = "Juan Perez", email = "juan@example.com")
        val event = Event(id = 1L, name = "Concierto", venue = "Estadio", totalTickets = 100, availableTickets = 50)
        val reservation1 = Reservation(id = 1L, attendee = attendee, event = event, status = "ACTIVE")
        val reservation2 = Reservation(id = 2L, attendee = attendee, event = event, status = "CANCELLED")
        
        whenever(reservationRepository.findAll()).thenReturn(listOf(reservation1, reservation2))

        val responses = reservationService.getAllReservations()

        assertEquals(2, responses.size)
        assertEquals(1L, responses[0].id)
        assertEquals("ACTIVE", responses[0].status)
        assertEquals(2L, responses[1].id)
        assertEquals("CANCELLED", responses[1].status)
    }
}
