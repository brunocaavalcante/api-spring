package com.api.apispring.modules.client.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

import com.api.apispring.modules.client.domain.model.Client.DocumentType;

/**
 * ============================================================
 * ENTIDADE JPA — ClientEntity
 * ============================================================
 * Mapeia a tabela "clients" no PostgreSQL.
 *
 * @Enumerated(EnumType.STRING) → persiste "CPF"/"CNPJ" em vez de 0/1.
 * Mais seguro: se reordenar o enum, os dados não corrompem.
 *
 * createdByUserId como UUID simples (sem @ManyToOne) evita
 * N+1 queries não intencionais e mantém os aggregates separados.
 * ============================================================
 */
@Entity
@Table(name = "clients")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientEntity {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(nullable = false, unique = true, length = 20)
    private String document;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false, length = 10)
    private DocumentType documentType;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "created_by_user_id", nullable = false, columnDefinition = "uuid")
    private UUID createdByUserId;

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
