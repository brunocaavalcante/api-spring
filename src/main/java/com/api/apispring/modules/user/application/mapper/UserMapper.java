package com.api.apispring.modules.user.application.mapper;

import com.api.apispring.modules.user.application.dto.UserResponseDTO;
import com.api.apispring.modules.user.domain.model.User;

import org.mapstruct.Mapper;

/**
 * ============================================================
 * APPLICATION MAPPER — UserMapper
 * ============================================================
 * Converte User (domínio) → UserResponseDTO (DTO de resposta).
 *
 * Fica na camada APPLICATION porque ambos os lados da conversão
 * (User e UserResponseDTO) pertencem a camadas internas.
 * Todos os Use Cases do módulo user podem injetá-lo livremente.
 *
 * DRY: sem este mapper, cada use case teria um toResponse() duplicado.
 * ============================================================
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponseDTO toResponse(User user);
}
