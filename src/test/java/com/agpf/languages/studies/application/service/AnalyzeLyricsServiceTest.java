package com.agpf.languages.studies.application.service;

import com.agpf.languages.studies.domain.model.Lyrics;
import com.agpf.languages.studies.domain.model.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnalyzeLyricsServiceTest {

    @Test
    void shouldDelegateAnalysisToOutputPort() {
        String expectedJson = "{\"blocos\":[]}";
        LyricsAnalyzerPort stubPort = lyrics -> new LyricsAnalysis(expectedJson);
        AnalyzeLyricsService service = new AnalyzeLyricsService(stubPort);

        LyricsAnalysis result = service.execute(new Lyrics("Butterfly, fly away"));

        assertThat(result.content()).isEqualTo(expectedJson);
    }

    @Test
    void shouldRejectNullLyrics() {
        LyricsAnalyzerPort stubPort = lyrics -> new LyricsAnalysis("{\"blocos\":[]}");
        AnalyzeLyricsService service = new AnalyzeLyricsService(stubPort);

        assertThatThrownBy(() -> service.execute(null)).isInstanceOf(NullPointerException.class);
    }
}
