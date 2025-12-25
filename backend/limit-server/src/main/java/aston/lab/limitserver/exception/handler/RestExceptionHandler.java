package aston.lab.limitserver.exception.handler;

import aston.lab.limitserver.config.constant.ExceptionMessage;
import aston.lab.limitserver.dto.ErrorDto;
import aston.lab.limitserver.exception.LimitAlreadyExistsException;
import aston.lab.limitserver.exception.LimitNotFoundException;
import aston.lab.limitserver.exception.LoanLimitInsufficientException;
import java.util.NoSuchElementException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
@Slf4j
public class RestExceptionHandler {

    @ExceptionHandler(LimitNotFoundException.class)
    public ResponseEntity<ErrorDto> handleLimitNotFound(LimitNotFoundException e) {
        log.info("Данные не найдены: ", e);
        ErrorDto response = new ErrorDto(e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorDto> handleNoSuchElement(NoSuchElementException e) {
        log.info("Элемент не найден: {}", e.getMessage());
        ErrorDto response = new ErrorDto(ExceptionMessage.CANT_FOUND_DATA_BY_REQUEST);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler({
        LimitAlreadyExistsException.class,
    })
    public ResponseEntity<ErrorDto> handleBadRequest(Exception e) {
        log.info("Некорректный запрос ", e);
        ErrorDto response = new ErrorDto(e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler({
        MethodArgumentTypeMismatchException.class,
        HttpMessageConversionException.class,
        MethodArgumentNotValidException.class,
        HttpMessageNotReadableException.class,
        IllegalArgumentException.class,
        HttpMediaTypeNotSupportedException.class
    })
    public ResponseEntity<ErrorDto> handleArgumentTypeMismatch(Exception e) {
        log.info("Некорректный запрос ", e);
        ErrorDto response = new ErrorDto(ExceptionMessage.INVALID_REQUEST);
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

    @ExceptionHandler(LoanLimitInsufficientException.class)
    public ResponseEntity<ErrorDto> handleUnprocessableEntity(Exception e) {
        String msg = e.getMessage();
        log.info("422 {}", msg);
        ErrorDto response = new ErrorDto(e.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleServerException(Exception e) {
        log.error("Ошибка сервера ", e);
        ErrorDto response = new ErrorDto(ExceptionMessage.SERVER_ERROR);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
