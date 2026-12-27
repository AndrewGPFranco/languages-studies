package com.agpf.languages.studies.infrastructure.adapter.out.persistence;

import com.agpf.languages.studies.domain.model.ProcessedLyrics;
import com.agpf.languages.studies.domain.port.out.repositories.ProcessedLyricsRepository;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.ProcessedLyricsEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.mapper.ProcessedLyricsMapper;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.JpaProcessedLyricsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProcessedLyricsPersistenceAdapter implements ProcessedLyricsRepository {

    private final ProcessedLyricsMapper mapper;
    private final JpaProcessedLyricsRepository jpaRepository;

    @Override
    public ProcessedLyrics save(ProcessedLyrics processedLyrics) {
        ProcessedLyricsEntity entity = mapper.toEntity(processedLyrics);
        ProcessedLyricsEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<ProcessedLyrics> findByLyricsHash(String lyricsHash) {
        return jpaRepository.findByLyricsHash(lyricsHash).map(mapper::toDomain);
    }

    @Override
    public Optional<String> findBySongName(String songName) {
        return jpaRepository.findBySongName(songName);
    }
}
