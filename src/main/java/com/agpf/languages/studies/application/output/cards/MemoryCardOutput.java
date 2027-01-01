package com.agpf.languages.studies.application.output.cards;

import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.enums.SourceCardType;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.cards.MemoryCardEntity;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record MemoryCardOutput(
        UUID id,
        String originalText,
        String translatedText,
        LanguageType language,
        SourceCardType sourceCard,
        boolean forStudies,
        int amountTests,
        int amountCorrect,
        int amountErrors,
        Instant createdAt
) {

    public static MemoryCardOutput from(MemoryCardEntity entity) {
        Objects.requireNonNull(entity, "entity não pode ser nula.");

        return new MemoryCardOutput(
                entity.getId(),
                entity.getOriginalText(),
                entity.getTranslatedText(),
                entity.getLanguage(),
                entity.getSourceCard(),
                entity.isForStudies(),
                entity.getAmountTests(),
                entity.getAmountCorrect(),
                entity.getAmountErrors(),
                entity.getCreatedAt()
        );
    }
}
