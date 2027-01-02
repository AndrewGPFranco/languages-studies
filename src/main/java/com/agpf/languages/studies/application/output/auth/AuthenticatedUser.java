package com.agpf.languages.studies.application.output.auth;

import com.agpf.languages.studies.domain.enums.UserRole;

import java.util.UUID;

public record AuthenticatedUser(
        UUID id,
        String username,
        UserRole role
) {
}
