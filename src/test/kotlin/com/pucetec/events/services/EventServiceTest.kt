package com.pucetec.events.services

import com.pucetec.events.dto.EventRequest
import com.pucetec.events.entities.Event
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.exceptions.EventNotFoundException
import com.pucetec.events.exceptions.InvalidCapacityException
import com.pucetec.events.repositories.EventRepository
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import java.util.Optional
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@ExtendWith(value = [MockitoExtension::class])
class EventServiceTest {

    @Mock
    private lateinit var eventRepository: EventRepository

    @InjectMocks
    private lateinit var eventService: EventService

    @Test
    fun `createEvent returns response when all fields are valid`() {
        val request = EventRequest(name = "Concierto Rock", venue = "Estadio", totalTickets = 100)
        val savedEvent = Event(id = 1L, name = "Concierto Rock", venue = "Estadio", totalTickets = 100, availableTickets = 100)
        whenever(eventRepository.save(any())).thenReturn(savedEvent)

        val response = eventService.createEvent(request)

        assertEquals(1L, response.id)
        assertEquals("Concierto Rock", response.name)
        assertEquals("Estadio", response.venue)
        assertEquals(100, response.totalTickets)
        assertEquals(100, response.availableTickets)
    }

    @Test
    fun `createEvent throws BlankFieldException when name is blank`() {
        val request = EventRequest(name = "", venue = "Estadio", totalTickets = 100)

        assertFailsWith<BlankFieldException> {
            eventService.createEvent(request)
        }
    }

    @Test
    fun `createEvent throws BlankFieldException when venue is blank`() {
        val request = EventRequest(name = "Concierto", venue = "", totalTickets = 100)

        assertFailsWith<BlankFieldException> {
            eventService.createEvent(request)
        }
    }

    @Test
    fun `createEvent throws InvalidCapacityException when totalTickets is less than 1`() {
        val request = EventRequest(name = "Concierto", venue = "Estadio", totalTickets = 0)

        assertFailsWith<InvalidCapacityException> {
            eventService.createEvent(request)
        }
    }

    @Test
    fun `getAllEvents returns list of events`() {
        val event1 = Event(id = 1L, name = "Concierto Rock", venue = "Estadio", totalTickets = 100, availableTickets = 100)
        val event2 = Event(id = 2L, name = "Festival", venue = "Parque", totalTickets = 200, availableTickets = 200)
        whenever(eventRepository.findAll()).thenReturn(listOf(event1, event2))

        val responses = eventService.getAllEvents()

        assertEquals(2, responses.size)
        assertEquals(1L, responses[0].id)
        assertEquals("Concierto Rock", responses[0].name)
        assertEquals(2L, responses[1].id)
        assertEquals("Festival", responses[1].name)
    }

    @Test
    fun `getEventById returns event when exists`() {
        val event = Event(id = 1L, name = "Concierto Rock", venue = "Estadio", totalTickets = 100, availableTickets = 100)
        whenever(eventRepository.findById(1L)).thenReturn(Optional.of(event))

        val response = eventService.getEventById(1L)

        assertEquals(1L, response.id)
        assertEquals("Concierto Rock", response.name)
    }

    @Test
    fun `getEventById throws EventNotFoundException when not exists`() {
        whenever(eventRepository.findById(99L)).thenReturn(Optional.empty())

        assertFailsWith<EventNotFoundException> {
            eventService.getEventById(99L)
        }
    }
}
