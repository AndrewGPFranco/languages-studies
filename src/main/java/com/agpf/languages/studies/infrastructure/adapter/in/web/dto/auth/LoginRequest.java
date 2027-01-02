package com.agpf.languages.studies.infrastructure.adapter.in.web.dto.auth;

import com.agpf.languages.studies.application.command.auth.LoginCommand;

public record LoginRequest(
        String username,
        String password
) {
    public LoginCommand toCommand() {
        return new LoginCommand(username, password);
    }
}
