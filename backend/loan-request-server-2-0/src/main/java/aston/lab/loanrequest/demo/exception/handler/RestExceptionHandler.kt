package aston.lab.loanrequest.demo.exception.handler

import aston.lab.loanrequest.demo.exception.FilteredDataNotFoundException
import aston.lab.loanrequest.demo.exception.RequestNotFoundException
import aston.lab.loanrequest.demo.exception.LoanRequestStatusChangeException
import aston.lab.loanrequest.demo.exception.KafkaTopicNotExistException
import aston.lab.loanrequest.dto.ErrorDto
import feign.FeignException
import jakarta.persistence.EntityNotFoundException
import jakarta.validation.ConstraintViolationException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

@RestControllerAdvice
class RestExceptionHandler {

    private val log = LoggerFactory.getLogger(RestExceptionHandler::class.java)

    @ExceptionHandler(FilteredDataNotFoundException::class)
    fun handleFilteredDataNotFoundException(e: FilteredDataNotFoundException): ResponseEntity<Void> {
        log.info("204 No Content: {}", e.message)
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build()
    }

    @ExceptionHandler(
        IllegalArgumentException::class,
        FeignException.BadRequest::class,
        MethodArgumentTypeMismatchException::class,
        MethodArgumentNotValidException::class,
        HttpMessageNotReadableException::class,
        MissingServletRequestParameterException::class,
        ConstraintViolationException::class,
        MissingServletRequestParameterException::class,
        LoanRequestStatusChangeException::class,
    )
    fun handleArgumentTypeMismatch(e: Exception): ResponseEntity<ErrorDto> {
        val msg = "Некорректный запрос. Проверьте параметры."
        log.info("400 Bad Request: {}", e.message)
        val response = ErrorDto(msg)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response)
    }

    @ExceptionHandler(
        NoSuchElementException::class,
        FeignException.NotFound::class,
        RequestNotFoundException::class,
        EntityNotFoundException::class,
        RequestNotFoundException::class,
    )
    fun handleRequestNotFoundException(e: Exception): ResponseEntity<ErrorDto> {
        val msg = "Сервер не может найти данные согласно запросу."
        log.info("404 Not Found: {}", e.message)
        val response = ErrorDto(msg)
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response)
    }

    @ExceptionHandler(
        FeignException.InternalServerError::class,
        HttpServerErrorException.InternalServerError::class,
        KafkaTopicNotExistException::class,
    )
    fun handleServerExceptions(e: Exception): ResponseEntity<ErrorDto> {
        val msg = "Ошибка сервера. Повторите попытку запроса позже."
        log.error("500 Internal Server Error: {}", e.message, e)
        val response = ErrorDto(msg)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response)
    }

    @ExceptionHandler(Exception::class)
    fun handleException(e: Exception): ResponseEntity<ErrorDto> {
        val msg = "Ошибка сервера. Повторите попытку запроса позже."
        log.error("Internal server error: {}", e.message, e)
        val response = ErrorDto(msg)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response)
    }

}