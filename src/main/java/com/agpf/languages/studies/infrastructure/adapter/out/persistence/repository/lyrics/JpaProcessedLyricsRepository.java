package com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.lyrics;

import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.lyrics.ProcessedLyricsEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaProcessedLyricsRepository extends JpaRepository<ProcessedLyricsEntity, UUID> {

    Optional<ProcessedLyricsEntity> findByUserIdAndLyricsHash(UUID userId, String lyricsHash);

    Optional<ProcessedLyricsEntity> findFirstBySongNameIgnoreCaseOrderByCreatedAtDesc(String songName);

    @Query("select l.songName from ProcessedLyricsEntity l order by l.createdAt desc")
    List<String> findAllSongNamesByUserId(Pageable pageable);
}
