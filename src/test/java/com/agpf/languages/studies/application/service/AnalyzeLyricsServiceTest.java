package com.agpf.languages.studies.application.service;

import com.agpf.languages.studies.application.service.lyrics.AnalyzeLyricsService;
import com.agpf.languages.studies.domain.enums.AiModelType;
import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.model.lyrics.Lyrics;
import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.model.lyrics.ProcessedLyrics;
import com.agpf.languages.studies.domain.port.in.lyrics.AnalyzeLyricsCommand;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import com.agpf.languages.studies.domain.port.out.repositories.lyrics.ProcessedLyricsRepository;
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
        LyricsAnalyzerPort stubAnalyzer = stubAnalyzer(analyzerCalls, expectedJson);
        InMemoryProcessedLyricsRepository repository = new InMemoryProcessedLyricsRepository();
        AnalyzeLyricsService service = new AnalyzeLyricsService(stubAnalyzer, repository);

        AnalyzeLyricsCommand command = new AnalyzeLyricsCommand(
                "Butterfly Fly Away",
                new Lyrics("Butterfly, fly away"),
                "andrew"
        );

        LyricsAnalysis result = service.execute(command);

        assertThat(result.content()).isEqualTo(expectedJson);
        assertThat(analyzerCalls.get()).isEqualTo(1);

        String expectedHash = command.lyrics().sha256Hash(LanguageType.ENGLISH);
        Optional<ProcessedLyrics> saved = repository.findByLyricsHash(expectedHash);
        assertThat(saved).isPresent();
        assertThat(saved.get().songName()).isEqualTo("Butterfly Fly Away");
        assertThat(saved.get().aiModel()).isEqualTo(AiModelType.GEMINI);
        assertThat(saved.get().analysis().content()).isEqualTo(expectedJson);
    }

    @Test
    void shouldReturnCachedAnalysisWithoutCallingAnalyzerWhenHashExists() {
        AtomicInteger analyzerCalls = new AtomicInteger();
        LyricsAnalyzerPort stubAnalyzer = stubAnalyzer(analyzerCalls, "{\"blocos\":[{\"original\":\"new\"}]}");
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
        AnalyzeLyricsCommand command = new AnalyzeLyricsCommand(
                "Butterfly Fly Away",
                new Lyrics("  BUTTERFLY,   fly away\n"),
                "andrew"
        );

        LyricsAnalysis result = service.execute(command);

        assertThat(result.content()).isEqualTo("{\"blocos\":[{\"original\":\"cached\"}]}");
        assertThat(analyzerCalls.get()).isZero();
    }

    @Test
    void shouldFindExistingAnalysisBySongNameCaseInsensitively() {
        InMemoryProcessedLyricsRepository repository = new InMemoryProcessedLyricsRepository();
        Lyrics lyrics = new Lyrics("Butterfly, fly away");
        repository.save(ProcessedLyrics.create(
                "Butterfly Fly Away",
                new LyricsAnalysis("{\"blocos\":[{\"original\":\"cached\"}]}"),
                LanguageType.ENGLISH,
                AiModelType.GEMINI,
                lyrics.sha256Hash(LanguageType.ENGLISH),
                "andrew"
        ));

        AnalyzeLyricsService service = new AnalyzeLyricsService(
                stubAnalyzer(new AtomicInteger(), "{\"blocos\":[]}"),
                repository
        );

        assertThat(service.getLyricsBySongNameIfExists("  butterfly fly away  "))
                .isPresent()
                .get()
                .extracting(LyricsAnalysis::content)
                .isEqualTo("{\"blocos\":[{\"original\":\"cached\"}]}");
        assertThat(service.getLyricsBySongNameIfExists("   ")).isEmpty();
        assertThat(service.getLyricsBySongNameIfExists(null)).isEmpty();
    }

    @Test
    void shouldRejectNullCommandAndInvalidCommandFieldsBeforeCallingAnalyzer() {
        AnalyzeLyricsService service = new AnalyzeLyricsService(
                stubAnalyzer(new AtomicInteger(), "{\"blocos\":[]}"),
                new InMemoryProcessedLyricsRepository()
        );

        assertThatThrownBy(() -> service.execute(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new AnalyzeLyricsCommand(" ", new Lyrics("abc"), "andrew"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AnalyzeLyricsCommand("a".repeat(51), new Lyrics("abc"), "andrew"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AnalyzeLyricsCommand("Song", new Lyrics("abc"), "a".repeat(26)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AnalyzeLyricsCommand("Song", null, "andrew"))
                .isInstanceOf(NullPointerException.class);
    }

    private static LyricsAnalyzerPort stubAnalyzer(AtomicInteger calls, String responseJson) {
        return new LyricsAnalyzerPort() {
            @Override
            public LyricsAnalysis analyze(Lyrics lyrics, String songName) {
                calls.incrementAndGet();
                return new LyricsAnalysis(responseJson);
            }

            @Override
            public AiModelType modelType() {
                return AiModelType.GEMINI;
            }
        };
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
        public Optional<LyricsAnalysis> findBySongName(String songName) {
            return storage.values().stream()
                    .filter(item -> item.songName().equalsIgnoreCase(songName))
                    .map(ProcessedLyrics::analysis)
                    .findFirst();
        }
    }
}
