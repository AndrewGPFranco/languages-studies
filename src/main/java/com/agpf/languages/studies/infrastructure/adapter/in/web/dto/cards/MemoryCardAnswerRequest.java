package com.agpf.languages.studies.infrastructure.adapter.in.web.dto.cards;

import com.agpf.languages.studies.application.command.cards.MemoryCardAnswerCommand;

import java.util.UUID;

public record MemoryCardAnswerRequest(
        UUID idMemoryCard,
        boolean isCorrect,
        boolean keepsForStudies
) {

    public MemoryCardAnswerCommand toCommand() {
        return new MemoryCardAnswerCommand(idMemoryCard, isCorrect, keepsForStudies);
    }
}
