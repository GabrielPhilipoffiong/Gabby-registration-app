-- ──────────────────────────────────────────────────────────────────────────
--  init.sql  —  PostgreSQL schema for the Registration App
--  Run this once to bootstrap the database, or let Hibernate handle it
--  automatically via spring.jpa.hibernate.ddl-auto=update
-- ──────────────────────────────────────────────────────────────────────────

-- Create the database (run as superuser if needed)
-- CREATE DATABASE registrationdb;

-- Connect to the database before running the rest:
-- \c registrationdb

CREATE TABLE IF NOT EXISTS applicants (
    id    BIGSERIAL     PRIMARY KEY,
    name  VARCHAR(100)  NOT NULL,
    email VARCHAR(150)  NOT NULL UNIQUE
);

-- Optional: seed data for testing
-- INSERT INTO applicants (name, email) VALUES
--   ('Ada Lovelace',  'ada@example.com'),
--   ('Alan Turing',   'alan@example.com');
