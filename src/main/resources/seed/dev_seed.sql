-- Dev seed for legacy-code-dungeon
--
-- WARNING: this wipes all lesson content, attempts and answers, then reseeds.
-- Users and friendships are kept, but everyone's XP is reset to 0 because
-- their attempts are gone.
--
-- Run it against your LOCAL dev database only:
--   psql -d LCD_dev -f src/main/resources/seed/dev_seed.sql
--
-- Safe to run again: you get exactly the same data and the same ids each time.
--
-- What you get (ids are fixed, so "lesson 1" means the same thing for everyone):
--   lesson 1  food     multiple choice  (10 questions)
--   lesson 2  food     match the pairs  (6 pairs)
--   lesson 3  drinks   multiple choice  (8 questions)
--   lesson 4  drinks   match the pairs  (6 pairs)
--   lesson 5  animals  multiple choice  (8 questions)
--   lesson 6  animals  match the pairs  (6 pairs)
--   lesson 7  colours  multiple choice  (8 questions)
--   lesson 8  colours  match the pairs  (6 pairs)
--
-- No typing lessons yet: the typing tables are still being designed.

BEGIN;

TRUNCATE
    mc_picks, pair_matches,
    mc_questions, mtp_questions,
    multi_exercise, match_the_pairs, typing,
    attempts, lessons,
    words, translations, categories, languages
RESTART IDENTITY CASCADE;

UPDATE users SET xp = 0;

-- Languages
INSERT INTO languages (id, code, name) VALUES
    (1, 'en', 'English'),
    (2, 'fr', 'French');

-- Categories
INSERT INTO categories (id, name) VALUES
    (1, 'food'),
    (2, 'drinks'),
    (3, 'animals'),
    (4, 'colours');

-- Translations: one per meaning, e.g. 'bread' and 'pain' share one
INSERT INTO translations (id, category_id) VALUES
    (1, 1),
    (2, 1),
    (3, 1),
    (4, 1),
    (5, 1),
    (6, 1),
    (7, 1),
    (8, 1),
    (9, 1),
    (10, 1),
    (11, 2),
    (12, 2),
    (13, 2),
    (14, 2),
    (15, 2),
    (16, 2),
    (17, 2),
    (18, 2),
    (19, 3),
    (20, 3),
    (21, 3),
    (22, 3),
    (23, 3),
    (24, 3),
    (25, 3),
    (26, 3),
    (27, 4),
    (28, 4),
    (29, 4),
    (30, 4),
    (31, 4),
    (32, 4),
    (33, 4),
    (34, 4);

-- Words: one row per language per translation
INSERT INTO words (id, translation_id, language_id, text) VALUES
    (1, 1, 1, 'bread'),
    (2, 1, 2, 'pain'),
    (3, 2, 1, 'apple'),
    (4, 2, 2, 'pomme'),
    (5, 3, 1, 'cheese'),
    (6, 3, 2, 'fromage'),
    (7, 4, 1, 'rice'),
    (8, 4, 2, 'riz'),
    (9, 5, 1, 'carrot'),
    (10, 5, 2, 'carotte'),
    (11, 6, 1, 'banana'),
    (12, 6, 2, 'banane'),
    (13, 7, 1, 'soup'),
    (14, 7, 2, 'soupe'),
    (15, 8, 1, 'egg'),
    (16, 8, 2, 'œuf'),
    (17, 9, 1, 'chicken'),
    (18, 9, 2, 'poulet'),
    (19, 10, 1, 'strawberry'),
    (20, 10, 2, 'fraise'),
    (21, 11, 1, 'water'),
    (22, 11, 2, 'eau'),
    (23, 12, 1, 'coffee'),
    (24, 12, 2, 'café'),
    (25, 13, 1, 'tea'),
    (26, 13, 2, 'thé'),
    (27, 14, 1, 'milk'),
    (28, 14, 2, 'lait'),
    (29, 15, 1, 'wine'),
    (30, 15, 2, 'vin'),
    (31, 16, 1, 'beer'),
    (32, 16, 2, 'bière'),
    (33, 17, 1, 'juice'),
    (34, 17, 2, 'jus'),
    (35, 18, 1, 'hot chocolate'),
    (36, 18, 2, 'chocolat chaud'),
    (37, 19, 1, 'dog'),
    (38, 19, 2, 'chien'),
    (39, 20, 1, 'cat'),
    (40, 20, 2, 'chat'),
    (41, 21, 1, 'horse'),
    (42, 21, 2, 'cheval'),
    (43, 22, 1, 'bird'),
    (44, 22, 2, 'oiseau'),
    (45, 23, 1, 'fish'),
    (46, 23, 2, 'poisson'),
    (47, 24, 1, 'cow'),
    (48, 24, 2, 'vache'),
    (49, 25, 1, 'rabbit'),
    (50, 25, 2, 'lapin'),
    (51, 26, 1, 'mouse'),
    (52, 26, 2, 'souris'),
    (53, 27, 1, 'red'),
    (54, 27, 2, 'rouge'),
    (55, 28, 1, 'blue'),
    (56, 28, 2, 'bleu'),
    (57, 29, 1, 'green'),
    (58, 29, 2, 'vert'),
    (59, 30, 1, 'yellow'),
    (60, 30, 2, 'jaune'),
    (61, 31, 1, 'black'),
    (62, 31, 2, 'noir'),
    (63, 32, 1, 'white'),
    (64, 32, 2, 'blanc'),
    (65, 33, 1, 'pink'),
    (66, 33, 2, 'rose'),
    (67, 34, 1, 'grey'),
    (68, 34, 2, 'gris');

-- Lessons: one multiple choice and one match the pairs per category
INSERT INTO lessons (id, category_id, game_type, difficulty) VALUES
    (1, 1, 'MULTI_CHOICE', 1),
    (2, 1, 'MATCH_THE_PAIRS', 1),
    (3, 2, 'MULTI_CHOICE', 2),
    (4, 2, 'MATCH_THE_PAIRS', 2),
    (5, 3, 'MULTI_CHOICE', 2),
    (6, 3, 'MATCH_THE_PAIRS', 2),
    (7, 4, 'MULTI_CHOICE', 1),
    (8, 4, 'MATCH_THE_PAIRS', 1);

-- Multiple choice games (English to French)
INSERT INTO multi_exercise (id, lesson_id, from_language_id, to_language_id) VALUES
    (1, 1, 1, 2),
    (2, 3, 1, 2),
    (3, 5, 1, 2),
    (4, 7, 1, 2);

-- Match the pairs games (English to French)
INSERT INTO match_the_pairs (id, lesson_id, from_language_id, to_language_id) VALUES
    (1, 2, 1, 2),
    (2, 4, 1, 2),
    (3, 6, 1, 2),
    (4, 8, 1, 2);

-- Multiple choice questions: every word in the category
INSERT INTO mc_questions (game_id, translation_id) VALUES
    (1, 1),
    (1, 2),
    (1, 3),
    (1, 4),
    (1, 5),
    (1, 6),
    (1, 7),
    (1, 8),
    (1, 9),
    (1, 10),
    (2, 11),
    (2, 12),
    (2, 13),
    (2, 14),
    (2, 15),
    (2, 16),
    (2, 17),
    (2, 18),
    (3, 19),
    (3, 20),
    (3, 21),
    (3, 22),
    (3, 23),
    (3, 24),
    (3, 25),
    (3, 26),
    (4, 27),
    (4, 28),
    (4, 29),
    (4, 30),
    (4, 31),
    (4, 32),
    (4, 33),
    (4, 34);

-- Match the pairs questions: the first 6 words in the category
INSERT INTO mtp_questions (game_id, translation_id) VALUES
    (1, 1),
    (1, 2),
    (1, 3),
    (1, 4),
    (1, 5),
    (1, 6),
    (2, 11),
    (2, 12),
    (2, 13),
    (2, 14),
    (2, 15),
    (2, 16),
    (3, 19),
    (3, 20),
    (3, 21),
    (3, 22),
    (3, 23),
    (3, 24),
    (4, 27),
    (4, 28),
    (4, 29),
    (4, 30),
    (4, 31),
    (4, 32);

-- Move each id counter past the rows above, so the app can insert new rows
SELECT
    setval(pg_get_serial_sequence('languages', 'id'),       (SELECT MAX(id) FROM languages)),
    setval(pg_get_serial_sequence('categories', 'id'),      (SELECT MAX(id) FROM categories)),
    setval(pg_get_serial_sequence('translations', 'id'),    (SELECT MAX(id) FROM translations)),
    setval(pg_get_serial_sequence('words', 'id'),           (SELECT MAX(id) FROM words)),
    setval(pg_get_serial_sequence('lessons', 'id'),         (SELECT MAX(id) FROM lessons)),
    setval(pg_get_serial_sequence('multi_exercise', 'id'),  (SELECT MAX(id) FROM multi_exercise)),
    setval(pg_get_serial_sequence('match_the_pairs', 'id'), (SELECT MAX(id) FROM match_the_pairs));

COMMIT;
