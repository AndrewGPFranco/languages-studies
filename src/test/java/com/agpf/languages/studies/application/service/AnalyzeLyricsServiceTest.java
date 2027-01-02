package com.agpf.languages.studies.application.service;

import com.agpf.languages.studies.application.command.lyrics.AnalyzeLyricsCommand;
import com.agpf.languages.studies.application.service.lyrics.AnalyzeLyricsService;
import com.agpf.languages.studies.domain.enums.AiModelType;
import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.enums.UserRole;
import com.agpf.languages.studies.domain.model.lyrics.Lyrics;
import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.lyrics.ProcessedLyricsEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.user.UserEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.lyrics.JpaProcessedLyricsRepository;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.user.JpaUserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AnalyzeLyricsServiceTest {

    @Test
    void shouldCallAnalyzerAndPersistWhenCacheMisses() {
        String expectedJson = "{\"blocos\":[]}";
        AtomicInteger analyzerCalls = new AtomicInteger();
        LyricsAnalyzerPort stubAnalyzer = stubAnalyzer(analyzerCalls, expectedJson);
        JpaProcessedLyricsRepository repository = mock(JpaProcessedLyricsRepository.class);
        JpaUserRepository userRepository = mock(JpaUserRepository.class);

        UUID userId = UUID.randomUUID();
        UserEntity user = buildUser(userId, "andrew");
        AnalyzeLyricsCommand command = new AnalyzeLyricsCommand(
                "Butterfly Fly Away",
                new Lyrics("Butterfly, fly away"),
                userId
        );
        String expectedHash = command.lyrics().sha256Hash(LanguageType.ENGLISH);

        when(repository.findByUserIdAndLyricsHash(userId, expectedHash)).thenReturn(Optional.empty());
        when(userRepository.getReferenceById(userId)).thenReturn(user);
        when(repository.save(any(ProcessedLyricsEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AnalyzeLyricsService service = new AnalyzeLyricsService(userRepository, stubAnalyzer, repository);
        LyricsAnalysis result = service.execute(command);

        assertThat(result.content()).isEqualTo(expectedJson);
        assertThat(analyzerCalls.get()).isEqualTo(1);

        ArgumentCaptor<ProcessedLyricsEntity> captor = ArgumentCaptor.forClass(ProcessedLyricsEntity.class);
        verify(repository).save(captor.capture());
        ProcessedLyricsEntity saved = captor.getValue();
        assertThat(saved.getSongName()).isEqualTo("Butterfly Fly Away");
        assertThat(saved.getAiModel()).isEqualTo(AiModelType.GEMINI);
        assertThat(saved.getLyricsHash()).isEqualTo(expectedHash);
        assertThat(saved.getAnalysis()).isEqualTo(expectedJson);
        assertThat(saved.getUser()).isSameAs(user);
    }

    @Test
    void shouldReturnCachedAnalysisWithoutCallingAnalyzerWhenHashExistsForUser() {
        AtomicInteger analyzerCalls = new AtomicInteger();
        LyricsAnalyzerPort stubAnalyzer = stubAnalyzer(analyzerCalls, "{\"blocos\":[{\"original\":\"new\"}]}");
        JpaProcessedLyricsRepository repository = mock(JpaProcessedLyricsRepository.class);
        JpaUserRepository userRepository = mock(JpaUserRepository.class);

        UUID userId = UUID.randomUUID();
        UserEntity user = buildUser(userId, "andrew");
        Lyrics lyrics = new Lyrics("Butterfly, fly away");
        String hash = lyrics.sha256Hash(LanguageType.ENGLISH);
        ProcessedLyricsEntity cached = new ProcessedLyricsEntity(
                "Butterfly Fly Away",
                "{\"blocos\":[{\"original\":\"cached\"}]}",
                LanguageType.ENGLISH,
                AiModelType.GEMINI,
                hash,
                user
        );
        when(repository.findByUserIdAndLyricsHash(userId, hash)).thenReturn(Optional.of(cached));

        AnalyzeLyricsService service = new AnalyzeLyricsService(userRepository, stubAnalyzer, repository);
        AnalyzeLyricsCommand command = new AnalyzeLyricsCommand(
                "Butterfly Fly Away",
                new Lyrics("  BUTTERFLY,   fly away\n"),
                userId
        );

        LyricsAnalysis result = service.execute(command);

        assertThat(result.content()).isEqualTo("{\"blocos\":[{\"original\":\"cached\"}]}");
        assertThat(analyzerCalls.get()).isZero();
    }

    @Test
    void shouldReturnExistingRecordWhenSaveHitsUniqueConstraintRaceCondition() {
        LyricsAnalyzerPort stubAnalyzer = stubAnalyzer(new AtomicInteger(), "{\"blocos\":[{\"original\":\"new\"}]}");
        JpaProcessedLyricsRepository repository = mock(JpaProcessedLyricsRepository.class);
        JpaUserRepository userRepository = mock(JpaUserRepository.class);

        UUID userId = UUID.randomUUID();
        UserEntity user = buildUser(userId, "andrew");
        AnalyzeLyricsCommand command = new AnalyzeLyricsCommand(
                "Butterfly Fly Away",
                new Lyrics("Butterfly, fly away"),
                userId
        );
        String hash = command.lyrics().sha256Hash(LanguageType.ENGLISH);
        ProcessedLyricsEntity existing = new ProcessedLyricsEntity(
                "Butterfly Fly Away",
                "{\"blocos\":[{\"original\":\"existing\"}]}",
                LanguageType.ENGLISH,
                AiModelType.GEMINI,
                hash,
                user
        );

        when(repository.findByUserIdAndLyricsHash(userId, hash))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(existing));
        when(userRepository.getReferenceById(userId)).thenReturn(user);
        when(repository.save(any(ProcessedLyricsEntity.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate key"));

        AnalyzeLyricsService service = new AnalyzeLyricsService(userRepository, stubAnalyzer, repository);
        LyricsAnalysis result = service.execute(command);

        assertThat(result.content()).isEqualTo("{\"blocos\":[{\"original\":\"existing\"}]}");
    }

    @Test
    void shouldFindExistingAnalysisBySongNameCaseInsensitivelyForUser() {
        JpaProcessedLyricsRepository repository = mock(JpaProcessedLyricsRepository.class);
        JpaUserRepository userRepository = mock(JpaUserRepository.class);
        UUID userId = UUID.randomUUID();
        UserEntity user = buildUser(userId, "andrew");
        ProcessedLyricsEntity entity = new ProcessedLyricsEntity(
                "Butterfly Fly Away",
                "{\"blocos\":[{\"original\":\"cached\"}]}",
                LanguageType.ENGLISH,
                AiModelType.GEMINI,
                "a".repeat(64),
                user
        );
        when(repository.findFirstByUserIdAndSongNameIgnoreCaseOrderByCreatedAtDesc(userId, "butterfly fly away"))
                .thenReturn(Optional.of(entity));

        AnalyzeLyricsService service = new AnalyzeLyricsService(
                userRepository,
                stubAnalyzer(new AtomicInteger(), "{\"blocos\":[]}"),
                repository
        );

        assertThat(service.getLyricsBySongNameIfExists(userId, "  butterfly fly away  "))
                .isPresent()
                .get()
                .extracting(LyricsAnalysis::content)
                .isEqualTo("{\"blocos\":[{\"original\":\"cached\"}]}");
        assertThat(service.getLyricsBySongNameIfExists(userId, "   ")).isEmpty();
        assertThat(service.getLyricsBySongNameIfExists(userId, null)).isEmpty();
    }

    @Test
    void shouldRejectNullCommandAndInvalidCommandFieldsBeforeCallingAnalyzer() {
        AnalyzeLyricsService service = new AnalyzeLyricsService(
                mock(JpaUserRepository.class),
                stubAnalyzer(new AtomicInteger(), "{\"blocos\":[]}"),
                mock(JpaProcessedLyricsRepository.class)
        );
        UUID userId = UUID.randomUUID();

        assertThatThrownBy(() -> service.execute(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new AnalyzeLyricsCommand(" ", new Lyrics("abc"), userId))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AnalyzeLyricsCommand("a".repeat(51), new Lyrics("abc"), userId))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AnalyzeLyricsCommand("Song", new Lyrics("abc"), null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new AnalyzeLyricsCommand("Song", null, userId))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectBlankOrNullExcerptBeforeCallingAnalyzer() {
        AtomicInteger analyzerCalls = new AtomicInteger();
        AnalyzeLyricsService service = new AnalyzeLyricsService(
                mock(JpaUserRepository.class),
                stubAnalyzer(analyzerCalls, "{\"blocos\":[]}"),
                mock(JpaProcessedLyricsRepository.class)
        );

        assertThatThrownBy(() -> service.translateExcerpt(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.translateExcerpt("   ")).isInstanceOf(IllegalArgumentException.class);
        assertThat(analyzerCalls.get()).isZero();
    }

    private static UserEntity buildUser(UUID id, String username) {
        UserEntity user = new UserEntity(username, username + "@example.com", "hashed", UserRole.USER);
        user.setId(id);
        return user;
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

            @Override
            public String translateExcerpt(String excerpt) {
                calls.incrementAndGet();
                return "tradução";
            }
        };
    }
}
