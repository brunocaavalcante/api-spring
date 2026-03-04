package com.api.apispring.modules.client.infrastructure.persistence.mapper;

import org.mapstruct.Mapper;

import com.api.apispring.modules.client.domain.model.Client;
import com.api.apispring.modules.client.infrastructure.persistence.entity.ClientEntity;

/**
 * MapStruct Mapper para Clientes.
 * Converte entre ClientEntity (JPA) e Client (domínio).
 * default methods para resolver ambiguidade de construtores.
 */
@Mapper(componentModel = "spring")
public interface ClientEntityMapper {

    default Client toDomain(ClientEntity entity) {
        if (entity == null)
            return null;
        return new Client(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getPhone(),
                entity.getDocument(),
                entity.getDocumentType(),
                entity.isActive(),
                entity.getCreatedByUserId(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    default ClientEntity toEntity(Client domain) {
        if (domain == null)
            return null;
        return ClientEntity.builder()
                .id(domain.getId())
                .name(domain.getName())
                .email(domain.getEmail())
                .phone(domain.getPhone())
                .document(domain.getDocument())
                .documentType(domain.getDocumentType())
                .active(domain.isActive())
                .createdByUserId(domain.getCreatedByUserId())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}
