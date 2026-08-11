ALTER TABLE users
    RENAME COLUMN github_default_url TO repository_url;

ALTER TABLE users
    ADD COLUMN github_email VARCHAR(320),
    ADD COLUMN github_installation_id BIGINT,
    ADD COLUMN repository_id BIGINT,
    ADD COLUMN repository_name VARCHAR(100),
    ADD COLUMN repository_visibility VARCHAR(20),
    ADD COLUMN repository_default_branch VARCHAR(255);

CREATE UNIQUE INDEX uk_users_repository_id_active
    ON users (repository_id)
    WHERE repository_id IS NOT NULL AND deleted_at IS NULL;
