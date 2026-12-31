package com.agpf.languages.studies.application.service.cards;

import com.agpf.languages.studies.domain.model.cards.MemoryCard;
import com.agpf.languages.studies.domain.port.in.cards.MemoryCardCommand;
import com.agpf.languages.studies.domain.port.in.cards.MemoryCardUseCase;
import com.agpf.languages.studies.domain.port.out.MemoryCardPort;
import com.agpf.languages.studies.domain.port.out.repositories.cards.MemoryCardRepository;

import java.util.Objects;

public class MemoryCardService implements MemoryCardUseCase {

    private final MemoryCardPort memoryCardPort;
    private final MemoryCardRepository memoryCardRepository;

    public MemoryCardService(MemoryCardPort memoryCardPort, MemoryCardRepository memoryCardRepository) {
        this.memoryCardPort = memoryCardPort;
        this.memoryCardRepository = memoryCardRepository;
    }

    @Override
    public String addMemoryCard(MemoryCardCommand command) {
        Objects.requireNonNull(command, "command não pode ser nulo.");

        MemoryCard card = new MemoryCard();
    }
}
