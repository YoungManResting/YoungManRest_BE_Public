ALTER TABLE study_group
    ADD COLUMN private SMALLINT NOT NULL DEFAULT 0
        CHECK (private IN (0, 1));
