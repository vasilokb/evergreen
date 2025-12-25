package aston.lab.notificationsserver.exception.handler

import aston.lab.notificationsserver.dto.response.CustomError
import aston.lab.notificationsserver.exception.UnauthorizedException
import aston.lab.notificationsserver.exception.UserRoleException
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MissingRequestHeaderException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@ControllerAdvice
class GlobalExceptionHandler : ResponseEntityExceptionHandler() {

    @ExceptionHandler(UserRoleException::class)
    fun handlerUserRoleException(ex: UserRoleException): ResponseEntity<CustomError> {

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .contentType(MediaType.APPLICATION_JSON)
            .body(CustomError("FORBIDDEN", ex.message))
    }

    @ExceptionHandler(UnauthorizedException::class)
    fun handlerUnauthorizedException(ex: UnauthorizedException): ResponseEntity<CustomError> {

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .contentType(MediaType.APPLICATION_JSON)
            .body(CustomError("UNAUTHORIZED", ex.message))
    }

    @ExceptionHandler(MissingRequestHeaderException::class)
    fun handleMissingRequestHeaderException(ex: MissingRequestHeaderException): ResponseEntity<CustomError> {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .contentType(MediaType.APPLICATION_JSON)
            .body(CustomError("BAD_REQUEST", ex.message))
    }

    @ExceptionHandler(Exception::class)
    fun handleUncaughtException(ex: Exception): ResponseEntity<CustomError> {

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .contentType(MediaType.APPLICATION_JSON)
            .body(CustomError("INTERNAL_SERVER_ERROR", ex.message))
    }
}
