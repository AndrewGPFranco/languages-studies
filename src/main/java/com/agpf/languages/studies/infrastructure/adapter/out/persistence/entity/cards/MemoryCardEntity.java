package com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.cards;

import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.enums.SourceCardType;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.base.BaseEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.user.UserEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "memory_cards")
public class MemoryCardEntity extends BaseEntity {

    @Column(name = "amount_tests", nullable = false)
    private int amountTests = 0;

    @Column(name = "amount_correct", nullable = false)
    private int amountCorrect = 0;

    @Column(name = "amount_errors", nullable = false)
    private int amountErrors = 0;

    @Column(name = "is_for_studies", nullable = false)
    private boolean forStudies;

    @Column(name = "original_text", nullable = false, length = 500)
    private String originalText;

    @Column(name = "translated_text", nullable = false, length = 500)
    private String translatedText;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_card", nullable = false, length = 25)
    private SourceCardType sourceCard;

    @Enumerated(EnumType.STRING)
    @Column(name = "language", nullable = false, length = 30)
    private LanguageType language;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private UserEntity user;

}
