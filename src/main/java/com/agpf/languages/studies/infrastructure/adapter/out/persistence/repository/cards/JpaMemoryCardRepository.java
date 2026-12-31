package com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.cards;

import com.agpf.languages.studies.application.output.cards.OutputMemoryCard;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.cards.MemoryCardEntity;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface JpaMemoryCardRepository extends JpaRepository<MemoryCardEntity, UUID> {

    @Query("""
            select new com.agpf.languages.studies.application.output.cards.OutputMemoryCard(
                        mce.id, mce.originalText, mce.translatedText, mce.language,
                                    mce.sourceCard, mce.forStudies, mce.amountTests,
                                                mce.amountCorrect, mce.amountErrors, mce.createdAt
                        ) from MemoryCardEntity mce
            """)
    List<OutputMemoryCard> getMemoryCards(PageRequest request);

}
