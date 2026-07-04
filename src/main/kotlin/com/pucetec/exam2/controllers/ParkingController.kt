package com.pucetec.exam2.controllers

import com.pucetec.exam2.dto.EntryRequest
import com.pucetec.exam2.dto.ParkingSpaceResponse
import com.pucetec.exam2.dto.TicketResponse
import com.pucetec.exam2.services.ParkingService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api")
class ParkingController(private val parkingService: ParkingService) {

    @GetMapping("/spaces/available")
    fun getAvailableSpaces(): ResponseEntity<List<ParkingSpaceResponse>> =
        ResponseEntity.ok(parkingService.getAvailableSpaces())

    @PostMapping("/entry")
    fun registerEntry(@RequestBody request: EntryRequest): ResponseEntity<TicketResponse> =
        ResponseEntity(parkingService.registerEntry(request.plate, request.spaceId), HttpStatus.CREATED)

    @PutMapping("/exit/{ticketId}")
    fun registerExit(@PathVariable ticketId: Long): ResponseEntity<TicketResponse> =
        ResponseEntity.ok(parkingService.registerExit(ticketId))
}
