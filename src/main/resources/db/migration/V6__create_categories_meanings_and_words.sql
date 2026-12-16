CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE meanings (
    id BIGSERIAL PRIMARY KEY,
    category_id BIGINT NOT NULL REFERENCES categories(id)
);

CREATE TABLE words (
    id BIGSERIAL PRIMARY KEY,
    meaning_id BIGINT NOT NULL REFERENCES meanings(id),
    language_id BIGINT NOT NULL REFERENCES languages(id),
    text VARCHAR(100) NOT NULL,
    verified BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (meaning_id, language_id)
);