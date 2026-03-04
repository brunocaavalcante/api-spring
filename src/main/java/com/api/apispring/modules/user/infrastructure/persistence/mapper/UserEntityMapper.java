package com.api.apispring.modules.user.infrastructure.persistence.mapper;

import org.mapstruct.Mapper;

import com.api.apispring.modules.user.domain.model.User;
import com.api.apispring.modules.user.infrastructure.persistence.entity.UserEntity;

/**
 * ============================================================
 * MAPSTRUCT MAPPER — UserEntityMapper
 * ============================================================
 * Converte entre UserEntity (JPA) e User (domínio).
 *
 * default methods para evitar ambiguidade entre os dois construtores
 * da entidade de domínio User (criação vs reconstrução do banco).
 * ============================================================
 */
@Mapper(componentModel = "spring")
public interface UserEntityMapper {

    /**
     * UserEntity → User (domínio)
     * Chama explicitamente o construtor de reconstrução.
     */
    default User toDomain(UserEntity entity) {
        if (entity == null)
            return null;
        return new User(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getKeycloakId(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    /**
     * User (domínio) → UserEntity
     * Usa o @Builder do Lombok gerado no UserEntity.
     */
    default UserEntity toEntity(User domain) {
        if (domain == null)
            return null;
        return UserEntity.builder()
                .id(domain.getId())
                .name(domain.getName())
                .email(domain.getEmail())
                .keycloakId(domain.getKeycloakId())
                .active(domain.isActive())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}
