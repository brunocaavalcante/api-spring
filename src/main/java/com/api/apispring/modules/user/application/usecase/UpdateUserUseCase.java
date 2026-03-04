package com.api.apispring.modules.user.application.usecase;

import com.api.apispring.modules.user.application.dto.UpdateUserRequestDTO;
import com.api.apispring.modules.user.application.dto.UserResponseDTO;
import com.api.apispring.modules.user.application.mapper.UserMapper;
import com.api.apispring.modules.user.domain.exception.UserNotFoundException;
import com.api.apispring.modules.user.domain.model.User;
import com.api.apispring.modules.user.domain.repositories.UserRepository;
import com.api.apispring.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * CASO DE USO — Atualizar dados de um usuário.
 * user.updateProfile() — método de negócio da entidade.
 * A entidade controla sua própria mutação (Tell, don't ask).
 */
@Service
@RequiredArgsConstructor
public class UpdateUserUseCase {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserResponseDTO execute(UUID id, UpdateUserRequestDTO request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        if (!user.getEmail().equals(request.email()) &&
                userRepository.existsByEmail(request.email())) {
            throw new BusinessException("Já existe um usuário com o e-mail: " + request.email());
        }

        user.updateProfile(request.name(), request.email());
        User updatedUser = userRepository.save(user);

        return userMapper.toResponse(updatedUser);
    }
}
