package com.api.apispring.modules.client.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.api.apispring.modules.client.infrastructure.persistence.entity.ClientEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA para Clientes.
 * Exclusivo da infraestrutura — o domínio não conhece esta interface.
 */
public interface ClientJpaRepository extends JpaRepository<ClientEntity, UUID> {

    Optional<ClientEntity> findByDocument(String document);

    boolean existsByDocument(String document);

    List<ClientEntity> findByCreatedByUserId(UUID createdByUserId);

    @Query("SELECT c FROM ClientEntity c WHERE c.active = true ORDER BY c.createdAt DESC")
    List<ClientEntity> findAllActive();

    @Query(value = "SELECT * FROM clients WHERE created_by_user_id = :userId AND active = true", nativeQuery = true)
    List<ClientEntity> findActiveByUserId(@Param("userId") UUID userId);
}
