package com.api.apispring.modules.client.adapters.controllers;

import com.api.apispring.modules.client.application.dto.ClientRequestDTO;
import com.api.apispring.modules.client.application.dto.ClientResponseDTO;
import com.api.apispring.modules.client.application.usecase.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * ============================================================
 * CONTROLLER — ClientController
 * ============================================================
 * 
 * @AuthenticationPrincipal Jwt jwt → injeta o token JWT atual.
 *                          O userId do criador é extraído do token (claim
 *                          "sub"),
 *                          evitando que o cliente passe o userId no body
 *                          (inseguro).
 *                          ============================================================
 */
@RestController
@RequestMapping("/api/v1/clients")
@RequiredArgsConstructor
@Tag(name = "Clientes", description = "Gerenciamento de clientes")
@SecurityRequirement(name = "Bearer Authentication")
public class ClientController {

    private final CreateClientUseCase createClientUseCase;
    private final FindClientUseCase findClientUseCase;
    private final ListClientsUseCase listClientsUseCase;
    private final DeleteClientUseCase deleteClientUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Criar novo cliente", description = "O criador é identificado automaticamente pelo token JWT")
    public ClientResponseDTO create(
            @Valid @RequestBody ClientRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID createdByUserId = extractUserIdFromToken(jwt);
        return createClientUseCase.execute(createdByUserId, request);
    }

    @GetMapping
    @Operation(summary = "Listar todos os clientes ativos")
    public List<ClientResponseDTO> listAll() {
        return listClientsUseCase.execute();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Buscar cliente por ID")
    public ClientResponseDTO findById(@PathVariable UUID id) {
        return findClientUseCase.execute(id);
    }

    @GetMapping("/my-clients")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Listar clientes criados pelo usuário autenticado")
    public List<ClientResponseDTO> myClients(@AuthenticationPrincipal Jwt jwt) {
        return listClientsUseCase.executeByUser(extractUserIdFromToken(jwt));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desativar cliente (soft delete)")
    public void delete(@PathVariable UUID id) {
        deleteClientUseCase.execute(id);
    }

    /**
     * Extrai UUID do usuário a partir do claim "sub" do JWT.
     * "sub" = subject = identificador único do usuário no Keycloak.
     */
    private UUID extractUserIdFromToken(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
