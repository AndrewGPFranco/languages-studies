package com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.cards;

import com.agpf.languages.studies.application.output.cards.MemoryCardOutput;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.cards.MemoryCardEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface JpaMemoryCardRepository extends JpaRepository<MemoryCardEntity, UUID> {

    @Query("""
            select new com.agpf.languages.studies.application.output.cards.MemoryCardOutput(
                mce.id, mce.originalText, mce.translatedText, mce.language,
                mce.sourceCard, mce.forStudies, mce.amountTests,
                mce.amountCorrect, mce.amountErrors, mce.createdAt
            )
            from MemoryCardEntity mce
            order by mce.createdAt desc
            """)
    List<MemoryCardOutput> findAllMemoryCards(Pageable pageable);

    List<MemoryCardEntity> findByForStudiesTrue();
}
