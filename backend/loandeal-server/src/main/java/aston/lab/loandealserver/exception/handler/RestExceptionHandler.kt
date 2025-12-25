package aston.lab.loandealserver.exception.handler

import aston.lab.loandealserver.dto.ErrorDto
import aston.lab.loandealserver.exception.CurAccNotFoundException
import aston.lab.loandealserver.exception.InvalidUuidException
import aston.lab.loandealserver.exception.LoanDealNotFoundException
import aston.lab.loandealserver.exception.LoanDealStatusValidationException
import jakarta.persistence.EntityNotFoundException
import jakarta.validation.ConstraintDeclarationException
import jakarta.validation.ConstraintViolationException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingPathVariableException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.servlet.resource.NoResourceFoundException

@RestControllerAdvice
class RestExceptionHandler {

    companion object {
        private val log: Logger = LoggerFactory.getLogger(RestExceptionHandler::class.java)
    }

    @ExceptionHandler(
        MethodArgumentNotValidException::class,
        MethodArgumentTypeMismatchException::class,
        IllegalArgumentException::class,
        MissingPathVariableException::class,
        HttpMessageNotReadableException::class,
        HttpMediaTypeNotSupportedException::class,
        ConstraintDeclarationException::class,
        ConstraintViolationException::class,
        InvalidUuidException::class
    )
    fun handleValidationExceptions(e: Exception): ResponseEntity<ErrorDto> {
        val msg = "Некорректный запрос. Проверьте параметры"
        log.info("400 {}", e.message, e)
        val response = ErrorDto(msg)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response)
    }

    // нет в описании, но довелось столкнуться, не знаю на сколько правильно, что так добавила
    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleValidationExceptions(e: DataIntegrityViolationException): ResponseEntity<ErrorDto> {
        val msg = "Дублирование уникального ключа"
        log.info("400 {}", e.message, e)
        val response = ErrorDto(msg)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response)
    }

    @ExceptionHandler(
        EntityNotFoundException::class,
        LoanDealNotFoundException::class,
        CurAccNotFoundException::class
    )
    fun handleEntityNotFound(e: Exception): ResponseEntity<ErrorDto> {
        log.info("404 {}", e.message, e)
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorDto(e.message))
    }

    @ExceptionHandler(NoResourceFoundException::class)
    fun handleNoResourceFound(e: NoResourceFoundException): ResponseEntity<ErrorDto> {
        val response = ErrorDto("Ресурс не найден: ${e.resourcePath}")
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response)
    }

    @ExceptionHandler(LoanDealStatusValidationException::class)
    fun handleLoanDealStatusValidationException(
        e: LoanDealStatusValidationException
    ): ResponseEntity<ErrorDto> {
        log.info("422 {}", e.message, e)
        val response = ErrorDto(e.message)
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response)
    }

    @ExceptionHandler(Exception::class)
    fun handleRuntimeException(e: RuntimeException): ResponseEntity<ErrorDto> {
        val msg = "Ошибка сервера. Повторите попытку позже"
        log.error("500 {}", e.message, e)
        val response = ErrorDto(msg)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response)
    }
}
