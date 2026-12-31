package com.agpf.languages.studies.infrastructure.adapter.out.persistence.mapper;

import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.model.lyrics.ProcessedLyrics;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.lyrics.ProcessedLyricsEntity;
import org.springframework.stereotype.Component;

@Component
public class ProcessedLyricsMapper {

    public ProcessedLyricsEntity toEntity(ProcessedLyrics domain) {
        ProcessedLyricsEntity entity = new ProcessedLyricsEntity(
                domain.songName(),
                domain.analysis().content(),
                domain.language(),
                domain.aiModel(),
                domain.lyricsHash(),
                domain.username()
        );
        entity.setId(domain.id());
        entity.setCreatedAt(domain.createdAt());
        entity.setUpdatedAt(domain.updatedAt());
        return entity;
    }

    public ProcessedLyrics toDomain(ProcessedLyricsEntity entity) {
        return new ProcessedLyrics(
                entity.getId(),
                entity.getSongName(),
                new LyricsAnalysis(entity.getAnalysis()),
                entity.getLanguage(),
                entity.getAiModel(),
                entity.getLyricsHash(),
                entity.getUsername(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
