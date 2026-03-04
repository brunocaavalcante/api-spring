package com.api.apispring.modules.client.application.usecase;

import com.api.apispring.modules.client.domain.exception.ClientNotFoundException;
import com.api.apispring.modules.client.domain.model.Client;
import com.api.apispring.modules.client.domain.repository.ClientRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * CASO DE USO — Desativar cliente (soft delete).
 */
@Service
@RequiredArgsConstructor
public class DeleteClientUseCase {

    private final ClientRepository clientRepository;

    @Transactional
    public void execute(UUID id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id));

        client.deactivate();
        clientRepository.save(client);
    }
}
