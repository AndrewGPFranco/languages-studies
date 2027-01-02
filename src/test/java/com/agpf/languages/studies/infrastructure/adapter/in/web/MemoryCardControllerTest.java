package com.agpf.languages.studies.infrastructure.adapter.in.web;

import com.agpf.languages.studies.application.command.cards.MemoryCardCommand;
import com.agpf.languages.studies.application.output.auth.AuthenticatedUser;
import com.agpf.languages.studies.application.service.cards.MemoryCardService;
import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.enums.SourceCardType;
import com.agpf.languages.studies.domain.enums.UserRole;
import com.agpf.languages.studies.domain.port.out.TokenProviderPort;
import com.agpf.languages.studies.infrastructure.adapter.in.web.rest.GlobalExceptionHandler;
import com.agpf.languages.studies.infrastructure.adapter.in.web.rest.cards.MemoryCardController;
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

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MemoryCardController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class, JwtAuthenticationFilter.class})
class MemoryCardControllerTest {

    private static final String VALID_TOKEN = "valid-jwt-token";
    private static final UUID USER_ID = UUID.randomUUID();
    private static final AuthenticatedUser AUTH_USER = new AuthenticatedUser(USER_ID, "andrew", UserRole.USER);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MemoryCardService memoryCardService;

    @MockitoBean
    private TokenProviderPort tokenProviderPort;

    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/api/v1/memory-card/cards")
                        .param("pageSize", "10")
                        .param("currentPage", "0"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(memoryCardService);
    }

    @Test
    void shouldAddMemoryCardUsingAuthenticatedUser() throws Exception {
        when(tokenProviderPort.parseToken(VALID_TOKEN)).thenReturn(Optional.of(AUTH_USER));

        MemoryCardCommand expectedCommand = new MemoryCardCommand(
                "break a leg",
                "boa sorte",
                LanguageType.ENGLISH,
                SourceCardType.LYRICS,
                true,
                USER_ID
        );
        when(memoryCardService.addMemoryCard(expectedCommand)).thenReturn("Card de memória salvo.");

        mockMvc.perform(post("/api/v1/memory-card")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalText": "break a leg",
                                  "translatedText": "boa sorte",
                                  "language": "ENGLISH",
                                  "sourceCard": "LYRICS",
                                  "forStudies": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string("Card de memória salvo."));

        verify(memoryCardService).addMemoryCard(expectedCommand);
    }

    @Test
    void shouldListMemoryCardsScopedToAuthenticatedUser() throws Exception {
        when(tokenProviderPort.parseToken(VALID_TOKEN)).thenReturn(Optional.of(AUTH_USER));
        when(memoryCardService.getMemoryCards(USER_ID, 10, 0)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/memory-card/cards")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                        .param("pageSize", "10")
                        .param("currentPage", "0"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(memoryCardService).getMemoryCards(USER_ID, 10, 0);
    }
}
