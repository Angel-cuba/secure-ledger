CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY,

    username VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,

    CONSTRAINT pk_users
        PRIMARY KEY (id),

    CONSTRAINT uq_users_username
        UNIQUE (username),

    CONSTRAINT chk_users_username
        CHECK (BTRIM(username) <> ''),

    CONSTRAINT chk_users_password_hash
        CHECK (BTRIM(password_hash) <> '')
);