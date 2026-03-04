package com.api.apispring.modules.client.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ============================================================
 * ENTIDADE DE DOMÍNIO — Client
 * ============================================================
 * Representa um cliente do sistema.
 * Um Client pertence a um User (quem o cadastrou — referenciado por UUID).
 * Sem dependências de framework — Java puro.
 * ============================================================
 */
public class Client {

    private UUID id;
    private String name;
    private String email;
    private String phone;
    private String document; // CPF ou CNPJ
    private DocumentType documentType;
    private boolean active;
    private UUID createdByUserId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * ENUM aninhado — tipos de documento.
     * Enums pertencem ao domínio quando representam conceitos de negócio.
     */
    public enum DocumentType {
        CPF, // Pessoa Física (11 dígitos)
        CNPJ // Pessoa Jurídica (14 dígitos)
    }

    // Construtor para CRIAR novo cliente
    public Client(String name, String email, String phone,
            String document, DocumentType documentType, UUID createdByUserId) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.document = document;
        this.documentType = documentType;
        this.active = true;
        this.createdByUserId = createdByUserId;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Construtor para RECONSTRUIR do banco
    public Client(UUID id, String name, String email, String phone,
            String document, DocumentType documentType, boolean active,
            UUID createdByUserId, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.document = document;
        this.documentType = documentType;
        this.active = active;
        this.createdByUserId = createdByUserId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ============================================================
    // REGRAS DE NEGÓCIO
    // ============================================================

    public boolean hasValidDocument() {
        if (document == null)
            return false;
        String digits = document.replaceAll("[^0-9]", "");
        return switch (documentType) {
            case CPF -> digits.length() == 11;
            case CNPJ -> digits.length() == 14;
        };
    }

    public boolean isCompany() {
        return documentType == DocumentType.CNPJ;
    }

    public void deactivate() {
        this.active = false;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateInfo(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.updatedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getDocument() {
        return document;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public boolean isActive() {
        return active;
    }

    public UUID getCreatedByUserId() {
        return createdByUserId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
