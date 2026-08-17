ALTER TABLE users
    ADD COLUMN last_active_at TIMESTAMPTZ;

CREATE INDEX ix_users_last_active_at
    ON users (last_active_at)
    WHERE deleted_at IS NULL;
