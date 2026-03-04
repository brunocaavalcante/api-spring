package com.api.apispring.modules.client.application.mapper;

import com.api.apispring.modules.client.application.dto.ClientResponseDTO;
import com.api.apispring.modules.client.domain.model.Client;

import org.mapstruct.Mapper;

/**
 * APPLICATION MAPPER — ClientMapper
 * Converte Client (domínio) → ClientResponseDTO.
 * Centraliza o mapeamento para todos os use cases do módulo client.
 */
@Mapper(componentModel = "spring")
public interface ClientMapper {

    ClientResponseDTO toResponse(Client client);
}
