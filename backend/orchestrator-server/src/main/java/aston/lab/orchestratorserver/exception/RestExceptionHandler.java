package aston.lab.orchestratorserver.exception;

import aston.lab.orchestratorserver.config.constant.ExceptionMessage;
import aston.lab.orchestratorserver.dto.ErrorDto;
import feign.FeignException;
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

    @ExceptionHandler(FilteredDataNotFoundException.class)
    public ResponseEntity<Void> handleFilteredDataNotFoundException(
            FilteredDataNotFoundException e) {
        log.info("204 No Content: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @ExceptionHandler({
        MissingServletRequestParameterException.class,
        MethodArgumentTypeMismatchException.class,
        NoResourceFoundException.class,
        IllegalArgumentException.class,
        HttpMessageConversionException.class,
        HttpMessageNotReadableException.class,
        HttpMediaTypeNotSupportedException.class,
        HttpMediaTypeNotSupportedException.class,
        ConstraintViolationException.class,
        FeignException.BadRequest.class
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
        NoSuchElementException.class,
        FeignException.NotFound.class,
        DataNotFoundException.class,
    })
    public ResponseEntity<ErrorDto> handleRequestNotFoundException(Exception e) {
        String msg = ExceptionMessage.CANT_FOUND_DATA_BY_REQUEST;
        log.info("404 Not Found: {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler({Exception.class, FeignException.InternalServerError.class})
    public ResponseEntity<ErrorDto> handleException(Exception ex) {
        String msg = ExceptionMessage.SERVER_ERROR;
        log.error("500 Internal server error {}", ex.getMessage(), ex);
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
