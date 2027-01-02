package com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.lyrics;

import com.agpf.languages.studies.domain.enums.AiModelType;
import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.base.BaseEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.user.UserEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "lyrics",
        uniqueConstraints = @UniqueConstraint(name = "uc_lyrics_user_lyrics_hash", columnNames = {"user_id", "lyrics_hash"})
)
public class ProcessedLyricsEntity extends BaseEntity {

    @Column(name = "song_name", nullable = false, length = 50)
    private String songName;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "analysis", nullable = false, columnDefinition = "jsonb")
    private String analysis;

    @Enumerated(EnumType.STRING)
    @Column(name = "language", nullable = false, length = 30)
    private LanguageType language;

    @Enumerated(EnumType.STRING)
    @Column(name = "ai_model", nullable = false, length = 30)
    private AiModelType aiModel;

    @Column(name = "lyrics_hash", nullable = false, updatable = false, length = 64)
    private String lyricsHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private UserEntity user;
}
