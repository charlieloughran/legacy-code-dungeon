INSERT INTO languages (code, name)
VALUES ('en', 'English'), ('fr', 'French')
ON CONFLICT (code) DO NOTHING;

INSERT INTO categories (name)
VALUES ('food')
ON CONFLICT (name) DO NOTHING;

INSERT INTO lessons (category_id, game_type, difficulty)
VALUES ((SELECT id FROM categories WHERE name = 'food'), 'MULTI_CHOICE', 1);

INSERT INTO multi_exercise (lesson_id, from_language_id, to_language_id)
VALUES (
    currval(pg_get_serial_sequence('lessons', 'id')),
    (SELECT id FROM languages WHERE code = 'en'),
    (SELECT id FROM languages WHERE code = 'fr')
);

-- rice / riz
INSERT INTO translations (category_id)
VALUES ((SELECT id FROM categories WHERE name = 'food'));

INSERT INTO words (translation_id, language_id, text)
VALUES
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'en'), 'rice'),
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'fr'), 'riz');

INSERT INTO mc_questions (game_id, translation_id)
VALUES (
    currval(pg_get_serial_sequence('multi_exercise', 'id')),
    currval(pg_get_serial_sequence('translations', 'id'))
);

-- carrot / carotte
INSERT INTO translations (category_id)
VALUES ((SELECT id FROM categories WHERE name = 'food'));

INSERT INTO words (translation_id, language_id, text)
VALUES
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'en'), 'carrot'),
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'fr'), 'carotte');

INSERT INTO mc_questions (game_id, translation_id)
VALUES (
    currval(pg_get_serial_sequence('multi_exercise', 'id')),
    currval(pg_get_serial_sequence('translations', 'id'))
);

-- banana / banane
INSERT INTO translations (category_id)
VALUES ((SELECT id FROM categories WHERE name = 'food'));

INSERT INTO words (translation_id, language_id, text)
VALUES
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'en'), 'banana'),
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'fr'), 'banane');

INSERT INTO mc_questions (game_id, translation_id)
VALUES (
    currval(pg_get_serial_sequence('multi_exercise', 'id')),
    currval(pg_get_serial_sequence('translations', 'id'))
);

-- soup / soupe
INSERT INTO translations (category_id)
VALUES ((SELECT id FROM categories WHERE name = 'food'));

INSERT INTO words (translation_id, language_id, text)
VALUES
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'en'), 'soup'),
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'fr'), 'soupe');

INSERT INTO mc_questions (game_id, translation_id)
VALUES (
    currval(pg_get_serial_sequence('multi_exercise', 'id')),
    currval(pg_get_serial_sequence('translations', 'id'))
);

-- egg / œuf
INSERT INTO translations (category_id)
VALUES ((SELECT id FROM categories WHERE name = 'food'));

INSERT INTO words (translation_id, language_id, text)
VALUES
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'en'), 'egg'),
    (currval(pg_get_serial_sequence('translations', 'id')),
     (SELECT id FROM languages WHERE code = 'fr'), 'œuf');

INSERT INTO mc_questions (game_id, translation_id)
VALUES (
    currval(pg_get_serial_sequence('multi_exercise', 'id')),
    currval(pg_get_serial_sequence('translations', 'id'))
);
