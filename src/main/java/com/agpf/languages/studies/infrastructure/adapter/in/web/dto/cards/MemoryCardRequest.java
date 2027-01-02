package com.agpf.languages.studies.infrastructure.adapter.in.web.dto.cards;

import com.agpf.languages.studies.application.command.cards.MemoryCardCommand;
import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.enums.SourceCardType;

import java.util.UUID;

public record MemoryCardRequest(
        String originalText,
        String translatedText,
        LanguageType language,
        SourceCardType sourceCard,
        Boolean forStudies
) {
    public MemoryCardCommand toCommand(UUID userId) {
        return new MemoryCardCommand(
                originalText,
                translatedText,
                language,
                sourceCard,
                Boolean.TRUE.equals(forStudies),
                userId
        );
    }
}
