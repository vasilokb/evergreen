package aston.lab.orchestratorserver.exception;

import aston.lab.orchestratorserver.dto.ErrorDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.reactive.resource.NoResourceFoundException;
import org.springframework.web.server.ServerWebInputException;
import java.util.NoSuchElementException;

@RestControllerAdvice
@Slf4j
public class RestExceptionHandler {

    @ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            NoResourceFoundException.class,
            IllegalArgumentException.class,
            HttpMessageConversionException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ErrorDto> handleArgumentTypeMismatch(Exception e) {
        String msg = "Некорректный запрос. Проверьте параметры.";
        log.info("400 Bad Request: {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler({
            ServerWebInputException.class,
            MethodArgumentNotValidException.class,
    })
    public ResponseEntity<ErrorDto> handleValidationExceptions(Exception e) {
        String msg = "Ошибка валидации";
        log.info("400 {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorDto> handleRequestNotFoundException(Exception e) {
        String msg = "Сервер не может найти данные согласно запросу.";
        log.info("404 Not Found: {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleException(Exception e) {
        String msg = "Ошибка сервера. Повторите попытку запроса позже.";
        log.error("500 Internal server error {}", e.getMessage(), e);
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

}
