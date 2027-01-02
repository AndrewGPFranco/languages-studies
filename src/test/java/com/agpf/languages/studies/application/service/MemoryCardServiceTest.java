package com.agpf.languages.studies.application.service;

import com.agpf.languages.studies.application.command.cards.MemoryCardAnswerCommand;
import com.agpf.languages.studies.application.command.cards.MemoryCardCommand;
import com.agpf.languages.studies.application.output.cards.MemoryCardOutput;
import com.agpf.languages.studies.application.service.cards.MemoryCardService;
import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.enums.SourceCardType;
import com.agpf.languages.studies.domain.enums.UserRole;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.cards.MemoryCardEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.user.UserEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.cards.JpaMemoryCardRepository;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.user.JpaUserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemoryCardServiceTest {

    @Test
    void shouldPersistMemoryCardLinkedToUserWhenCommandIsValid() {
        JpaMemoryCardRepository repository = mock(JpaMemoryCardRepository.class);
        JpaUserRepository userRepository = mock(JpaUserRepository.class);
        MemoryCardService service = new MemoryCardService(repository, userRepository);

        UUID userId = UUID.randomUUID();
        UserEntity user = buildUser(userId, "andrew");
        when(userRepository.getReferenceById(userId)).thenReturn(user);

        MemoryCardCommand command = new MemoryCardCommand(
                "break a leg",
                "boa sorte",
                LanguageType.ENGLISH,
                SourceCardType.LYRICS,
                true,
                userId
        );

        String response = service.addMemoryCard(command);

        assertThat(response).isEqualTo("Card de memória salvo.");
        ArgumentCaptor<MemoryCardEntity> captor = ArgumentCaptor.forClass(MemoryCardEntity.class);
        verify(repository).save(captor.capture());
        MemoryCardEntity saved = captor.getValue();
        assertThat(saved.getOriginalText()).isEqualTo("break a leg");
        assertThat(saved.getTranslatedText()).isEqualTo("boa sorte");
        assertThat(saved.isForStudies()).isTrue();
        assertThat(saved.getAmountTests()).isZero();
        assertThat(saved.getUser()).isSameAs(user);
    }

    @Test
    void shouldReturnOnlyForStudiesCardsOfUserLimitedBySize() {
        JpaMemoryCardRepository repository = mock(JpaMemoryCardRepository.class);
        JpaUserRepository userRepository = mock(JpaUserRepository.class);
        UUID userId = UUID.randomUUID();
        UserEntity user = buildUser(userId, "andrew");

        MemoryCardEntity card1 = buildCard(UUID.randomUUID(), "one", "um", true, user);
        MemoryCardEntity card2 = buildCard(UUID.randomUUID(), "two", "dois", true, user);
        MemoryCardEntity card3 = buildCard(UUID.randomUUID(), "three", "três", true, user);
        when(repository.findByUserIdAndForStudiesTrue(userId)).thenReturn(List.of(card1, card2, card3));

        MemoryCardService service = new MemoryCardService(repository, userRepository);
        List<MemoryCardOutput> result = service.getMemoryCardsForTest(userId, 2);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(MemoryCardOutput::forStudies);
        assertThatThrownBy(() -> service.getMemoryCardsForTest(userId, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldUpdateTestCountersOnlyForUserCardsWhenSavingAnswers() {
        JpaMemoryCardRepository repository = mock(JpaMemoryCardRepository.class);
        JpaUserRepository userRepository = mock(JpaUserRepository.class);
        UUID userId = UUID.randomUUID();
        UserEntity user = buildUser(userId, "andrew");

        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        MemoryCardEntity card1 = buildCard(id1, "fly away", "voar para longe", true, user);
        MemoryCardEntity card2 = buildCard(id2, "back in black", "de volta ao preto", true, user);
        when(repository.findAllByIdInAndUserId(Set.of(id1, id2), userId)).thenReturn(List.of(card1, card2));

        MemoryCardService service = new MemoryCardService(repository, userRepository);
        String result = service.saveTestAnswers(userId, List.of(
                new MemoryCardAnswerCommand(id1, true, true),
                new MemoryCardAnswerCommand(id2, false, false)
        ));

        assertThat(result).isEqualTo("Resultados salvos.");
        assertThat(card1.getAmountTests()).isEqualTo(1);
        assertThat(card1.getAmountCorrect()).isEqualTo(1);
        assertThat(card1.getAmountErrors()).isZero();

        assertThat(card2.getAmountTests()).isEqualTo(1);
        assertThat(card2.getAmountCorrect()).isZero();
        assertThat(card2.getAmountErrors()).isEqualTo(1);
    }

    @Test
    void shouldRejectNullOrEmptyAnswersList() {
        MemoryCardService service = new MemoryCardService(
                mock(JpaMemoryCardRepository.class),
                mock(JpaUserRepository.class)
        );
        UUID userId = UUID.randomUUID();

        assertThatThrownBy(() -> service.saveTestAnswers(userId, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.saveTestAnswers(userId, List.of())).isInstanceOf(IllegalArgumentException.class);
    }

    private static UserEntity buildUser(UUID id, String username) {
        UserEntity user = new UserEntity(username, username + "@example.com", "hashed", UserRole.USER);
        user.setId(id);
        return user;
    }

    private static MemoryCardEntity buildCard(UUID id, String original, String translated, boolean forStudies, UserEntity user) {
        MemoryCardEntity entity = new MemoryCardEntity(
                0,
                0,
                0,
                forStudies,
                original,
                translated,
                SourceCardType.LYRICS,
                LanguageType.ENGLISH,
                user
        );
        entity.setId(id);
        return entity;
    }
}
