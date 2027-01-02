package com.agpf.languages.studies.infrastructure.adapter.in.web;

import com.agpf.languages.studies.application.command.auth.LoginCommand;
import com.agpf.languages.studies.application.command.auth.RegisterUserCommand;
import com.agpf.languages.studies.application.output.auth.AuthOutput;
import com.agpf.languages.studies.application.output.auth.AuthenticatedUser;
import com.agpf.languages.studies.application.output.auth.UserOutput;
import com.agpf.languages.studies.application.service.auth.AuthService;
import com.agpf.languages.studies.domain.enums.UserRole;
import com.agpf.languages.studies.domain.exception.InvalidCredentialsException;
import com.agpf.languages.studies.domain.exception.UserAlreadyExistsException;
import com.agpf.languages.studies.domain.port.out.TokenProviderPort;
import com.agpf.languages.studies.infrastructure.adapter.in.web.rest.GlobalExceptionHandler;
import com.agpf.languages.studies.infrastructure.adapter.in.web.rest.auth.AuthController;
import com.agpf.languages.studies.infrastructure.security.JwtAuthenticationFilter;
import com.agpf.languages.studies.infrastructure.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class, JwtAuthenticationFilter.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private TokenProviderPort tokenProviderPort;

    @Test
    void shouldAllowPublicRegisterAndReturnCreated() throws Exception {
        UUID userId = UUID.randomUUID();
        AuthOutput output = AuthOutput.bearer(
                "jwt-token",
                86400,
                new UserOutput(userId, "andrew", "andrew@example.com", UserRole.USER)
        );
        when(authService.register(new RegisterUserCommand("andrew", "andrew@example.com", "secret123")))
                .thenReturn(output);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "andrew",
                                  "email": "andrew@example.com",
                                  "password": "secret123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.username").value("andrew"));
    }

    @Test
    void shouldReturnConflictWhenUserAlreadyExists() throws Exception {
        when(authService.register(new RegisterUserCommand("andrew", "andrew@example.com", "secret123")))
                .thenThrow(new UserAlreadyExistsException("Já existe um usuário cadastrado com este username."));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "andrew",
                                  "email": "andrew@example.com",
                                  "password": "secret123"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnUnauthorizedWhenLoginCredentialsAreInvalid() throws Exception {
        when(authService.login(new LoginCommand("andrew", "wrong")))
                .thenThrow(new InvalidCredentialsException("Credenciais inválidas."));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "andrew",
                                  "password": "wrong"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldProtectMeEndpointWithJwt() throws Exception {
        UUID userId = UUID.randomUUID();
        AuthenticatedUser principal = new AuthenticatedUser(userId, "andrew", UserRole.USER);
        when(tokenProviderPort.parseToken("valid-token")).thenReturn(Optional.of(principal));
        when(authService.getCurrentUser(userId))
                .thenReturn(new UserOutput(userId, "andrew", "andrew@example.com", UserRole.USER));

        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.username").value("andrew"));
    }
}
