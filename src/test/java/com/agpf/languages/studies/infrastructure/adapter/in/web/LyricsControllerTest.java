package com.agpf.languages.studies.infrastructure.adapter.in.web;

import com.agpf.languages.studies.domain.model.lyrics.Lyrics;
import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.in.lyrics.AnalyzeLyricsCommand;
import com.agpf.languages.studies.domain.port.in.lyrics.AnalyzeLyricsUseCase;
import com.agpf.languages.studies.infrastructure.adapter.in.web.rest.lyrics.LyricsController;
import com.agpf.languages.studies.infrastructure.adapter.in.web.rest.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LyricsController.class)
@Import(GlobalExceptionHandler.class)
class LyricsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnalyzeLyricsUseCase analyzeLyricsUseCase;

    @Test
    void shouldReturnAnalysisJsonWhenPostingLyrics() throws Exception {
        AnalyzeLyricsCommand command = new AnalyzeLyricsCommand(
                "Butterfly Fly Away",
                new Lyrics("Butterfly, fly away"),
                "andrew"
        );
        String requestJson = """
                {
                  "songName": "Butterfly Fly Away",
                  "lyrics": "Butterfly, fly away",
                  "username": "andrew"
                }
                """;
        String expectedJson = "{\"blocos\":[{\"original\":\"Butterfly, fly away\"}]}";

        when(analyzeLyricsUseCase.execute(command)).thenReturn(new LyricsAnalysis(expectedJson));

        mockMvc.perform(post("/api/v1/lyrics/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson));

        verify(analyzeLyricsUseCase).execute(command);
    }

    @Test
    void shouldReturnBadRequestWhenInputValidationFails() throws Exception {
        String invalidRequestJson = """
                {
                  "songName": "Butterfly Fly Away",
                  "lyrics": "   ",
                  "username": "andrew"
                }
                """;

        mockMvc.perform(post("/api/v1/lyrics/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequestJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(analyzeLyricsUseCase);
    }

    @Test
    void shouldReturnAnalysisJsonWhenSongExistsByQueryParam() throws Exception {
        String expectedJson = "{\"blocos\":[{\"original\":\"Back in black\"}]}";
        when(analyzeLyricsUseCase.getLyricsBySongNameIfExists("AC/DC - Back in Black"))
                .thenReturn(Optional.of(new LyricsAnalysis(expectedJson)));

        mockMvc.perform(get("/api/v1/lyrics").param("songName", "AC/DC - Back in Black"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson));
    }

    @Test
    void shouldReturnNotFoundWhenSongDoesNotExist() throws Exception {
        when(analyzeLyricsUseCase.getLyricsBySongNameIfExists("Unknown Song"))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/lyrics").param("songName", "Unknown Song"))
                .andExpect(status().isNotFound());
    }
}
