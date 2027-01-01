package com.agpf.languages.studies.application.service;

import com.agpf.languages.studies.application.command.cards.MemoryCardAnswerCommand;
import com.agpf.languages.studies.application.command.cards.MemoryCardCommand;
import com.agpf.languages.studies.application.output.cards.MemoryCardOutput;
import com.agpf.languages.studies.application.service.cards.MemoryCardService;
import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.enums.SourceCardType;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.cards.MemoryCardEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.cards.JpaMemoryCardRepository;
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
    void shouldPersistMemoryCardWhenCommandIsValid() {
        JpaMemoryCardRepository repository = mock(JpaMemoryCardRepository.class);
        MemoryCardService service = new MemoryCardService(repository);

        MemoryCardCommand command = new MemoryCardCommand(
                "break a leg",
                "boa sorte",
                LanguageType.ENGLISH,
                SourceCardType.LYRICS,
                true,
                "andrew"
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
    }

    @Test
    void shouldReturnOnlyForStudiesCardsLimitedBySize() {
        JpaMemoryCardRepository repository = mock(JpaMemoryCardRepository.class);
        MemoryCardEntity card1 = buildCard(UUID.randomUUID(), "one", "um", true);
        MemoryCardEntity card2 = buildCard(UUID.randomUUID(), "two", "dois", true);
        MemoryCardEntity card3 = buildCard(UUID.randomUUID(), "three", "três", true);
        when(repository.findByForStudiesTrue()).thenReturn(List.of(card1, card2, card3));

        MemoryCardService service = new MemoryCardService(repository);
        List<MemoryCardOutput> result = service.getMemoryCardsForTest(2);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(MemoryCardOutput::forStudies);
        assertThatThrownBy(() -> service.getMemoryCardsForTest(0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldUpdateTestCountersWhenSavingAnswers() {
        JpaMemoryCardRepository repository = mock(JpaMemoryCardRepository.class);
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        MemoryCardEntity card1 = buildCard(id1, "fly away", "voar para longe", true);
        MemoryCardEntity card2 = buildCard(id2, "back in black", "de volta ao preto", true);
        when(repository.findAllById(Set.of(id1, id2))).thenReturn(List.of(card1, card2));

        MemoryCardService service = new MemoryCardService(repository);
        String result = service.saveTestAnswers(List.of(
                new MemoryCardAnswerCommand(id1, true),
                new MemoryCardAnswerCommand(id2, false)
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
        MemoryCardService service = new MemoryCardService(mock(JpaMemoryCardRepository.class));

        assertThatThrownBy(() -> service.saveTestAnswers(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.saveTestAnswers(List.of())).isInstanceOf(IllegalArgumentException.class);
    }

    private static MemoryCardEntity buildCard(UUID id, String original, String translated, boolean forStudies) {
        MemoryCardEntity entity = new MemoryCardEntity(
                0,
                0,
                0,
                forStudies,
                original,
                translated,
                SourceCardType.LYRICS,
                LanguageType.ENGLISH,
                "andrew"
        );
        entity.setId(id);
        return entity;
    }
}
