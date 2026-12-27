package com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository;

import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.ProcessedLyricsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface JpaProcessedLyricsRepository extends JpaRepository<ProcessedLyricsEntity, UUID> {

    Optional<ProcessedLyricsEntity> findByLyricsHash(String lyricsHash);

    @Query("select p.analysis from ProcessedLyricsEntity p where p.songName = :name")
    Optional<String> findBySongName(String name);
}
