package com.api.apispring.modules.user.infrastructure.persistence.adapter;

import com.api.apispring.modules.user.domain.model.User;
import com.api.apispring.modules.user.domain.repositories.UserRepository;
import com.api.apispring.modules.user.infrastructure.persistence.mapper.UserEntityMapper;
import com.api.apispring.modules.user.infrastructure.persistence.repositories.UserJpaRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * ============================================================
 * ADAPTER DE SAÍDA — UserRepositoryAdapter
 * ============================================================
 * Conecta a porta do domínio (UserRepository) com o JPA.
 * Implements: UserRepository (interface do domínio)
 * Usa: UserJpaRepository (Spring Data) + UserEntityMapper (MapStruct)
 *
 * Fluxo save():
 * UseCase → userRepository.save(User) → adapter converte → JPA → adapter
 * converte de volta → UseCase recebe User
 * ============================================================
 */
@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpaRepository;
    private final UserEntityMapper mapper;

    @Override
    public User save(User user) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(user)));
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByKeycloakId(String keycloakId) {
        return jpaRepository.findByKeycloakId(keycloakId).map(mapper::toDomain);
    }

    @Override
    public List<User> findAllActive() {
        return jpaRepository.findAllActive().stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
