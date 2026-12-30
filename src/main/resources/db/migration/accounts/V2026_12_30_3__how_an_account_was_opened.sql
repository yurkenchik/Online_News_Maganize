ALTER TABLE accounts.account ADD COLUMN opened_by text NOT NULL DEFAULT 'SIGN_UP';
UPDATE accounts.account SET opened_by = 'SEEDER' WHERE administrator_level = 'SYSTEM';
ALTER TABLE accounts.account ALTER COLUMN opened_by DROP DEFAULT;
