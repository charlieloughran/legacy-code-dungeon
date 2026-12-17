-- Match the pairs
CREATE TABLE mtp_questions (
    id BIGSERIAL PRIMARY KEY,
    game_id BIGINT NOT NULL REFERENCES match_the_pairs(id),
    translation_id BIGINT NOT NULL REFERENCES translations(id)
);

CREATE TABLE pair_matches (
    id BIGSERIAL PRIMARY KEY,
    attempt_id BIGINT NOT NULL REFERENCES attempts(id),
    question_id BIGINT NOT NULL REFERENCES mtp_questions(id),
    chosen_word_id BIGINT NOT NULL REFERENCES words(id),
    is_correct BOOLEAN NOT NULL
);

-- Multiple choice
CREATE TABLE mc_questions (
    id BIGSERIAL PRIMARY KEY,
    game_id BIGINT NOT NULL REFERENCES multi_exercise(id),
    translation_id BIGINT NOT NULL REFERENCES translations(id)
);

CREATE TABLE mc_picks (
    id BIGSERIAL PRIMARY KEY,
    attempt_id BIGINT NOT NULL REFERENCES attempts(id),
    question_id BIGINT NOT NULL REFERENCES mc_questions(id),
    chosen_word_id BIGINT NOT NULL REFERENCES words(id),
    is_correct BOOLEAN NOT NULL
);