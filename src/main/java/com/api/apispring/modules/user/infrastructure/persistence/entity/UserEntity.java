package com.api.apispring.modules.user.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ============================================================
 * ENTIDADE JPA — UserEntity
 * ============================================================
 * Mapeia a tabela "users" no PostgreSQL. Separada do domínio User
 * para não contaminar o domínio com anotações de framework.
 *
 * @Data → Lombok: getters, setters, equals, hashCode, toString
 * @Builder → padrão builder (UserEntity.builder().name("x").build())
 * @NoArgsConstructor → JPA exige construtor sem argumentos
 * @AllArgsConstructor → necessário para o @Builder funcionar
 *                     ============================================================
 */
@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "keycloak_id", nullable = false, unique = true)
    private String keycloakId;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null)
            createdAt = LocalDateTime.now();
        if (updatedAt == null)
            updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
