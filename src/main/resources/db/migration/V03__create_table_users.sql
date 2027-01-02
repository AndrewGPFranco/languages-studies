CREATE TABLE users
(
    id            UUID                        NOT NULL,
    created_at    TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    updated_at    TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    username      VARCHAR(25)                 NOT NULL,
    email         VARCHAR(120)                NOT NULL,
    password_hash VARCHAR(255)                NOT NULL,
    role          VARCHAR(20)                 NOT NULL DEFAULT 'USER',
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uc_users_username UNIQUE (username),
    CONSTRAINT uc_users_email UNIQUE (email)
);

CREATE UNIQUE INDEX idx_users_username_lower ON users (LOWER(username));
CREATE UNIQUE INDEX idx_users_email_lower ON users (LOWER(email));
