ALTER TABLE study_group_member
    ADD COLUMN join_requested SMALLINT NOT NULL DEFAULT 0
        CHECK (join_requested IN (0, 1));
