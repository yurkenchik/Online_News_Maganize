-- What happened to each account, saved together with the change. It outlives the account and holds only its ID.
CREATE TABLE accounts.account_history (
    id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_id    uuid        NOT NULL,
    action        text        NOT NULL,
    actor_id      uuid,                    -- empty: the system did it by itself
    at            timestamptz NOT NULL,
    reason        text,
    status_before text,                    -- empty: the account was just opened
    status_after  text        NOT NULL,
    roles         text        NOT NULL     -- the roles after the change
);

CREATE INDEX account_history_of_account ON accounts.account_history (account_id, id);

CREATE FUNCTION accounts.refuse_history_change() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'The history of an account is never changed or removed';
END;
$$;

CREATE TRIGGER account_history_is_append_only
    BEFORE UPDATE OR DELETE OR TRUNCATE ON accounts.account_history
    FOR EACH STATEMENT EXECUTE FUNCTION accounts.refuse_history_change();
