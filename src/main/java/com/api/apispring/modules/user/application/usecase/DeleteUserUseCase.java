package com.api.apispring.modules.user.application.usecase;

import com.api.apispring.modules.user.domain.exception.UserNotFoundException;
import com.api.apispring.modules.user.domain.model.User;
import com.api.apispring.modules.user.domain.repositories.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * CASO DE USO — Desativar usuário (soft delete).
 * Soft delete mantém histórico, permite reativação e garante auditoria.
 */
@Service
@RequiredArgsConstructor
public class DeleteUserUseCase {

    private final UserRepository userRepository;

    @Transactional
    public void execute(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        user.deactivate();
        userRepository.save(user);
    }
}
