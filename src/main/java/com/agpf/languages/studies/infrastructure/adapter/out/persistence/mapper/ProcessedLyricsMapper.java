package com.agpf.languages.studies.infrastructure.adapter.out.persistence.mapper;

import com.agpf.languages.studies.domain.model.LyricsAnalysis;
import com.agpf.languages.studies.domain.model.ProcessedLyrics;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.ProcessedLyricsEntity;
import org.springframework.stereotype.Component;

@Component
public class ProcessedLyricsMapper {

    public ProcessedLyricsEntity toEntity(ProcessedLyrics domain) {
        return new ProcessedLyricsEntity(
                domain.songName(),
                domain.analysis().content(),
                domain.language(),
                domain.aiModel(),
                domain.lyricsHash(),
                domain.username()
        );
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
