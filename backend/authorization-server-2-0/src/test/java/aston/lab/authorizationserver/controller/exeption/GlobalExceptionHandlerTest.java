package aston.lab.authorizationserver.controller.exeption;

import aston.lab.authorizationserver.exception.AccountNotFoundException;
import aston.lab.authorizationserver.exception.AragonHashDecodeEncodeException;
import aston.lab.authorizationserver.exception.ConflictException;
import aston.lab.authorizationserver.exception.PasswordUsedEarlierException;
import aston.lab.authorizationserver.exception.UnauthorizedException;
import aston.lab.authorizationserver.exception.handler.GlobalExceptionHandler;
import aston.lab.authorizationserver.exception.response.ErrorResponse;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    @Test
    @DisplayName("Обработка IllegalArgumentException")
    void handleIllegalArgumentException_ShouldReturnBadRequest() {

        IllegalArgumentException ex = new IllegalArgumentException("Некорректный аргумент");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleIllegalArgumentException(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

    }

    @Test
    @DisplayName("Обработка PasswordUsedEarlierException")
    void handlePasswordUsedEarlierException_ShouldReturnBadRequest() {

        PasswordUsedEarlierException ex = new PasswordUsedEarlierException();

        ResponseEntity<ErrorResponse> response = exceptionHandler.handlePasswordUsedEarlierException(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

    }

    @Test
    @DisplayName("Обработка TokenInvalidException")
    void handleTokenInvalidException_ShouldReturnUnauthorized() {

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleTokenInvalidException();

        assertNotNull(response);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

    }

    @Test
    @DisplayName("Обработка TokenExpiredException")
    void handleTokenExpiredException_ShouldReturnUnauthorized() {

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleTokenExpiredException();

        assertNotNull(response);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

    }

    @Test
    @DisplayName("Обработка AccountNotFoundException")
    void handleEmployeeNotFoundException_ShouldReturnNotFound() {

        AccountNotFoundException ex = new AccountNotFoundException("Аккаунт не найден");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleEmployeeNotFoundException(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

    }

    @Test
    @DisplayName("Обработка AccountBlockedException")
    void handleAccountBlockedException_ShouldReturnForbidden() {

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleAccountBlockedException();

        assertNotNull(response);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());

    }

    @Test
    @DisplayName("Обработка TokenRevokedException")
    void handleTokenRevokedException_ShouldReturnForbidden() {

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleTokenRevokedException();

        assertNotNull(response);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());

    }

    @Test
    @DisplayName("Обработка TooManyAttemptsException")
    void handleTooManyAttemptsException_ShouldReturnTooManyRequests() {

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleTooManyAttemptsException();

        assertNotNull(response);
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, response.getStatusCode());

    }

    @Test
    @DisplayName("Обработка HttpMessageNotReadableException")
    void handleHttpMessageNotReadableException_ShouldReturnBadRequest() {

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleHttpMessageNotReadableException();

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

    }

    @Test
    @DisplayName("Обработка EntityNotFoundException")
    void handleEntityNotFoundException_ShouldReturnNotFound() {

        EntityNotFoundException ex = new EntityNotFoundException("Сущность не найдена");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleEntityNotFoundException(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

    }

    @Test
    @DisplayName("Проверка структуры ErrorResponse")
    void buildErrorResponse_ShouldCreateCorrectErrorResponse() {

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleTokenInvalidException();

        assertNotNull(response.getBody());
    }

    @Test
    @DisplayName("Обработка ConflictException")
    void handleConflictException_ShouldReturnConflict() {

        ConflictException ex = new ConflictException("Конфликт данных");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleConflictException(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    @DisplayName("Обработка UnauthorizedException")
    void handleUnauthorizedException_ShouldReturnUnauthorized() {

        UnauthorizedException ex = new UnauthorizedException("Неавторизованный доступ");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleUnauthorizedException(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

    }

    @Test
    @DisplayName("Обработка AragonHashDecodeEncodeException")
    void handleAragonHashDecodeEncodeException_ShouldReturnInternalServerError() {

        AragonHashDecodeEncodeException ex = new AragonHashDecodeEncodeException("Ошибка хэширования");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleAragonHashDecodeEncodeException(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

    }

}