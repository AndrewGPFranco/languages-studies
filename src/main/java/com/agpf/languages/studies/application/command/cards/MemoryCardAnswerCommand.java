package com.agpf.languages.studies.application.command.cards;

import java.util.Objects;
import java.util.UUID;

public record MemoryCardAnswerCommand(
        UUID idMemoryCard,
        boolean isCorrect,
        boolean keepsForStudies
) {
    public MemoryCardAnswerCommand {
        Objects.requireNonNull(idMemoryCard, "O id do card de memória é obrigatório.");
    }
}
