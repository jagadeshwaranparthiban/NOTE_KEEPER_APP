package com.jagadesh.noteKeepingApp.exception

import com.jagadesh.noteKeepingApp.dto.ExceptionResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(NoteNotFoundException::class)
    fun handleNoteNotFoundException(ex: NoteNotFoundException): ResponseEntity<ExceptionResponse> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ExceptionResponse(ex.message))
    }

    @ExceptionHandler(UserAlreadyExistsException::class)
    fun handleUserAlreadyExistsException(ex: UserAlreadyExistsException): ResponseEntity<ExceptionResponse> {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ExceptionResponse(ex.message))
    }

    @ExceptionHandler(UserNotFoundException::class)
    fun handleUserNotFoundException(ex: UserNotFoundException): ResponseEntity<ExceptionResponse> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ExceptionResponse(ex.message))
    }

    @ExceptionHandler(InvalidUserException::class)
    fun handleInvalidUserException(ex: InvalidUserException): ResponseEntity<ExceptionResponse> {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ExceptionResponse(ex.message))
    }

    @ExceptionHandler(InvalidRefreshTokenException::class)
    fun handleInvalidRefreshTokenException(ex: InvalidRefreshTokenException): ResponseEntity<ExceptionResponse> {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ExceptionResponse(ex.message))
    }
}