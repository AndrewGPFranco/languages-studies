package com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.cards;

import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.cards.MemoryCardEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaMemoryCardRepository extends JpaRepository<MemoryCardEntity, UUID> {
}
