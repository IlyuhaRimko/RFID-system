package com.example.rfid_backend.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;

import com.example.rfid_backend.dto.ErrorResponse;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private ErrorResponse buildErrorResponse(HttpStatus status, String message, WebRequest request) {
        return new ErrorResponse(
            LocalDateTime.now(),
            status.value(),
            status.getReasonPhrase(),
            message,
            request.getDescription(false).replace("uri=", "")
        );
    }

    @ExceptionHandler({
        UserNotFoundException.class,
        ContactNotFoundException.class,
        EventLogNotFoundException.class,
        RfidKeyNotFoundException.class,
        RoleNotFoundException.class,
        UserAccountNotFoundException.class
    })
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(RuntimeException ex, WebRequest req) {
        String message = ex.getMessage() != null ? ex.getMessage() : "Ресурс не найден";
        log.debug("Resource not found: {}", message);
        return buildErrorResponse(HttpStatus.NOT_FOUND, message, req);
    }

    @ExceptionHandler({
        RfidUidAlreadyExistsException.class,
        RoleAlreadyExistsException.class,
        UsernameAlreadyTakenException.class,
        EmailAlreadyInUseException.class
    })
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleConflict(RuntimeException ex, WebRequest req) {
        String message = ex.getMessage() != null ? ex.getMessage() : "Конфликт данных";
        log.debug("Conflict: {}", message);
        return buildErrorResponse(HttpStatus.CONFLICT, message, req);
    }

    @ExceptionHandler({
        RolesNotFoundException.class,
        InvalidTokenException.class,         
        TokenExpiredException.class,        
        InvalidAccountStateException.class   
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleBadRequest(RuntimeException ex, WebRequest req) {
        String message = ex.getMessage() != null ? ex.getMessage() : "Некорректный запрос";
        log.debug("Bad request: {}", message);
        return buildErrorResponse(HttpStatus.BAD_REQUEST, message, req);
    }

    @ExceptionHandler(DefaultRoleNotFoundException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleDefaultRoleNotFound(DefaultRoleNotFoundException ex, WebRequest req) {
        String message = ex.getMessage() != null ? ex.getMessage() : "Не найдена роль по умолчанию";
        log.error("Default role not found: {}", message);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, message, req);
    }

    @ExceptionHandler({
        InvalidCredentialsException.class,
        UserNotActiveException.class         
    })
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse handleInvalidCredentials(RuntimeException ex, WebRequest req) {
        log.debug("Unauthorized attempt: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, ex.getMessage(), req);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleServerError(Exception ex, WebRequest req) {
        log.error("Unhandled exception", ex);
        String message = "Произошла внутренняя ошибка сервера: " + ex.getMessage();
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, message, req);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException ex, WebRequest req) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        log.debug("ResponseStatusException: {}", ex.getReason());
        ErrorResponse body = buildErrorResponse(status, ex.getReason(), req);
        return ResponseEntity.status(status).body(body);
    }
}
