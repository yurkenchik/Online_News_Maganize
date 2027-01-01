CREATE SCHEMA IF NOT EXISTS accounts;

CREATE TABLE accounts.account (
    id             uuid PRIMARY KEY,
    email          text,
    password_hash  text,
    roles          text        NOT NULL,
    status         text        NOT NULL,
    sign_in_number bigint      NOT NULL,
    opened_at      timestamptz NOT NULL,
    version        bigint      NOT NULL
);
