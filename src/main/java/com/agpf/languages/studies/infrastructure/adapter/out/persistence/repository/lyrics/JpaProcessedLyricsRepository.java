package com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.lyrics;

import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.lyrics.ProcessedLyricsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaProcessedLyricsRepository extends JpaRepository<ProcessedLyricsEntity, UUID> {

    Optional<ProcessedLyricsEntity> findByLyricsHash(String lyricsHash);

    Optional<ProcessedLyricsEntity> findFirstBySongNameIgnoreCaseOrderByCreatedAtDesc(String songName);
}
