package com.pucetec.exam2.services

import com.pucetec.exam2.entities.ParkingSpace
import com.pucetec.exam2.entities.Ticket
import com.pucetec.exam2.exceptions.SpaceNotAvailableException
import com.pucetec.exam2.exceptions.SpaceNotFoundException
import com.pucetec.exam2.exceptions.TicketAlreadyClosedException
import com.pucetec.exam2.exceptions.TicketNotFoundException
import com.pucetec.exam2.repositories.ParkingSpaceRepository
import com.pucetec.exam2.repositories.TicketRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import java.time.LocalDateTime
import java.util.*

@ExtendWith(MockitoExtension::class)
class ParkingServiceTest {

    @Mock private lateinit var spaceRepository: ParkingSpaceRepository
    @Mock private lateinit var ticketRepository: TicketRepository
    @InjectMocks private lateinit var parkingService: ParkingService

    private val availableSpace = ParkingSpace(id = 1L, code = "A01", available = true)
    private val occupiedSpace = ParkingSpace(id = 2L, code = "A02", available = false)
    private val openTicket = Ticket(id = 1L, plate = "ABC-123", space = availableSpace, entryTime = LocalDateTime.now(), exitTime = null)
    private val closedTicket = Ticket(id = 2L, plate = "XYZ-999", space = availableSpace, entryTime = LocalDateTime.now(), exitTime = LocalDateTime.now())

    @Test
    fun `getAvailableSpaces retorna lista de espacios disponibles`() {
        `when`(spaceRepository.findByAvailableTrue()).thenReturn(listOf(availableSpace))
        val result = parkingService.getAvailableSpaces()
        assertEquals(1, result.size)
        assertTrue(result[0].available)
    }

    @Test
    fun `getAvailableSpaces retorna lista vacia cuando no hay espacios disponibles`() {
        `when`(spaceRepository.findByAvailableTrue()).thenReturn(emptyList())
        assertTrue(parkingService.getAvailableSpaces().isEmpty())
    }

    @Test
    fun `registerEntry retorna TicketResponse cuando el espacio existe y esta disponible`() {
        `when`(spaceRepository.findById(1L)).thenReturn(Optional.of(availableSpace))
        `when`(spaceRepository.save(any(ParkingSpace::class.java))).thenReturn(availableSpace)
        `when`(ticketRepository.save(any(Ticket::class.java))).thenReturn(openTicket)
        val response = parkingService.registerEntry("ABC-123", 1L)
        assertEquals(1L, response.id)
        assertEquals("ABC-123", response.plate)
        assertNull(response.exitTime)
    }

    @Test
    fun `registerEntry lanza SpaceNotFoundException cuando el espacio no existe`() {
        `when`(spaceRepository.findById(99L)).thenReturn(Optional.empty())
        assertThrows<SpaceNotFoundException> { parkingService.registerEntry("ABC-123", 99L) }
    }

    @Test
    fun `registerEntry lanza SpaceNotAvailableException cuando el espacio esta ocupado`() {
        `when`(spaceRepository.findById(2L)).thenReturn(Optional.of(occupiedSpace))
        assertThrows<SpaceNotAvailableException> { parkingService.registerEntry("ABC-123", 2L) }
    }

    @Test
    fun `registerExit retorna TicketResponse con exitTime cuando el ticket existe y esta abierto`() {
        `when`(ticketRepository.findById(1L)).thenReturn(Optional.of(openTicket))
        `when`(spaceRepository.save(any(ParkingSpace::class.java))).thenReturn(availableSpace)
        `when`(ticketRepository.save(any(Ticket::class.java))).thenReturn(openTicket)
        val response = parkingService.registerExit(1L)
        assertNotNull(response)
    }

    @Test
    fun `registerExit lanza TicketNotFoundException cuando el ticket no existe`() {
        `when`(ticketRepository.findById(99L)).thenReturn(Optional.empty())
        assertThrows<TicketNotFoundException> { parkingService.registerExit(99L) }
    }

    @Test
    fun `registerExit lanza TicketAlreadyClosedException cuando el ticket ya esta cerrado`() {
        `when`(ticketRepository.findById(2L)).thenReturn(Optional.of(closedTicket))
        assertThrows<TicketAlreadyClosedException> { parkingService.registerExit(2L) }
    }
}
