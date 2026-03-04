package com.api.apispring.modules.client.application.usecase;

import com.api.apispring.modules.client.application.dto.ClientResponseDTO;
import com.api.apispring.modules.client.application.mapper.ClientMapper;
import com.api.apispring.modules.client.domain.exception.ClientNotFoundException;
import com.api.apispring.modules.client.domain.repository.ClientRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * CASO DE USO — Buscar cliente por ID.
 */
@Service
@RequiredArgsConstructor
public class FindClientUseCase {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Transactional(readOnly = true)
    public ClientResponseDTO execute(UUID id) {
        return clientRepository.findById(id)
                .map(clientMapper::toResponse)
                .orElseThrow(() -> new ClientNotFoundException(id));
    }
}
