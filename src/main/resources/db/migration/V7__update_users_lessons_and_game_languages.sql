ALTER TABLE users
    ALTER COLUMN email TYPE VARCHAR(255);

ALTER TABLE lessons
    DROP COLUMN category,
    ADD COLUMN category_id BIGINT NOT NULL REFERENCES categories(id);

ALTER TABLE match_the_pairs
    ADD COLUMN from_language_id BIGINT NOT NULL REFERENCES languages(id),
    ADD COLUMN to_language_id BIGINT NOT NULL REFERENCES languages(id);

ALTER TABLE multi_exercise
    ADD COLUMN from_language_id BIGINT NOT NULL REFERENCES languages(id),
    ADD COLUMN to_language_id BIGINT NOT NULL REFERENCES languages(id);