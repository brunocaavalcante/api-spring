package com.api.apispring.modules.client.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.api.apispring.modules.client.domain.model.Client.DocumentType;

/**
 * DTO de response para Cliente.
 */
public record ClientResponseDTO(

        UUID id,
        String name,
        String email,
        String phone,
        String document,
        DocumentType documentType,
        boolean active,
        UUID createdByUserId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {}
