package aston.lab.docstorage.exception.handler;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import lombok.extern.slf4j.Slf4j;
import aston.lab.docstorage.dto.ErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
@Slf4j
public class RestExceptionHandler {

    @ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            MethodArgumentNotValidException.class,
            IllegalArgumentException.class,
    })
    public ResponseEntity<ErrorDto> handleBadRequestException(Exception e) {
        String msg = "Некорректный запрос. Проверьте параметры.";
        log.info("400 Bad Request: {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler({
            EntityNotFoundException.class
    })
    public ResponseEntity<ErrorDto> handleNotFoundException(Exception e) {
        String msg = "Сервер не может найти данные согласно запросу.";
        log.info("404 Not Found: {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorDto> handleRuntimeException(Exception e) {
        String msg = "Ошибка сервера. Повторите попытку запроса позже.";
        log.error("500 Internal server error {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
