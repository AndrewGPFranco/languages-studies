package com.agpf.languages.studies.infrastructure.adapter.out.persistence;

import com.agpf.languages.studies.domain.enums.AiModelType;
import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.model.lyrics.ProcessedLyrics;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.lyrics.ProcessedLyricsEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.mapper.ProcessedLyricsMapper;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.lyrics.JpaProcessedLyricsRepository;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProcessedLyricsPersistenceAdapterTest {

    @Test
    void shouldReturnExistingRecordWhenSaveHitsUniqueConstraintRaceCondition() {
        JpaProcessedLyricsRepository jpaRepository = mock(JpaProcessedLyricsRepository.class);
        ProcessedLyricsMapper mapper = new ProcessedLyricsMapper();
        ProcessedLyricsPersistenceAdapter adapter = new ProcessedLyricsPersistenceAdapter(mapper, jpaRepository);

        String hash = "a".repeat(64);
        ProcessedLyrics toSave = ProcessedLyrics.create(
                "Butterfly Fly Away",
                new LyricsAnalysis("{\"blocos\":[{\"original\":\"new\"}]}"),
                LanguageType.ENGLISH,
                AiModelType.GEMINI,
                hash,
                "andrew"
        );

        ProcessedLyricsEntity existing = new ProcessedLyricsEntity(
                "Butterfly Fly Away",
                "{\"blocos\":[{\"original\":\"existing\"}]}",
                LanguageType.ENGLISH,
                AiModelType.GEMINI,
                hash,
                "other"
        );
        existing.setId(UUID.randomUUID());
        existing.setCreatedAt(Instant.now());
        existing.setUpdatedAt(Instant.now());

        when(jpaRepository.save(any())).thenThrow(new DataIntegrityViolationException("duplicate key"));
        when(jpaRepository.findByLyricsHash(hash)).thenReturn(Optional.of(existing));

        ProcessedLyrics result = adapter.save(toSave);

        assertThat(result.id()).isEqualTo(existing.getId());
        assertThat(result.analysis().content()).isEqualTo("{\"blocos\":[{\"original\":\"existing\"}]}");
    }
}
