package com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.cards;

import com.agpf.languages.studies.application.output.cards.MemoryCardOutput;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.cards.MemoryCardEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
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
            where mce.user.id = :userId
            order by mce.createdAt desc
            """)
    List<MemoryCardOutput> findAllMemoryCardsByUserId(@Param("userId") UUID userId, Pageable pageable);

    List<MemoryCardEntity> findByUserIdAndForStudiesTrue(UUID userId);

    List<MemoryCardEntity> findAllByIdInAndUserId(Collection<UUID> ids, UUID userId);
}
