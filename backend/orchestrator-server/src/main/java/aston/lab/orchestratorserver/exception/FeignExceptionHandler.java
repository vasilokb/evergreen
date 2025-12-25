package aston.lab.orchestratorserver.exception;

import aston.lab.orchestratorserver.dto.ErrorDto;
import feign.FeignException;
import java.net.SocketTimeoutException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class FeignExceptionHandler {

    @ExceptionHandler(FeignException.BadRequest.class)
    public ResponseEntity<ErrorDto> handleBadRequestException(Exception e) {
        String msg = "Некорректный запрос. Проверьте параметры.";
        log.info("400 Bad Request: {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<ErrorDto> handleNotFoundException(Exception e) {
        String msg = "Сервер не может найти данные согласно запросу.";
        log.info("404 Not Found {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(FeignException.InternalServerError.class)
    public ResponseEntity<ErrorDto> handleInternalServerErrorException(Exception e) {
        String msg = "Внутренняя ошибка сервера";
        log.info("500 Internal Server Error: {}", e.getMessage());
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorDto> handleFeignException(Exception e) {
        if (e.getCause() instanceof SocketTimeoutException) {
            String msg = "Время ожидания истекло. Повторите попытку позже";
            ErrorDto response = ErrorDto.builder().message(msg).build();
            return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body(response);
        }

        String msg = "Ошибка сервера. Повторите попытку запроса позже.";
        log.error("500 Internal server error {}", e.getMessage(), e);
        ErrorDto response = ErrorDto.builder().message(msg).build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
