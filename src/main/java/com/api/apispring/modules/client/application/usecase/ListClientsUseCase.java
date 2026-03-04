package com.api.apispring.modules.client.application.usecase;

import com.api.apispring.modules.client.application.dto.ClientResponseDTO;
import com.api.apispring.modules.client.application.mapper.ClientMapper;
import com.api.apispring.modules.client.domain.repository.ClientRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * CASO DE USO — Listar clientes.
 * execute() → todos os ativos
 * executeByUser() → filtrados por usuário criador
 */
@Service
@RequiredArgsConstructor
public class ListClientsUseCase {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Transactional(readOnly = true)
    public List<ClientResponseDTO> execute() {
        return clientRepository.findAllActive()
                .stream()
                .map(clientMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ClientResponseDTO> executeByUser(UUID userId) {
        return clientRepository.findAllByCreatedByUserId(userId)
                .stream()
                .map(clientMapper::toResponse)
                .toList();
    }
}
