package com.agpf.languages.studies.infrastructure.adapter.out.persistence;

import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.model.lyrics.ProcessedLyrics;
import com.agpf.languages.studies.domain.port.out.repositories.lyrics.ProcessedLyricsRepository;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.lyrics.ProcessedLyricsEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.mapper.ProcessedLyricsMapper;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.lyrics.JpaProcessedLyricsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProcessedLyricsPersistenceAdapter implements ProcessedLyricsRepository {

    private final ProcessedLyricsMapper mapper;
    private final JpaProcessedLyricsRepository jpaRepository;

    @Override
    public ProcessedLyrics save(ProcessedLyrics processedLyrics) {
        try {
            ProcessedLyricsEntity entity = mapper.toEntity(processedLyrics);
            ProcessedLyricsEntity saved = jpaRepository.save(entity);
            return mapper.toDomain(saved);
        } catch (DataIntegrityViolationException ex) {
            return jpaRepository.findByLyricsHash(processedLyrics.lyricsHash())
                    .map(mapper::toDomain)
                    .orElseThrow(() -> ex);
        }
    }

    @Override
    public Optional<ProcessedLyrics> findByLyricsHash(String lyricsHash) {
        return jpaRepository.findByLyricsHash(lyricsHash).map(mapper::toDomain);
    }

    @Override
    public Optional<LyricsAnalysis> findBySongName(String songName) {
        return jpaRepository.findFirstBySongNameIgnoreCaseOrderByCreatedAtDesc(songName)
                .map(entity -> new LyricsAnalysis(entity.getAnalysis()));
    }
}
