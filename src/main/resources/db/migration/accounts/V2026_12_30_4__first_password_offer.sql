ALTER TABLE accounts.account ADD COLUMN first_password_offer boolean NOT NULL DEFAULT false;
ALTER TABLE accounts.account ALTER COLUMN first_password_offer DROP DEFAULT;
