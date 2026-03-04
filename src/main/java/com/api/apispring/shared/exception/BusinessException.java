package com.api.apispring.shared.exception;

/**
 * ============================================================
 * EXCEÇÃO GENÉRICA DE REGRA DE NEGÓCIO — compartilhada entre módulos
 * ============================================================
 * Fica em shared/ pois qualquer módulo pode lançá-la.
 * Exemplos: "E-mail já cadastrado", "CPF inválido", "Usuário inativo".
 *
 * O GlobalExceptionHandler mapeia para HTTP 422 (Unprocessable Entity).
 * ============================================================
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
