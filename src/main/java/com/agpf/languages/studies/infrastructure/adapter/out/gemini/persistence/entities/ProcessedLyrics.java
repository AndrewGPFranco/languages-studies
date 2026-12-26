package com.agpf.languages.studies.infrastructure.adapter.out.gemini.persistence.entities;

import com.agpf.languages.studies.domain.enums.AiModelType;
import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.infrastructure.adapter.out.gemini.persistence.entities.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "lyrics")
public class ProcessedLyrics extends BaseEntity {

    @NonNull
    @Column(name = "song_name", length = 50)
    private String songName;

    @NonNull
    @Column(name = "analysis", columnDefinition = "JSONB")
    private String analysis;

    @NonNull
    @Enumerated(EnumType.STRING)
    @Column(name = "language", nullable = false, length = 30)
    private LanguageType language;

    @NonNull
    @Enumerated(EnumType.STRING)
    @Column(name = "ai_model", nullable = false, length = 30)
    private AiModelType aiModel;

    @NonNull
    @Column(name = "lyrics_hash", nullable = false, updatable = false)
    private String lyrics_hash;

    @NonNull
    @Column(name = "username", updatable = false)
    private String username;

}
