package com.pucetec.exam2.services

import com.pucetec.exam2.dto.ParkingSpaceResponse
import com.pucetec.exam2.dto.TicketResponse
import com.pucetec.exam2.entities.Ticket
import com.pucetec.exam2.exceptions.SpaceNotAvailableException
import com.pucetec.exam2.exceptions.SpaceNotFoundException
import com.pucetec.exam2.exceptions.TicketAlreadyClosedException
import com.pucetec.exam2.exceptions.TicketNotFoundException
import com.pucetec.exam2.mappers.toResponse
import com.pucetec.exam2.repositories.ParkingSpaceRepository
import com.pucetec.exam2.repositories.TicketRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class ParkingService(
    private val spaceRepository: ParkingSpaceRepository,
    private val ticketRepository: TicketRepository
) {
    private val logger = LoggerFactory.getLogger(ParkingService::class.java)

    fun getAvailableSpaces(): List<ParkingSpaceResponse> {
        logger.info("Fetching available spaces")
        return spaceRepository.findByAvailableTrue().map { it.toResponse() }
    }

    fun registerEntry(plate: String, spaceId: Long): TicketResponse {
        logger.info("Registering entry for plate $plate in space $spaceId")
        val space = spaceRepository.findById(spaceId)
            .orElseThrow { SpaceNotFoundException("Space not found with id: $spaceId") }

        if (!space.available) {
            throw SpaceNotAvailableException("Space $spaceId is already occupied")
        }

        space.available = false
        spaceRepository.save(space)

        val ticket = Ticket(plate = plate, space = space)
        return ticketRepository.save(ticket).toResponse()
    }

    fun registerExit(ticketId: Long): TicketResponse {
        logger.info("Registering exit for ticket $ticketId")
        val ticket = ticketRepository.findById(ticketId)
            .orElseThrow { TicketNotFoundException("Ticket not found with id: $ticketId") }

        if (ticket.exitTime != null) {
            throw TicketAlreadyClosedException("Ticket $ticketId is already closed")
        }

        ticket.exitTime = java.time.LocalDateTime.now()
        ticket.space.available = true
        spaceRepository.save(ticket.space)

        return ticketRepository.save(ticket).toResponse()
    }
}
