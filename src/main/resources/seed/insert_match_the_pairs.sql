INSERT INTO languages (code, name)
VALUES ('en', 'English'), ('fr', 'French')
ON CONFLICT (code) DO NOTHING;

INSERT INTO categories (name)
VALUES ('food')
ON CONFLICT (name) DO NOTHING;

INSERT INTO lessons (category_id, game_type, difficulty)
VALUES ((SELECT id FROM categories WHERE name = 'food'), 'MATCH_THE_PAIRS', 1);

INSERT INTO match_the_pairs (lesson_id, from_language_id, to_language_id)
VALUES (
    currval(pg_get_serial_sequence('lessons', 'id')),
    (SELECT id FROM languages WHERE code = 'en'),
    (SELECT id FROM languages WHERE code = 'fr')
);

-- bread / pain
INSERT INTO translations (category_id)
VALUES ((SELECT id FROM categories WHERE name = 'food'));

INSERT INTO words (translation_id, language_id, text)
VALUES
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'en'), 'bread'),
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'fr'), 'pain');

INSERT INTO mtp_questions (game_id, translation_id)
VALUES (
    currval(pg_get_serial_sequence('match_the_pairs', 'id')),
    currval(pg_get_serial_sequence('translations', 'id'))
);

-- apple / pomme
INSERT INTO translations (category_id)
VALUES ((SELECT id FROM categories WHERE name = 'food'));

INSERT INTO words (translation_id, language_id, text)
VALUES
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'en'), 'apple'),
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'fr'), 'pomme');

INSERT INTO mtp_questions (game_id, translation_id)
VALUES (
    currval(pg_get_serial_sequence('match_the_pairs', 'id')),
    currval(pg_get_serial_sequence('translations', 'id'))
);

-- cheese / fromage
INSERT INTO translations (category_id)
VALUES ((SELECT id FROM categories WHERE name = 'food'));

INSERT INTO words (translation_id, language_id, text)
VALUES
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'en'), 'cheese'),
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'fr'), 'fromage');

INSERT INTO mtp_questions (game_id, translation_id)
VALUES (
    currval(pg_get_serial_sequence('match_the_pairs', 'id')),
    currval(pg_get_serial_sequence('translations', 'id'))
);
