package com.agpf.languages.studies.application.command.cards;

import com.agpf.languages.studies.infrastructure.adapter.in.web.dto.cards.AnswersMemoryCardsRequest;

import java.util.Objects;
import java.util.UUID;

public record AnswersMemoryCardsCommand(
        UUID idMemoryCard,
        boolean isCorrect
) {
    public AnswersMemoryCardsCommand {
        Objects.requireNonNull(idMemoryCard, "O id do card de memória é obrigatório.");
    }
}
