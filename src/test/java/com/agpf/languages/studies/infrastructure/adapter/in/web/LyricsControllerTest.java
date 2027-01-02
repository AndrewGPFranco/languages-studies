package com.agpf.languages.studies.infrastructure.adapter.in.web;

import com.agpf.languages.studies.application.command.lyrics.AnalyzeLyricsCommand;
import com.agpf.languages.studies.application.output.auth.AuthenticatedUser;
import com.agpf.languages.studies.application.service.lyrics.AnalyzeLyricsService;
import com.agpf.languages.studies.domain.enums.UserRole;
import com.agpf.languages.studies.domain.model.lyrics.Lyrics;
import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.out.TokenProviderPort;
import com.agpf.languages.studies.infrastructure.adapter.in.web.rest.GlobalExceptionHandler;
import com.agpf.languages.studies.infrastructure.adapter.in.web.rest.lyrics.LyricsController;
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

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LyricsController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class, JwtAuthenticationFilter.class})
class LyricsControllerTest {

    private static final String VALID_TOKEN = "valid-jwt-token";
    private static final UUID USER_ID = UUID.randomUUID();
    private static final AuthenticatedUser AUTH_USER = new AuthenticatedUser(USER_ID, "andrew", UserRole.USER);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnalyzeLyricsService analyzeLyricsService;

    @MockitoBean
    private TokenProviderPort tokenProviderPort;

    @Test
    void shouldReturnUnauthorizedWhenMissingJwt() throws Exception {
        mockMvc.perform(get("/api/v1/lyrics").param("songName", "AC/DC - Back in Black"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(analyzeLyricsService);
    }

    @Test
    void shouldReturnAnalysisJsonWhenPostingLyricsWithValidJwt() throws Exception {
        when(tokenProviderPort.parseToken(VALID_TOKEN)).thenReturn(Optional.of(AUTH_USER));

        AnalyzeLyricsCommand command = new AnalyzeLyricsCommand(
                "Butterfly Fly Away",
                new Lyrics("Butterfly, fly away"),
                USER_ID
        );
        String requestJson = """
                {
                  "songName": "Butterfly Fly Away",
                  "lyrics": "Butterfly, fly away"
                }
                """;
        String expectedJson = "{\"blocos\":[{\"original\":\"Butterfly, fly away\"}]}";

        when(analyzeLyricsService.execute(command)).thenReturn(new LyricsAnalysis(expectedJson));

        mockMvc.perform(post("/api/v1/lyrics/analyze")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson));

        verify(analyzeLyricsService).execute(command);
    }

    @Test
    void shouldReturnBadRequestWhenInputValidationFails() throws Exception {
        when(tokenProviderPort.parseToken(VALID_TOKEN)).thenReturn(Optional.of(AUTH_USER));

        String invalidRequestJson = """
                {
                  "songName": "Butterfly Fly Away",
                  "lyrics": "   "
                }
                """;

        mockMvc.perform(post("/api/v1/lyrics/analyze")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequestJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(analyzeLyricsService);
    }

    @Test
    void shouldReturnAnalysisJsonWhenSongExistsByQueryParam() throws Exception {
        when(tokenProviderPort.parseToken(VALID_TOKEN)).thenReturn(Optional.of(AUTH_USER));

        String expectedJson = "{\"blocos\":[{\"original\":\"Back in black\"}]}";
        when(analyzeLyricsService.getLyricsBySongNameIfExists(USER_ID, "AC/DC - Back in Black"))
                .thenReturn(Optional.of(new LyricsAnalysis(expectedJson)));

        mockMvc.perform(get("/api/v1/lyrics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                        .param("songName", "AC/DC - Back in Black"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson));
    }

    @Test
    void shouldReturnNotFoundWhenSongDoesNotExist() throws Exception {
        when(tokenProviderPort.parseToken(VALID_TOKEN)).thenReturn(Optional.of(AUTH_USER));
        when(analyzeLyricsService.getLyricsBySongNameIfExists(USER_ID, "Unknown Song"))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/lyrics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                        .param("songName", "Unknown Song"))
                .andExpect(status().isNotFound());
    }
}
