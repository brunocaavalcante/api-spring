package com.api.apispring.modules.user.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.api.apispring.modules.user.infrastructure.persistence.entity.UserEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * ============================================================
 * SPRING DATA JPA — UserJpaRepository
 * ============================================================
 * Exclusivo da infraestrutura — o domínio NÃO conhece esta interface.
 *
 * Query methods: Spring Data gera as queries pelo nome do método.
 * findByEmail() → SELECT * FROM users WHERE email = ?
 * existsByEmail() → SELECT COUNT(*) > 0 FROM users WHERE email = ?
 * ============================================================
 */
public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByEmail(String email);

    Optional<UserEntity> findByKeycloakId(String keycloakId);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM UserEntity u WHERE u.active = true ORDER BY u.createdAt DESC")
    List<UserEntity> findAllActive();
}
