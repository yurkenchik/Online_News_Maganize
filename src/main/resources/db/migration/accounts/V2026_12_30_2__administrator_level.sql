ALTER TABLE accounts.account ADD COLUMN administrator_level text;

-- Holds even when two seeders run at the same moment.
CREATE UNIQUE INDEX account_one_system_administrator ON accounts.account (administrator_level)
    WHERE administrator_level = 'SYSTEM';
