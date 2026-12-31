package com.agpf.languages.studies.domain.model;

import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.model.lyrics.Lyrics;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LyricsTest {

    @Test
    void shouldCreateLyricsWhenContentIsValid() {
        Lyrics lyrics = new Lyrics("Butterfly, fly away");
        assertThat(lyrics.content()).isEqualTo("Butterfly, fly away");
    }

    @Test
    void shouldRejectBlankOrNullLyrics() {
        assertThatThrownBy(() -> new Lyrics(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Lyrics("   ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectLyricsExceedingMaxLength() {
        String tooLong = "a".repeat(Lyrics.MAX_LENGTH + 1);
        assertThatThrownBy(() -> new Lyrics(tooLong)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldGenerateSameSha256HashIgnoringCaseAndExtraWhitespace() {
        Lyrics first = new Lyrics("  Butterfly,   fly away\n");
        Lyrics second = new Lyrics("butterfly, fly   AWAY");

        String hash1 = first.sha256Hash(LanguageType.ENGLISH);
        String hash2 = second.sha256Hash(LanguageType.ENGLISH);

        assertThat(hash1).hasSize(64).isEqualTo(hash2);
    }

    @Test
    void shouldGenerateDifferentHashForDifferentLanguages() {
        Lyrics lyrics = new Lyrics("Butterfly, fly away");

        assertThat(lyrics.sha256Hash(LanguageType.ENGLISH))
                .isNotEqualTo(lyrics.sha256Hash(LanguageType.PORTUGUESE));
    }
}
