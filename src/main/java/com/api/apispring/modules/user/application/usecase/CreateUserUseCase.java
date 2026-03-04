package com.api.apispring.modules.user.application.usecase;

import com.api.apispring.modules.user.application.dto.UserRequestDTO;
import com.api.apispring.modules.user.application.dto.UserResponseDTO;
import com.api.apispring.modules.user.application.mapper.UserMapper;
import com.api.apispring.modules.user.domain.model.User;
import com.api.apispring.modules.user.domain.repositories.UserRepository;
import com.api.apispring.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * CASO DE USO — Criar usuário.
 * Um Use Case = uma ação de negócio específica.
 * @Service → Spring gerencia o ciclo de vida (singleton).
 * @RequiredArgsConstructor → injeção por construtor (recomendada sobre @Autowired).
 */
@Service
@RequiredArgsConstructor
public class CreateUserUseCase {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserResponseDTO execute(UserRequestDTO request) {

        // 1. Validação de regra de negócio: e-mail único
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException("Já existe um usuário com o e-mail: " + request.email());
        }

        // 2. Criação da entidade de domínio — ID gerado internamente
        User user = new User(request.name(), request.email(), request.keycloakId());

        // 3. Persistência via porta (interface) — sem conhecer JPA
        User savedUser = userRepository.save(user);

        // 4. Mapeamento domain → DTO de resposta
        return userMapper.toResponse(savedUser);
    }
}
