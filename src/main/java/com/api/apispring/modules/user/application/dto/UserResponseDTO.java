package com.api.apispring.modules.user.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de response para usuário.
 * Não expõe o keycloakId — detalhe interno de autenticação.
 */
public record UserResponseDTO(

        UUID id,
        String name,
        String email,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {}
