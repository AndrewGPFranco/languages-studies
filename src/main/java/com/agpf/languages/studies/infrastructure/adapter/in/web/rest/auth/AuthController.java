package com.agpf.languages.studies.infrastructure.adapter.in.web.rest.auth;

import com.agpf.languages.studies.application.output.auth.AuthOutput;
import com.agpf.languages.studies.application.output.auth.AuthenticatedUser;
import com.agpf.languages.studies.application.output.auth.UserOutput;
import com.agpf.languages.studies.application.service.auth.AuthService;
import com.agpf.languages.studies.infrastructure.adapter.in.web.dto.auth.LoginRequest;
import com.agpf.languages.studies.infrastructure.adapter.in.web.dto.auth.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthOutput> register(@RequestBody RegisterRequest request) {
        if (request == null)
            throw new IllegalArgumentException("O corpo da requisição não pode ser nulo.");

        AuthOutput output = authService.register(request.toCommand());
        return ResponseEntity.status(HttpStatus.CREATED).body(output);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthOutput> login(@RequestBody LoginRequest request) {
        if (request == null)
            throw new IllegalArgumentException("O corpo da requisição não pode ser nulo.");

        return ResponseEntity.ok(authService.login(request.toCommand()));
    }

    @GetMapping("/me")
    public ResponseEntity<UserOutput> me(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(authService.getCurrentUser(currentUser.id()));
    }
}
