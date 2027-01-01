package com.agpf.languages.studies.application.service.cards;

import com.agpf.languages.studies.application.command.cards.MemoryCardAnswerCommand;
import com.agpf.languages.studies.application.command.cards.MemoryCardCommand;
import com.agpf.languages.studies.application.output.cards.MemoryCardOutput;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.cards.MemoryCardEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.cards.JpaMemoryCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MemoryCardService {

    private final JpaMemoryCardRepository memoryCardRepository;

    public String addMemoryCard(MemoryCardCommand command) {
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

        memoryCardRepository.save(entity);

        return "Card de memória salvo.";
    }

    public List<MemoryCardOutput> getMemoryCards(int size, int page) {
        PageRequest pageRequest = PageRequest.of(page, size);
        return memoryCardRepository.findAllMemoryCards(pageRequest);
    }

    public List<MemoryCardOutput> getMemoryCardsForTest(int size) {
        if (size <= 0)
            throw new IllegalArgumentException("O tamanho da lista de testes deve ser maior que zero.");

        List<MemoryCardEntity> shuffled = new ArrayList<>(memoryCardRepository.findByForStudiesTrue());
        Collections.shuffle(shuffled);

        return shuffled.stream()
                .limit(size)
                .map(MemoryCardOutput::from)
                .toList();
    }

    @Transactional
    public String saveTestAnswers(List<MemoryCardAnswerCommand> commands) {
        if (commands == null || commands.isEmpty())
            throw new IllegalArgumentException("A lista de respostas não pode ser vazia.");

        Set<UUID> cardIds = commands.stream()
                .map(MemoryCardAnswerCommand::idMemoryCard)
                .collect(Collectors.toSet());

        Map<UUID, MemoryCardEntity> cardsById = memoryCardRepository.findAllById(cardIds).stream()
                .collect(Collectors.toMap(MemoryCardEntity::getId, Function.identity()));

        for (MemoryCardAnswerCommand command : commands) {
            MemoryCardEntity memoryCard = cardsById.get(command.idMemoryCard());
            if (memoryCard == null)
                continue;

            if (command.isCorrect())
                memoryCard.setAmountCorrect(memoryCard.getAmountCorrect() + 1);
            else
                memoryCard.setAmountErrors(memoryCard.getAmountErrors() + 1);

            memoryCard.setAmountTests(memoryCard.getAmountTests() + 1);
        }

        return "Resultados salvos.";
    }
}
