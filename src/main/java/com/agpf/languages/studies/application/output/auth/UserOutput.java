package com.agpf.languages.studies.application.output.auth;

import com.agpf.languages.studies.domain.enums.UserRole;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.user.UserEntity;

import java.util.UUID;

public record UserOutput(
        UUID id,
        String username,
        String email,
        UserRole role
) {
    public static UserOutput from(UserEntity entity) {
        return new UserOutput(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getRole()
        );
    }
}
