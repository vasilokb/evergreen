package aston.lab.authorizationserver.exception.handler;

import aston.lab.authorizationserver.exception.AccountBlockedException;
import aston.lab.authorizationserver.exception.AccountNotFoundException;
import aston.lab.authorizationserver.exception.AragonHashDecodeEncodeException;
import aston.lab.authorizationserver.exception.ConflictException;
import aston.lab.authorizationserver.exception.PasswordUsedEarlierException;
import aston.lab.authorizationserver.exception.TokenInvalidException;
import aston.lab.authorizationserver.exception.TokenRevokedException;
import aston.lab.authorizationserver.exception.TooManyAttemptsException;
import aston.lab.authorizationserver.exception.UnauthorizedException;
import aston.lab.authorizationserver.exception.response.ErrorResponse;
import com.auth0.jwt.exceptions.TokenExpiredException;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Comparator;
import java.util.stream.Collectors;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(PasswordUsedEarlierException.class)
    public ResponseEntity<ErrorResponse> handlePasswordUsedEarlierException(PasswordUsedEarlierException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(AragonHashDecodeEncodeException.class)
    public ResponseEntity<ErrorResponse> handleAragonHashDecodeEncodeException(AragonHashDecodeEncodeException ex) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    @ExceptionHandler(TokenInvalidException.class)
    public ResponseEntity<ErrorResponse> handleTokenInvalidException() {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Некорректный токен");
    }

    @ExceptionHandler(TokenExpiredException.class)
    public ResponseEntity<ErrorResponse> handleTokenExpiredException() {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Время жизни токена истекло");
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEmployeeNotFoundException(AccountNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(AccountBlockedException.class)
    public ResponseEntity<ErrorResponse> handleAccountBlockedException() {
        return buildErrorResponse(HttpStatus.FORBIDDEN, "Учетная запись неактивна. Обратитесь к администратору");
    }

    @ExceptionHandler(TokenRevokedException.class)
    public ResponseEntity<ErrorResponse> handleTokenRevokedException() {
        return buildErrorResponse(HttpStatus.FORBIDDEN, "Доступ запрещён");
    }


    @ExceptionHandler(TooManyAttemptsException.class)
    public ResponseEntity<ErrorResponse> handleTooManyAttemptsException() {
        return buildErrorResponse(HttpStatus.TOO_MANY_REQUESTS,
                "Слишком много неудачных попыток, попробуйте позже");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException() {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Некорректный формат запроса. Проверьте отправленные данные");
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflictException(ConflictException ex) {
        return buildErrorResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorizedException(UnauthorizedException ex) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField))
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Ошибка валидации: " + message);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFoundException(EntityNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    private ResponseEntity<ErrorResponse> buildErrorResponse(HttpStatus status, String message) {
        return new ResponseEntity<>(new ErrorResponse(status, message), status);
    }

}