package com.agpf.languages.studies.domain.model;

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
}
