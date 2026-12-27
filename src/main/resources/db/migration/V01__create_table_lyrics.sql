CREATE TABLE lyrics
(
    id          UUID                        NOT NULL,
    created_at  TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    updated_at  TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    song_name   VARCHAR(50)                 NOT NULL,
    analysis    JSONB                       NOT NULL,
    language    VARCHAR(30)                 NOT NULL,
    ai_model    VARCHAR(30)                 NOT NULL,
    lyrics_hash VARCHAR(64)                 NOT NULL,
    username    VARCHAR(25)                 NOT NULL,
    CONSTRAINT pk_lyrics PRIMARY KEY (id)
);

ALTER TABLE lyrics
    ADD CONSTRAINT uc_lyrics_lyrics_hash UNIQUE (lyrics_hash);

CREATE INDEX idx_lyrics_song_name_lower ON lyrics (LOWER(song_name));
