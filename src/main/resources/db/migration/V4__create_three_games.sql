DROP TABLE IF EXISTS multi_exercise;
DROP TABLE IF EXISTS typing;
DROP TABLE IF EXISTS match_the_pairs;

CREATE TABLE multi_exercise (
    id bigserial PRIMARY KEY,
    lesson_id BIGINT NOT NULL REFERENCES lessons(id)
);

CREATE TABLE typing (
    id bigserial PRIMARY KEY,
    lesson_id BIGINT NOT NULL REFERENCES lessons(id)
);

CREATE TABLE match_the_pairs (
    id bigserial PRIMARY KEY,
    lesson_id BIGINT NOT NULL REFERENCES lessons(id)
);