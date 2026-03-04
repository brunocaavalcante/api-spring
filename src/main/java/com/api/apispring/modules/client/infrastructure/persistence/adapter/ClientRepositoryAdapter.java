package com.api.apispring.modules.client.infrastructure.persistence.adapter;

import com.api.apispring.modules.client.domain.model.Client;
import com.api.apispring.modules.client.domain.repository.ClientRepository;
import com.api.apispring.modules.client.infrastructure.persistence.mapper.ClientEntityMapper;
import com.api.apispring.modules.client.infrastructure.persistence.repositories.ClientJpaRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * ADAPTER DE SAÍDA — ClientRepositoryAdapter
 * Conecta a porta do domínio (ClientRepository) com o JPA.
 */
@Component
@RequiredArgsConstructor
public class ClientRepositoryAdapter implements ClientRepository {

    private final ClientJpaRepository jpaRepository;
    private final ClientEntityMapper mapper;

    @Override
    public Client save(Client client) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(client)));
    }

    @Override
    public Optional<Client> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Client> findByDocument(String document) {
        return jpaRepository.findByDocument(document).map(mapper::toDomain);
    }

    @Override
    public List<Client> findAllByCreatedByUserId(UUID userId) {
        return jpaRepository.findByCreatedByUserId(userId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Client> findAllActive() {
        return jpaRepository.findAllActive()
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByDocument(String document) {
        return jpaRepository.existsByDocument(document);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
