package com.api.apispring.modules.user.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de request para criação de usuário.
 * Java Record: imutável, sem boilerplate, perfeito para DTOs.
 * Bean Validation: @NotBlank, @Email validam antes de chegar no use case.
 */
public record UserRequestDTO(

        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
        String name,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "Formato de e-mail inválido")
        String email,

        @NotBlank(message = "O ID do Keycloak é obrigatório")
        String keycloakId

) {}
