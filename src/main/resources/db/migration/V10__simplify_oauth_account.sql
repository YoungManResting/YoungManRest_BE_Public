DROP INDEX uk_oauth_account_provider_subject_active;
DROP INDEX uk_oauth_account_user_provider_active;
DROP INDEX ix_oauth_account_user;

CREATE UNIQUE INDEX uk_oauth_account_provider_subject
    ON oauth_account (provider, provider_subject);

CREATE UNIQUE INDEX uk_oauth_account_user
    ON oauth_account (user_id);

ALTER TABLE oauth_account
    DROP COLUMN created_at,
    DROP COLUMN updated_at,
    DROP COLUMN deleted_at;
