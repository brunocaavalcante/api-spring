package com.api.apispring.modules.user.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ============================================================
 * ENTIDADE DE DOMÍNIO — User
 * ============================================================
 * REGRA FUNDAMENTAL da Clean Architecture:
 * Esta classe NÃO pode ter nenhuma dependência de framework!
 * - Sem @Entity (JPA)
 * - Sem @Document (MongoDB)
 * - Sem @JsonProperty (Jackson)
 * - Sem @Component (Spring)
 *
 * Por quê? Porque a camada de domínio deve ser PORTÁVEL.
 * Se amanhã você trocar PostgreSQL por MongoDB, ou Spring por Quarkus,
 * esta classe NÃO precisa mudar. Ela representa o conceito de
 * "Usuário" do seu negócio, independente de tecnologia.
 *
 * As regras de negócio (validações, comportamentos) vivem AQUI,
 * não em Services ou Controllers.
 * ============================================================
 */
public class User {

    private UUID id;
    private String name;
    private String email;
    private String keycloakId; // ID do usuário no Keycloak
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Construtor para CRIAR um novo usuário (id é gerado aqui)
    public User(String name, String email, String keycloakId) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.keycloakId = keycloakId;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Construtor para RECONSTRUIR um usuário vindo do banco (todos os campos)
    public User(UUID id, String name, String email, String keycloakId,
            boolean active, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.keycloakId = keycloakId;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ============================================================
    // REGRAS DE NEGÓCIO — comportamentos da entidade
    // ============================================================

    public boolean hasValidEmail() {
        return email != null && email.contains("@") && email.contains(".");
    }

    public void deactivate() {
        this.active = false;
        this.updatedAt = LocalDateTime.now();
    }

    public void activate() {
        this.active = true;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateProfile(String name, String email) {
        this.name = name;
        this.email = email;
        this.updatedAt = LocalDateTime.now();
    }

    // ============================================================
    // GETTERS — sem setters públicos!
    // ============================================================

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getKeycloakId() {
        return keycloakId;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
