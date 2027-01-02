package com.agpf.languages.studies.infrastructure.adapter.in.web.dto.auth;

import com.agpf.languages.studies.application.command.auth.RegisterUserCommand;

public record RegisterRequest(
        String username,
        String email,
        String password
) {
    public RegisterUserCommand toCommand() {
        return new RegisterUserCommand(username, email, password);
    }
}
