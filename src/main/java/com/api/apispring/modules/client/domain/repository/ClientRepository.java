package com.api.apispring.modules.client.domain.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.api.apispring.modules.client.domain.model.Client;

/**
 * PORT de saída para persistência de Clientes.
 * Interface pura no domínio — sem dependência de framework.
 * A infraestrutura (ClientRepositoryAdapter) implementa esta interface.
 */
public interface ClientRepository {

    Client save(Client client);

    Optional<Client> findById(UUID id);

    Optional<Client> findByDocument(String document);

    List<Client> findAllByCreatedByUserId(UUID userId);

    List<Client> findAllActive();

    boolean existsByDocument(String document);

    void deleteById(UUID id);
}
