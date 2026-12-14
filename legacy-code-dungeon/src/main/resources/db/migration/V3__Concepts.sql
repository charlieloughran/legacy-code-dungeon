DROP TABLE IF EXISTS concepts;

CREATE TABLE concepts (
  id bigserial PRIMARY KEY,
  name varchar(50) NOT NULL UNIQUE,
);