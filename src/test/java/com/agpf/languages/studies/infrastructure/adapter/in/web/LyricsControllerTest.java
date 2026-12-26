package com.agpf.languages.studies.infrastructure.adapter.in.web;

import com.agpf.languages.studies.domain.model.Lyrics;
import com.agpf.languages.studies.domain.model.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.in.AnalyzeLyricsUseCase;
import com.agpf.languages.studies.infrastructure.adapter.in.dtos.InputLyricsAnalysisDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LyricsController.class)
class LyricsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnalyzeLyricsUseCase analyzeLyricsUseCase;

    @Test
    void shouldReturnAnalysisJsonWhenPostingLyrics() throws Exception {
        InputLyricsAnalysisDTO input = new InputLyricsAnalysisDTO(
                "Butterfly Fly Away",
                new Lyrics("Butterfly, fly away"),
                "andrew"
        );
        String requestJson = """
                {
                  "songName": "Butterfly Fly Away",
                  "lyrics": {
                    "content": "Butterfly, fly away"
                  },
                  "username": "andrew"
                }
                """;
        String expectedJson = "{\"blocos\":[{\"original\":\"Butterfly, fly away\"}]}";

        when(analyzeLyricsUseCase.execute(input)).thenReturn(new LyricsAnalysis(expectedJson));

        mockMvc.perform(post("/api/v1/lyrics/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson));
    }
}
