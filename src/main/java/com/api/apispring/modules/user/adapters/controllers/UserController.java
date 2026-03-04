package com.api.apispring.modules.user.adapters.controllers;

import com.api.apispring.modules.user.application.dto.UpdateUserRequestDTO;
import com.api.apispring.modules.user.application.dto.UserRequestDTO;
import com.api.apispring.modules.user.application.dto.UserResponseDTO;
import com.api.apispring.modules.user.application.usecase.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * ============================================================
 * CONTROLLER — UserController
 * ============================================================
 * Camada de Adapters: fina por design.
 * Responsabilidade: receber HTTP, delegar ao use case, retornar resposta.
 * SEM lógica de negócio aqui.
 * ============================================================
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Usuários", description = "Gerenciamento de usuários do sistema")
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final FindUserUseCase findUserUseCase;
    private final ListUsersUseCase listUsersUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Criar novo usuário")
    public UserResponseDTO create(@Valid @RequestBody UserRequestDTO request) {
        return createUserUseCase.execute(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Listar todos os usuários ativos")
    public List<UserResponseDTO> listAll() {
        return listUsersUseCase.execute();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Buscar usuário por ID")
    public UserResponseDTO findById(@PathVariable UUID id) {
        return findUserUseCase.execute(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Atualizar dados de um usuário")
    public UserResponseDTO update(@PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequestDTO request) {
        return updateUserUseCase.execute(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desativar usuário (soft delete)")
    public void delete(@PathVariable UUID id) {
        deleteUserUseCase.execute(id);
    }
}
