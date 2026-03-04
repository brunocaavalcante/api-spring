package com.api.apispring.modules.user.domain.exception;

import java.util.UUID;

/**
 * Exceção de domínio — usuário não encontrado.
 * RuntimeException (unchecked) → não polui assinaturas de métodos.
 * O GlobalExceptionHandler transforma em HTTP 404.
 */
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(UUID id) {
        super("Usuário não encontrado com ID: " + id);
    }

    public UserNotFoundException(String field, String value) {
        super("Usuário não encontrado com " + field + ": " + value);
    }
}
