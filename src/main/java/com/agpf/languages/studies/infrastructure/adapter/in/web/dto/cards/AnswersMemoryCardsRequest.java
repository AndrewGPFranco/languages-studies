package com.agpf.languages.studies.infrastructure.adapter.in.web.dto.cards;

import com.agpf.languages.studies.application.command.cards.AnswersMemoryCardsCommand;

import java.util.UUID;

public record AnswersMemoryCardsRequest(
        UUID idMemoryCard,
        boolean isCorrect
) {

    public AnswersMemoryCardsCommand toCommand() {
        return new AnswersMemoryCardsCommand(idMemoryCard, isCorrect);
    }

}
