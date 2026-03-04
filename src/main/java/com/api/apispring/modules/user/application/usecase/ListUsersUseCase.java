package com.api.apispring.modules.user.application.usecase;

import com.api.apispring.modules.user.application.dto.UserResponseDTO;
import com.api.apispring.modules.user.application.mapper.UserMapper;
import com.api.apispring.modules.user.domain.repositories.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CASO DE USO — Listar todos os usuários ativos.
 */
@Service
@RequiredArgsConstructor
public class ListUsersUseCase {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public List<UserResponseDTO> execute() {
        return userRepository.findAllActive()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }
}
