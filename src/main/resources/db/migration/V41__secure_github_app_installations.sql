CREATE UNIQUE INDEX uk_github_connection_installation_active
    ON github_connection (github_installation_id)
    WHERE github_installation_id IS NOT NULL AND deleted_at IS NULL;
