package com.api.apispring.modules.client.application.usecase;

import com.api.apispring.modules.client.application.dto.ClientRequestDTO;
import com.api.apispring.modules.client.application.dto.ClientResponseDTO;
import com.api.apispring.modules.client.application.mapper.ClientMapper;
import com.api.apispring.modules.client.domain.model.Client;
import com.api.apispring.modules.client.domain.repository.ClientRepository;
import com.api.apispring.modules.user.domain.exception.UserNotFoundException;
import com.api.apispring.modules.user.domain.repositories.UserRepository;
import com.api.apispring.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * ============================================================
 * CASO DE USO — Criar Cliente
 * ============================================================
 * Depende de dois repositórios:
 * - UserRepository → valida que o usuário criador existe e está ativo
 * - ClientRepository → persiste o cliente
 *
 * Dependência cross-module (client → user) via interface de domínio:
 * Aceitável pois client PRECISA SABER do user que o criou.
 * A dependência é sobre a INTERFACE (porta), não sobre infraestrutura.
 * ============================================================
 */
@Service
@RequiredArgsConstructor
public class CreateClientUseCase {

    private final ClientRepository clientRepository;
    private final UserRepository userRepository; // cross-module via interface
    private final ClientMapper clientMapper;

    @Transactional
    public ClientResponseDTO execute(UUID createdByUserId, ClientRequestDTO request) {

        // 1. Valida que o usuário criador existe e está ativo
        var createdBy = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new UserNotFoundException(createdByUserId));

        if (!createdBy.isActive()) {
            throw new BusinessException("Usuário inativo não pode cadastrar clientes.");
        }

        // 2. Valida documento único
        if (clientRepository.existsByDocument(request.document())) {
            throw new BusinessException("Já existe um cliente com o documento: " + request.document());
        }

        // 3. Cria a entidade de domínio
        Client client = new Client(
                request.name(),
                request.email(),
                request.phone(),
                request.document(),
                request.documentType(),
                createdByUserId);

        // 4. Valida regra de negócio do domínio
        if (!client.hasValidDocument()) {
            throw new BusinessException("Documento inválido para o tipo " + request.documentType());
        }

        return clientMapper.toResponse(clientRepository.save(client));
    }
}
