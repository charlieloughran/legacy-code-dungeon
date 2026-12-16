DROP TABLE IF EXISTS lessons;
DROP TABLE IF EXISTS attempts;

CREATE TABLE lessons (
    id bigserial PRIMARY KEY,
    category VARCHAR(50),
    game_type VARCHAR(50) NOT NULL CHECK (game_type IN ('MULTI_CHOICE', 'MATCH_THE_PAIRS', 'TYPING')),
    difficulty INTEGER NOT NULL
);

CREATE TABLE attempts (
    id bigserial PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    lesson_id BIGINT NOT NULL REFERENCES lessons(id),
    xp_earned INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);""