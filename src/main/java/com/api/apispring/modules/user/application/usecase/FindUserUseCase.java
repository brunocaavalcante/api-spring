package com.api.apispring.modules.user.application.usecase;

import com.api.apispring.modules.user.application.dto.UserResponseDTO;
import com.api.apispring.modules.user.application.mapper.UserMapper;
import com.api.apispring.modules.user.domain.exception.UserNotFoundException;
import com.api.apispring.modules.user.domain.repositories.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * CASO DE USO — Buscar usuário por ID.
 * readOnly = true → otimização para leituras: sem dirty checking do Hibernate.
 */
@Service
@RequiredArgsConstructor
public class FindUserUseCase {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public UserResponseDTO execute(UUID id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}
