package com.pucetec.events.services

import com.pucetec.events.dto.AttendeeRequest
import com.pucetec.events.entities.Attendee
import com.pucetec.events.exceptions.AttendeeNotFoundException
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.repositories.AttendeeRepository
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
class AttendeeServiceTest {

    @Mock
    private lateinit var attendeeRepository: AttendeeRepository

    @InjectMocks
    private lateinit var attendeeService: AttendeeService

    @Test
    fun `createAttendee returns response when all fields are valid`() {
        val request = AttendeeRequest(name = "Juan Perez", email = "juan@example.com")
        val savedAttendee = Attendee(id = 1L, name = "Juan Perez", email = "juan@example.com")
        whenever(attendeeRepository.save(any())).thenReturn(savedAttendee)

        val response = attendeeService.createAttendee(request)

        assertEquals(1L, response.id)
        assertEquals("Juan Perez", response.name)
        assertEquals("juan@example.com", response.email)
    }

    @Test
    fun `createAttendee throws BlankFieldException when name is blank`() {
        val request = AttendeeRequest(name = "", email = "juan@example.com")

        assertFailsWith<BlankFieldException> {
            attendeeService.createAttendee(request)
        }
    }

    @Test
    fun `createAttendee throws BlankFieldException when email is blank`() {
        val request = AttendeeRequest(name = "Juan Perez", email = "")

        assertFailsWith<BlankFieldException> {
            attendeeService.createAttendee(request)
        }
    }

    @Test
    fun `getAllAttendees returns list of attendees`() {
        val attendee1 = Attendee(id = 1L, name = "Juan Perez", email = "juan@example.com")
        val attendee2 = Attendee(id = 2L, name = "Maria Lopez", email = "maria@example.com")
        whenever(attendeeRepository.findAll()).thenReturn(listOf(attendee1, attendee2))

        val responses = attendeeService.getAllAttendees()

        assertEquals(2, responses.size)
        assertEquals(1L, responses[0].id)
        assertEquals("Juan Perez", responses[0].name)
        assertEquals(2L, responses[1].id)
        assertEquals("Maria Lopez", responses[1].name)
    }

    @Test
    fun `getAttendeeById returns attendee when exists`() {
        val attendee = Attendee(id = 1L, name = "Juan Perez", email = "juan@example.com")
        whenever(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))

        val response = attendeeService.getAttendeeById(1L)

        assertEquals(1L, response.id)
        assertEquals("Juan Perez", response.name)
    }

    @Test
    fun `getAttendeeById throws AttendeeNotFoundException when not exists`() {
        whenever(attendeeRepository.findById(99L)).thenReturn(Optional.empty())

        assertFailsWith<AttendeeNotFoundException> {
            attendeeService.getAttendeeById(99L)
        }
    }
}
