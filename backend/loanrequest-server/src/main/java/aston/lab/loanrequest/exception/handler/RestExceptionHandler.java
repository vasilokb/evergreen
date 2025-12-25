package aston.lab.loanrequest.exception.handler;

import aston.lab.loanrequest.configuration.constant.ExceptionMessage;
import aston.lab.loanrequest.dto.ErrorDto;
import aston.lab.loanrequest.exception.ClientNotFoundException;
import aston.lab.loanrequest.exception.DocumentBadRequestException;
import aston.lab.loanrequest.exception.DocumentNotFoundException;
import aston.lab.loanrequest.exception.FeignServerException;
import aston.lab.loanrequest.exception.InternalServerErrorException;
import aston.lab.loanrequest.exception.LimitBadRequestException;
import aston.lab.loanrequest.exception.LimitFeignServerException;
import aston.lab.loanrequest.exception.LimitServiceError;
import aston.lab.loanrequest.exception.LoanRequestStatusChangeException;
import aston.lab.loanrequest.exception.RequestNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.util.NoSuchElementException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
@Slf4j
public class RestExceptionHandler {

    @ExceptionHandler({
        LimitBadRequestException.class,
        DocumentBadRequestException.class,
        LoanRequestStatusChangeException.class,
    })
    public ResponseEntity<ErrorDto> handleBadRequestExceptions(Exception e) {
        String msg = e.getMessage();
        log.info("400 Bad Request: {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler({
        MissingServletRequestParameterException.class,
        MethodArgumentTypeMismatchException.class,
        NoResourceFoundException.class,
        IllegalArgumentException.class,
        HttpMessageConversionException.class,
        HttpMessageNotReadableException.class,
        HttpMediaTypeNotSupportedException.class,
        ConstraintViolationException.class,
        NumberFormatException.class
    })
    public ResponseEntity<ErrorDto> handleArgumentTypeMismatch(Exception e) {
        String msg = ExceptionMessage.INVALID_REQUEST;
        log.info("400 Bad Request: {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> handleValidationExceptions(MethodArgumentNotValidException e) {
        String msg = ExceptionMessage.VALIDATION_EXCEPTION;
        log.info("400 {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler({MissingRequestHeaderException.class})
    public ResponseEntity<ErrorDto> handleMissingRequestHeaderException(
            MissingRequestHeaderException e) {
        String msg = ExceptionMessage.HEADER_MISSING;
        log.info("400 Bad Request: {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler({
        RequestNotFoundException.class,
        DocumentNotFoundException.class,
        ClientNotFoundException.class,
    })
    public ResponseEntity<ErrorDto> handleNotFoundExceptions(Exception e) {
        String msg = e.getMessage();
        log.info("404 Not Found: {}", msg);
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler({
        NoSuchElementException.class,
    })
    public ResponseEntity<ErrorDto> handleRequestNotFoundException(Exception e) {
        String msg = ExceptionMessage.CANT_FOUND_DATA_BY_REQUEST;
        log.info("404 Not Found: {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler({
        FeignServerException.class,
        LimitFeignServerException.class,
        InternalServerErrorException.class,
    })
    public ResponseEntity<ErrorDto> handleServerExceptions(Exception e) {
        String msg = e.getMessage();
        log.error("500 Internal Server Error: {}", e.getMessage(), e);
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(LimitServiceError.class)
    public ResponseEntity<ErrorDto> handleServiceUnavailableExceptions(LimitServiceError e) {
        String msg = e.getMessage();
        log.error("503 Service Unavailable: {}", e.getMessage(), e);
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleException(Exception ex) {
        String msg = ExceptionMessage.SERVER_ERROR;
        log.error("Internal server error ", ex.getMessage(), ex);
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
