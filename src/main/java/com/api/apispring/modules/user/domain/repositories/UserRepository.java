package com.api.apispring.modules.user.domain.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.api.apispring.modules.user.domain.model.User;

/**
 * ============================================================
 * PORT (PORTA) DE SAÍDA — UserRepository
 * ============================================================
 * Interface definida no DOMÍNIO do módulo user.
 * Declara O QUE o domínio precisa, sem saber COMO é feito.
 *
 * A infraestrutura (UserRepositoryAdapter) implementa esta interface.
 * O domínio manda; a infraestrutura obedece.
 * ============================================================
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    Optional<User> findByKeycloakId(String keycloakId);

    List<User> findAllActive();

    boolean existsByEmail(String email);

    void deleteById(UUID id);
}
