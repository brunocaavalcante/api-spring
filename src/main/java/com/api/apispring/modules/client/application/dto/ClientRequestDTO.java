package com.api.apispring.modules.client.application.dto;

import com.api.apispring.modules.client.domain.model.Client.DocumentType;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * DTO de request para criação de Cliente.
 */
public record ClientRequestDTO(

        @NotBlank(message = "O nome é obrigatório")
        String name,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "Formato de e-mail inválido")
        String email,

        @Pattern(regexp = "^[0-9\\-\\(\\)\\s]+$", message = "Telefone inválido")
        String phone,

        @NotBlank(message = "O documento (CPF/CNPJ) é obrigatório")
        String document,

        @NotNull(message = "O tipo de documento é obrigatório (CPF ou CNPJ)")
        DocumentType documentType

) {}
