ALTER TABLE accounts.account ADD COLUMN block_reason text;
ALTER TABLE accounts.account ADD COLUMN blocked_at timestamptz;
ALTER TABLE accounts.account ADD COLUMN delete_on date;

CREATE INDEX account_due_for_deletion ON accounts.account (delete_on) WHERE status = 'BLOCKED';
