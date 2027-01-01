package com.agpf.languages.studies.application.service.cards;

import com.agpf.languages.studies.application.command.cards.AnswersMemoryCardsCommand;
import com.agpf.languages.studies.application.command.cards.MemoryCardCommand;
import com.agpf.languages.studies.application.output.cards.OutputMemoryCard;
import com.agpf.languages.studies.infrastructure.adapter.in.web.dto.cards.AnswersMemoryCardsRequest;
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

    public List<OutputMemoryCard> getMemoryCards(int size, int page) {
        PageRequest pageRequest = PageRequest.of(page, size);
        return memoryCardRepository.getMemoryCards(pageRequest);
    }

    public List<OutputMemoryCard> getMemoryCardsForTestsOfMemory(int size) {
        List<MemoryCardEntity> list = memoryCardRepository.findAll().stream().toList();

        List<MemoryCardEntity> newList = new ArrayList<>(list);
        Collections.shuffle(newList);

        return list.stream().limit(size).map(c -> OutputMemoryCard.from(c)).toList();
    }

    @Transactional
    public String answersOfTestsMemory(List<AnswersMemoryCardsRequest> requests) {
        Map<UUID, AnswersMemoryCardsCommand> answersMap = requests
                .stream().map(r -> r.toCommand())
                .collect(Collectors.toMap(c -> c.idMemoryCard(), Function.identity()));

        List<MemoryCardEntity> cards = memoryCardRepository.findAllById(answersMap.keySet());

        cards.forEach(memoryCard -> {
            AnswersMemoryCardsCommand command = answersMap.get(memoryCard.getId());
            if (command.isCorrect())
                memoryCard.setAmountCorrect(memoryCard.getAmountCorrect() + 1);
            else
                memoryCard.setAmountErrors(memoryCard.getAmountErrors() + 1);

            memoryCard.setAmountTests(memoryCard.getAmountTests() + 1);
        });

        return "Resultados salvos.";
    }
}
