package com.agpf.languages.studies.application.service.cards;

import com.agpf.languages.studies.application.command.cards.MemoryCardAnswerCommand;
import com.agpf.languages.studies.application.command.cards.MemoryCardCommand;
import com.agpf.languages.studies.application.output.cards.MemoryCardOutput;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.cards.MemoryCardEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.user.UserEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.cards.JpaMemoryCardRepository;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.user.JpaUserRepository;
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
    private final JpaUserRepository userRepository;

    @Transactional
    public String addMemoryCard(MemoryCardCommand command) {
        Objects.requireNonNull(command, "command não pode ser nulo.");

        UserEntity userRef = userRepository.getReferenceById(command.userId());

        MemoryCardEntity entity = new MemoryCardEntity(
                0,
                0,
                0,
                command.forStudies(),
                command.originalText(),
                command.translatedText(),
                command.sourceCard(),
                command.language(),
                userRef
        );

        memoryCardRepository.save(entity);

        return "Card de memória salvo.";
    }

    public List<MemoryCardOutput> getMemoryCards(UUID userId, int size, int page) {
        Objects.requireNonNull(userId, "userId não pode ser nulo.");
        PageRequest pageRequest = PageRequest.of(page, size);
        return memoryCardRepository.findAllMemoryCardsByUserId(userId, pageRequest);
    }

    public List<MemoryCardOutput> getMemoryCardsForTest(UUID userId, int size) {
        Objects.requireNonNull(userId, "userId não pode ser nulo.");
        if (size <= 0)
            throw new IllegalArgumentException("O tamanho da lista de testes deve ser maior que zero.");

        List<MemoryCardEntity> shuffled = new ArrayList<>(memoryCardRepository.findByUserIdAndForStudiesTrue(userId));
        Collections.shuffle(shuffled);

        return shuffled.stream()
                .limit(size)
                .map(MemoryCardOutput::from)
                .toList();
    }

    @Transactional
    public String saveTestAnswers(UUID userId, List<MemoryCardAnswerCommand> commands) {
        Objects.requireNonNull(userId, "userId não pode ser nulo.");
        if (commands == null || commands.isEmpty())
            throw new IllegalArgumentException("A lista de respostas não pode ser vazia.");

        Set<UUID> cardIds = commands.stream()
                .map(MemoryCardAnswerCommand::idMemoryCard)
                .collect(Collectors.toSet());

        Map<UUID, MemoryCardEntity> cardsById = memoryCardRepository.findAllByIdInAndUserId(cardIds, userId).stream()
                .collect(Collectors.toMap(MemoryCardEntity::getId, Function.identity()));

        for (MemoryCardAnswerCommand command : commands) {
            MemoryCardEntity memoryCard = cardsById.get(command.idMemoryCard());
            if (memoryCard == null)
                continue;

            if (command.isCorrect())
                memoryCard.setAmountCorrect(memoryCard.getAmountCorrect() + 1);
            else
                memoryCard.setAmountErrors(memoryCard.getAmountErrors() + 1);

            if (command.keepsForStudies())
                memoryCard.setForStudies(true);
            else
                memoryCard.setForStudies(false);

            memoryCard.setAmountTests(memoryCard.getAmountTests() + 1);
        }

        return "Resultados salvos.";
    }
}
