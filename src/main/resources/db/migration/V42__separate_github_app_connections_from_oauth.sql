ALTER TABLE github_connection
    ADD COLUMN github_app_connected BOOLEAN NOT NULL DEFAULT FALSE;
