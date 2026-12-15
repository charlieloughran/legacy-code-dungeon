DROP TABLE IF EXISTS users;

CREATE TABLE users (
  id bigserial PRIMARY KEY,
  username varchar(50) NOT NULL UNIQUE,
  email varchar(30) NOT NULL UNIQUE,
  enabled boolean NOT NULL,
  bio VARCHAR (1000),
  xp INTEGER
);