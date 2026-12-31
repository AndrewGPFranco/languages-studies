CREATE TABLE memory_cards
(
    id              UUID                        NOT NULL,
    created_at      TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    original_text   VARCHAR(500)                NOT NULL,
    translated_text VARCHAR(500)                NOT NULL,
    source_card     VARCHAR(25)                 NOT NULL,
    amount_tests    INTEGER                     NOT NULL,
    amount_correct  INTEGER                     NOT NULL,
    amount_errors   INTEGER                     NOT NULL,
    is_for_studies  BOOLEAN                     NOT NULL,
    username        VARCHAR(25)                 NOT NULL,
    language        VARCHAR(30)                 NOT NULL,
    CONSTRAINT pk_memory_cards PRIMARY KEY (id),
    CONSTRAINT chk_memory_cards_amounts CHECK (amount_tests >= 0 AND amount_correct >= 0 AND amount_errors >= 0)
);