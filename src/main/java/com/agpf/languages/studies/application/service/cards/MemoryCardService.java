package com.agpf.languages.studies.application.service.cards;

import com.agpf.languages.studies.application.command.cards.MemoryCardCommand;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.cards.MemoryCardEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.cards.JpaMemoryCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MemoryCardService {

    private final JpaMemoryCardRepository memoryCardRepository;

    public MemoryCardEntity addMemoryCard(MemoryCardCommand command) {
        Objects.requireNonNull(command, "command não pode ser nulo.");

        MemoryCardEntity entity = new MemoryCardEntity(
                0,
                0,
                0,
                command.forStudies(),
                command.originalText(),
                command.translatedText(),
                command.sourceCard(),
                command.language(),
                command.username()
        );

        return memoryCardRepository.save(entity);
    }
}
