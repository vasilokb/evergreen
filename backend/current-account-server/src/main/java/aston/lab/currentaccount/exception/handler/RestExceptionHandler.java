package aston.lab.currentaccount.exception.handler;

import aston.lab.currentaccount.dto.ErrorConflictDto;
import aston.lab.currentaccount.dto.ErrorDto;
import aston.lab.currentaccount.exception.*;
import aston.lab.currentaccount.util.MessageUtils;
import feign.FeignException;
import aston.lab.currentaccount.exception.BankAccountStatusException;
import aston.lab.currentaccount.exception.InvalidReferenceException;
import aston.lab.currentaccount.exception.MissingFilterParameterException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.NoSuchElementException;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class RestExceptionHandler {

    private final MessageUtils messageUtils;

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            NoResourceFoundException.class,
            IllegalArgumentException.class,
            HttpMessageConversionException.class,
            HttpMessageNotReadableException.class,
            HttpMediaTypeNotSupportedException.class,
            InvalidReferenceException.class,
            MissingRequestHeaderException.class
    })
    public ResponseEntity<ErrorDto> handleArgumentTypeMismatch(Exception e) {
        String msg = "Некорректный запрос. Проверьте параметры.";
        log.info("400 Bad Request: {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> handleValidationExceptions(MethodArgumentNotValidException e) {
        String msg = "Ошибка валидации";
        log.info("400 {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler({
            MissingFilterParameterException.class
    })
    public ResponseEntity<ErrorDto> handleBadRequestExceptionWithMessage(MissingFilterParameterException e) {
        String msg = e.getMessage();
        log.info("400 Bad Request: {}", msg);
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler({
            NoSuchElementException.class
    })
    public ResponseEntity<ErrorDto> handleRequestNotFoundException(Exception e) {
        String msg = "Сервер не может найти данные согласно запросу.";
        log.info("404 Not Found: {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler({
            EntityNotFoundException.class
    })
    public ResponseEntity<ErrorDto> handleNotFoundExceptionWithMessage(Exception e) {
        String msg = e.getMessage();
        log.info("404 Not Found: {}", msg);
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorDto> handleNotFoundException(NotFoundException e) {
        log.error("Элемент не найден в БД");
        ErrorDto response = new ErrorDto(e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(BankAccountStatusException.class)
    public ResponseEntity<ErrorDto> handleConflictException(Exception e) {
        String msg = e.getMessage();
        log.info("{}: {}", messageUtils.getMessage("log.conflict.status"), e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleException(Exception ex) {
        String msg = "Ошибка сервера. Повторите попытку запроса позже.";
        log.error("500 Internal server error {}", ex.getMessage(), ex);
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(AccountConflictException.class)
    public ResponseEntity<ErrorDto> handleConflict(AccountConflictException ex) {
        ErrorDto response = new ErrorDto(ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(ClientStatusConflictException.class)
    public ResponseEntity<ErrorConflictDto> handleClientStatusConflict(ClientStatusConflictException e) {
        log.info("Нельзя изменить статус клиента.", e);
        ErrorConflictDto response = new ErrorConflictDto(e.getClientStatus(), e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(StatementPeriodException.class)
    public ResponseEntity<ErrorDto> handleStatementPeriodException(StatementPeriodException e) {
        String msg = e.getMessage();
        log.error("400 Bad Request: {}", msg);
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorDto> handleFeignException(FeignException e) {
        String msg = "Ошибка внешнего сервиса: " + e.getMessage();
        log.error("Feign error {}: {}", e.status(), e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(e.status()).body(response);
    }

    @ExceptionHandler(AccountNotAwaitingConfirmation.class)
    public ResponseEntity<ErrorDto> handleAccountNotAwaitingConfirmation(AccountNotAwaitingConfirmation e) {
        String msg = e.getMessage();
        log.error("400 Bad Request: {}", msg);
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
}