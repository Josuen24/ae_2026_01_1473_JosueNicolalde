package com.pucetec.exam2.exceptions

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

data class ExceptionResponse(val message: String, val source: String)

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(SpaceNotFoundException::class)
    fun handleSpaceNotFound(ex: SpaceNotFoundException) =
        ResponseEntity(ExceptionResponse(ex.message ?: "", "SpaceNotFoundException"), HttpStatus.NOT_FOUND)

    @ExceptionHandler(TicketNotFoundException::class)
    fun handleTicketNotFound(ex: TicketNotFoundException) =
        ResponseEntity(ExceptionResponse(ex.message ?: "", "TicketNotFoundException"), HttpStatus.NOT_FOUND)

    @ExceptionHandler(SpaceNotAvailableException::class)
    fun handleSpaceNotAvailable(ex: SpaceNotAvailableException) =
        ResponseEntity(ExceptionResponse(ex.message ?: "", "SpaceNotAvailableException"), HttpStatus.CONFLICT)

    @ExceptionHandler(TicketAlreadyClosedException::class)
    fun handleTicketAlreadyClosed(ex: TicketAlreadyClosedException) =
        ResponseEntity(ExceptionResponse(ex.message ?: "", "TicketAlreadyClosedException"), HttpStatus.CONFLICT)
}
