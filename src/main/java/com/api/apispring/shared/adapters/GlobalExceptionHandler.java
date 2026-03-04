package com.api.apispring.shared.adapters;

import com.api.apispring.modules.client.domain.exception.ClientNotFoundException;
import com.api.apispring.modules.user.domain.exception.UserNotFoundException;
import com.api.apispring.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * ============================================================
 * GLOBAL EXCEPTION HANDLER — shared entre todos os módulos
 * ============================================================
 * @RestControllerAdvice → intercepta exceções de QUALQUER @RestController
 * e transforma em respostas HTTP padronizadas.
 *
 * Fica em shared/adapters porque é transversal a todos os módulos.
 *
 * Mapeamentos:
 * UserNotFoundException  → 404 Not Found
 * ClientNotFoundException → 404 Not Found
 * BusinessException      → 422 Unprocessable Entity
 * Validation errors      → 400 Bad Request
 * Exception genérica     → 500 Internal Server Error
 * ============================================================
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
    }

    @ExceptionHandler(ClientNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleClientNotFound(ClientNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErrorResponse(HttpStatus.UNPROCESSABLE_ENTITY.value(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            fieldErrors.put(fieldName, error.getDefaultMessage());
        });
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ValidationErrorResponse(
                        HttpStatus.BAD_REQUEST.value(),
                        "Erro de validação nos campos enviados",
                        fieldErrors));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "Erro interno do servidor. Tente novamente mais tarde."));
    }

    public record ErrorResponse(LocalDateTime timestamp, int status, String message) {
        public ErrorResponse(int status, String message) {
            this(LocalDateTime.now(), status, message);
        }
    }

    public record ValidationErrorResponse(LocalDateTime timestamp, int status,
                                          String message, Map<String, String> errors) {
        public ValidationErrorResponse(int status, String message, Map<String, String> errors) {
            this(LocalDateTime.now(), status, message, errors);
        }
    }
}
