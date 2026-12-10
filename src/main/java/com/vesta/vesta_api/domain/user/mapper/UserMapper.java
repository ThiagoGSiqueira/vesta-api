package com.vesta.vesta_api.domain.user.mapper;

import com.vesta.vesta_api.domain.user.dto.AuthResponseDTO;
import com.vesta.vesta_api.domain.user.dto.SignUpDTO;
import com.vesta.vesta_api.domain.user.dto.UserResponseDTO;
import com.vesta.vesta_api.domain.user.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(SignUpDTO request, String encryptedPassword) {
        return User.create(request.name(), request.email(), request.password(), encryptedPassword);
    }

    public UserResponseDTO toResponseDto(User request) {
        return new UserResponseDTO(request.getId(),
                request.getName(),
                request.getEmail());
    }

    public AuthResponseDTO toSignInResponseDto(User request, String token) {
        return new AuthResponseDTO(
                request.getId(),
                request.getName(),
                request.getEmail(),
                token
        );
    }
}
