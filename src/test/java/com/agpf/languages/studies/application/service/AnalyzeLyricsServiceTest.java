package com.agpf.languages.studies.application.service;

import com.agpf.languages.studies.domain.enums.AiModelType;
import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.model.Lyrics;
import com.agpf.languages.studies.domain.model.LyricsAnalysis;
import com.agpf.languages.studies.domain.model.ProcessedLyrics;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import com.agpf.languages.studies.domain.port.out.repositories.ProcessedLyricsRepository;
import com.agpf.languages.studies.infrastructure.adapter.in.dtos.InputLyricsAnalysisDTO;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnalyzeLyricsServiceTest {

    @Test
    void shouldCallAnalyzerAndPersistWhenCacheMisses() {
        String expectedJson = "{\"blocos\":[]}";
        AtomicInteger analyzerCalls = new AtomicInteger();
        LyricsAnalyzerPort stubAnalyzer = input -> {
            analyzerCalls.incrementAndGet();
            return new LyricsAnalysis(expectedJson);
        };
        InMemoryProcessedLyricsRepository repository = new InMemoryProcessedLyricsRepository();
        AnalyzeLyricsService service = new AnalyzeLyricsService(stubAnalyzer, repository);

        InputLyricsAnalysisDTO input = new InputLyricsAnalysisDTO(
                "Butterfly Fly Away",
                new Lyrics("Butterfly, fly away"),
                "andrew"
        );

        LyricsAnalysis result = service.execute(input);

        assertThat(result.content()).isEqualTo(expectedJson);
        assertThat(analyzerCalls.get()).isEqualTo(1);

        String expectedHash = input.lyrics().sha256Hash(LanguageType.ENGLISH);
        Optional<ProcessedLyrics> saved = repository.findByLyricsHash(expectedHash);
        assertThat(saved).isPresent();
        assertThat(saved.get().songName()).isEqualTo("Butterfly Fly Away");
        assertThat(saved.get().aiModel()).isEqualTo(AiModelType.GEMINI);
        assertThat(saved.get().analysis().content()).isEqualTo(expectedJson);
    }

    @Test
    void shouldReturnCachedAnalysisWithoutCallingAnalyzerWhenHashExists() {
        AtomicInteger analyzerCalls = new AtomicInteger();
        LyricsAnalyzerPort stubAnalyzer = input -> {
            analyzerCalls.incrementAndGet();
            return new LyricsAnalysis("{\"blocos\":[{\"original\":\"new\"}]}");
        };
        InMemoryProcessedLyricsRepository repository = new InMemoryProcessedLyricsRepository();
        Lyrics lyrics = new Lyrics("Butterfly, fly away");
        String hash = lyrics.sha256Hash(LanguageType.ENGLISH);
        repository.save(ProcessedLyrics.create(
                "Butterfly Fly Away",
                new LyricsAnalysis("{\"blocos\":[{\"original\":\"cached\"}]}"),
                LanguageType.ENGLISH,
                AiModelType.GEMINI,
                hash,
                "andrew"
        ));

        AnalyzeLyricsService service = new AnalyzeLyricsService(stubAnalyzer, repository);
        InputLyricsAnalysisDTO input = new InputLyricsAnalysisDTO(
                "Butterfly Fly Away",
                new Lyrics("  BUTTERFLY,   fly away\n"),
                "andrew"
        );

        LyricsAnalysis result = service.execute(input);

        assertThat(result.content()).isEqualTo("{\"blocos\":[{\"original\":\"cached\"}]}");
        assertThat(analyzerCalls.get()).isZero();
    }

    @Test
    void shouldRejectNullDtoOrNullLyrics() {
        LyricsAnalyzerPort stubAnalyzer = input -> new LyricsAnalysis("{\"blocos\":[]}");
        AnalyzeLyricsService service = new AnalyzeLyricsService(stubAnalyzer, new InMemoryProcessedLyricsRepository());
        InputLyricsAnalysisDTO inputWithNullLyrics = new InputLyricsAnalysisDTO("Butterfly Fly Away", null, "andrew");

        assertThatThrownBy(() -> service.execute(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.execute(inputWithNullLyrics)).isInstanceOf(NullPointerException.class);
    }

    private static class InMemoryProcessedLyricsRepository implements ProcessedLyricsRepository {
        private final Map<String, ProcessedLyrics> storage = new HashMap<>();

        @Override
        public ProcessedLyrics save(ProcessedLyrics processedLyrics) {
            storage.put(processedLyrics.lyricsHash(), processedLyrics);
            return processedLyrics;
        }

        @Override
        public Optional<ProcessedLyrics> findByLyricsHash(String lyricsHash) {
            return Optional.ofNullable(storage.get(lyricsHash));
        }

        @Override
        public Optional<String> findBySongName(String songName) {
            return Optional.empty();
        }
    }
}
