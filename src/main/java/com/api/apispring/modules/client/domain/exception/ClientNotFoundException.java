package com.api.apispring.modules.client.domain.exception;

import java.util.UUID;

/**
 * Exceção de domínio — cliente não encontrado.
 * O GlobalExceptionHandler transforma em HTTP 404.
 */
public class ClientNotFoundException extends RuntimeException {

    public ClientNotFoundException(UUID id) {
        super("Cliente não encontrado com ID: " + id);
    }

    public ClientNotFoundException(String field, String value) {
        super("Cliente não encontrado com " + field + ": " + value);
    }
}
